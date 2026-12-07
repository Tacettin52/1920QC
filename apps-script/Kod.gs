/**
 * 1920 QC – Kullanıcı sunucusu (Google Apps Script)
 *
 * Eski sürüm, doGet ile tüm kullanıcıların şifrelerini herkese gönderiyordu ve şifre
 * kontrolü telefonda yapılıyordu. Bu sürümde:
 *   - Şifre kontrolü sunucuda yapılır, telefona hiçbir şifre gönderilmez.
 *   - Şifreler tabloda SHA-256 + tuz ile saklanır (ilk girişte otomatik dönüştürülür).
 *   - Giriş sonrası telefona rastgele bir oturum anahtarı (token) verilir; telefon şifreyi saklamaz.
 *   - 15 dakikada 5 hatalı denemeden sonra hesap geçici olarak kilitlenir.
 *   - Bilgi güncelleme mevcut satırı günceller (eskiden yeni satır ekleniyordu).
 *   - Yardım talepleri e-posta ile gönderilir.
 *   - Kullanıcı hesabını uygulamadan veya web sayfasından silebilir (Play Store şartı).
 *     Web sayfası: <dağıtım adresi>?sayfa=hesap-sil  → Play Console'daki "Hesap silme URL'si".
 *   - Gizlilik politikası: <dağıtım adresi>?sayfa=gizlilik → Play Console'daki "Gizlilik politikası URL'si".
 *
 * KURULUM
 *   1. Bu dosyanın tamamını kullanıcı tablosuna bağlı Apps Script projesine yapıştırın
 *      (eski doGet/doPost kodunun yerine).
 *   2. Script tabloya bağlı değilse SPREADSHEET_ID'yi doldurun.
 *   3. Düzenleyicide "kurulumKontrol" fonksiyonunu bir kez çalıştırın; izin isteyince onaylayın.
 *      Günlükte (Yürütme günlüğü) hangi sütunların bulunduğunu görürsünüz.
 *   4. İsteğe bağlı: "tumSifreleriHashle" çalıştırılırsa tablodaki tüm açık şifreler hemen
 *      şifrelenir. Çalıştırılmazsa her kullanıcının şifresi ilk girişinde şifrelenir.
 *   5. Dağıt > Dağıtımları yönet > "1920QC v2.13 - guvenli giris" > Düzenle > Sürüm: Yeni sürüm > Dağıt.
 *      (Adres değişmez.) "Erişimi olanlar: Herkes" olarak kalmalı.
 *
 * KURULUM DURUMU (07.12.2026): UsersDataBase projesine yüklendi, kurulumKontrol çalıştırıldı,
 *   yeni dağıtım: AKfycbwM0aoFGpcxWfZKvzeemaO19FxT4iSx097NrogPBUyuxwUspSeN5YTGUpHgOhhr6Bhu
 *
 * ŞİFRE SIFIRLAMA
 *   Tablodaki şifre hücresine yeni şifreyi düz metin olarak yazmanız yeterli. Kullanıcı o şifreyle
 *   giriş yaptığında otomatik olarak tekrar şifrelenir.
 */

// ---------------------------------------------------------------- Ayarlar
const SPREADSHEET_ID = '1bZuycjQRKGPRJyf4agMMUSl5qeqIAiSAIovyvBDr2ZY'; // Boşsa script'in bağlı olduğu tablo.
const SHEET_NAME = 'Users';           // Boşsa ilk sayfa kullanılır.

/**
 * "Users" sayfasının sabit sütun düzeni (1'den başlayarak), eski koddan alındı:
 * Tarih | id | MAC | Ad | Soyad | Kullanıcı adı | Şifre | 1920 kullanıcı | 1920 şifre | Doğum | Durum | Foto nick
 * Dolu olduğunda başlık adlarına bakılmaz. token / sonGiris sütunları başlıkla bulunur, yoksa eklenir.
 */
const SABIT_SUTUNLAR = {
  tarih: 1, kayitId: 2, mac: 3, ad: 4, soyad: 5, kullanici: 6, sifre: 7,
  k1920: 8, s1920: 9, dogum: 10, durum: 11, fotoNick: 12
};
const YARDIM_ADRESLERI = ['t.topduman@outlook.com', 'adnanturkyilmaz@hotmail.com'];
const MAX_HATALI_DENEME = 5;
const KILIT_SURESI_SN = 15 * 60;
const HASH_TUR = 500;

/**
 * Her alan için tablodaki başlığın alabileceği isimler (büyük/küçük harf, boşluk, Türkçe karakter
 * ve "item"/"user" ön ekleri önemsenmez). Başlıklarınız farklıysa buraya ekleyin.
 */
const SUTUNLAR = {
  mac:        ['mac', 'cihaz', 'cihazid', 'androidid', 'deviceid'],
  ad:         ['name', 'ad', 'adi', 'isim'],
  soyad:      ['surname', 'soyad', 'soyadi'],
  kullanici:  ['kullaniciadi', 'kullanici', 'login'],
  sifre:      ['password', 'sifre', 'parola'],
  k1920:      ['1920username', '1920kullaniciadi', '1920kullanici'],
  s1920:      ['1920password', '1920sifre', '1920parola'],
  dogum:      ['birthday', 'dogumtarihi', 'dogum'],
  durum:      ['status', 'durum'],
  fotoNick:   ['photonick', 'fotonick', 'nick'],
  token:      ['token', 'oturum'],          // Yoksa otomatik eklenir.
  sonGiris:   ['songiris', 'lastlogin']     // Yoksa otomatik eklenir.
};
const OTOMATIK_EKLENEN = { token: 'userToken', sonGiris: 'userSonGiris' };

// ---------------------------------------------------------------- Giriş noktaları

/** GET artık hiçbir kullanıcı verisi döndürmez. */
function doGet(e) {
  if (e && e.parameter && e.parameter.sayfa === 'hesap-sil') {
    return HtmlService.createHtmlOutput(HESAP_SIL_SAYFASI)
      .setTitle('1920 QC - Hesap silme')
      .addMetaTag('viewport', 'width=device-width, initial-scale=1');
  }
  if (e && e.parameter && e.parameter.sayfa === 'gizlilik') {
    return HtmlService.createHtmlOutput(GIZLILIK_SAYFASI.replace('{{URL}}', ScriptApp.getService().getUrl()))
      .setTitle('1920 QC - Gizlilik politikası')
      .addMetaTag('viewport', 'width=device-width, initial-scale=1');
  }
  return json_({ ok: true, servis: '1920QC', surum: 2 });
}

function doPost(e) {
  const p = (e && e.parameter) || {};
  try {
    switch (p.action) {
      case 'login':    return json_(giris_(p));
      case 'oturum':   return json_(oturum_(p));
      case 'register': return json_(kayit_(p));
      case 'update':   return json_(guncelle_(p));
      case 'yardim':   return json_(yardim_(p));
      case 'cikis':    return json_(cikis_(p));
      case 'hesapSil': return json_(hesapSil_(p));
      default:
        // Eski uygulama sürümleri "action" göndermeden kayıt yapıyordu.
        if (p.userKullaniciadi && p.userPassword) return json_(kayit_(eskiKayitParametreleri_(p)));
        return json_(hata_('Geçersiz istek.'));
    }
  } catch (err) {
    console.error(err && err.stack || err);
    return json_(hata_('Sunucu hatası: ' + (err && err.message || err)));
  }
}

// ---------------------------------------------------------------- İşlemler

function giris_(p) {
  const kullanici = temiz_(p.kullanici);
  const sifre = String(p.sifre || '');
  if (!kullanici || !sifre) return hata_('Kullanıcı adı ve şifre gerekli.');

  if (kilitliMi_(kullanici)) {
    return hata_('Çok fazla hatalı deneme. Lütfen 15 dakika sonra tekrar deneyin.', 'KILIT');
  }

  return kilitle_(function () {
    const t = tablo_();
    const satir = t.bul(kullanici);
    if (!satir) { hataliDeneme_(kullanici); return hata_('Kullanıcı adı veya şifre hatalı.', 'GIRIS'); }

    const kayitli = String(t.oku(satir, 'sifre'));
    if (!sifreDogruMu_(sifre, kayitli)) {
      hataliDeneme_(kullanici);
      return hata_('Kullanıcı adı veya şifre hatalı.', 'GIRIS');
    }
    // Açık metin şifreyi ilk başarılı girişte şifrele.
    if (!kayitli.startsWith('h1$')) t.yaz(satir, 'sifre', sifreHash_(sifre));

    const token = Utilities.getUuid() + Utilities.getUuid();
    t.yaz(satir, 'token', tokenHash_(token));
    t.yaz(satir, 'sonGiris', new Date());
    CacheService.getScriptCache().remove(kilitAnahtari_(kullanici));

    return { ok: true, token: token, kullanici: profil_(t, satir) };
  });
}

/** Telefondaki oturumun hâlâ geçerli olup olmadığını kontrol eder ve güncel profili döner. */
function oturum_(p) {
  const t = tablo_();
  const satir = yetkiliSatir_(t, p);
  if (!satir) return hata_('Oturumun süresi doldu. Lütfen tekrar giriş yapın.', 'OTURUM');
  return { ok: true, kullanici: profil_(t, satir, true) };
}

function kayit_(p) {
  const v = formDegerleri_(p);
  if (!v.kullanici || !p.userPassword || !v.ad || !v.soyad) return hata_('Zorunlu alanlar boş bırakılamaz.');
  if (String(p.userPassword).length < 4) return hata_('Şifre en az 4 karakter olmalıdır.');
  if (!v.mac) return hata_('Cihaz kimliği okunamadı.');

  return kilitle_(function () {
    const t = tablo_();
    if (t.bul(v.kullanici)) return hata_('Bu kullanıcı adı alınmış. Lütfen başka bir kullanıcı adı seçin.', 'KULLANICI_VAR');
    if (t.bulCihaz(v.mac)) return hata_('Bu cihaz ile daha önce kayıt oluşturulmuştur.', 'CIHAZ_VAR');

    const yeni = {
      mac: v.mac, ad: v.ad, soyad: v.soyad, kullanici: v.kullanici,
      sifre: sifreHash_(String(p.userPassword)),
      k1920: v.k1920, s1920: v.s1920, dogum: v.dogum,
      durum: 'Aktif', fotoNick: '', token: '', sonGiris: ''
    };
    t.ekle(yeni);
    return { ok: true };
  });
}

function guncelle_(p) {
  return kilitle_(function () {
    const t = tablo_();
    const satir = yetkiliSatir_(t, p);
    if (!satir) return hata_('Oturumun süresi doldu. Lütfen tekrar giriş yapın.', 'OTURUM');

    const v = formDegerleri_(p);
    if (!v.ad || !v.soyad) return hata_('Zorunlu alanlar boş bırakılamaz.');
    t.yaz(satir, 'ad', v.ad);
    t.yaz(satir, 'soyad', v.soyad);
    t.yaz(satir, 'dogum', v.dogum);
    t.yaz(satir, 'k1920', v.k1920);
    t.yaz(satir, 's1920', v.s1920);

    const yeniSifre = String(p.userPassword || '');
    if (yeniSifre) {
      if (yeniSifre.length < 4) return hata_('Şifre en az 4 karakter olmalıdır.');
      t.yaz(satir, 'sifre', sifreHash_(yeniSifre));
    }
    return { ok: true, kullanici: profil_(t, satir) };
  });
}

function yardim_(p) {
  const t = tablo_();
  const satir = yetkiliSatir_(t, p);
  if (!satir) return hata_('Oturumun süresi doldu. Lütfen tekrar giriş yapın.', 'OTURUM');

  const mesaj = String(p.mesaj || '').trim();
  if (!mesaj) return hata_('Mesaj boş olamaz.');
  if (mesaj.length > 5000) return hata_('Mesaj çok uzun.');

  const kim = t.oku(satir, 'ad') + ' ' + t.oku(satir, 'soyad') + ' (' + t.oku(satir, 'kullanici') + ')';
  MailApp.sendEmail({
    to: YARDIM_ADRESLERI.join(','),
    subject: '1920 QC - Yardım talebi: ' + kim,
    body: mesaj + '\n\n---\nGönderen: ' + kim +
          '\nUygulama sürümü: ' + (p.surum || '-') +
          '\nTarih: ' + Utilities.formatDate(new Date(), 'Europe/Istanbul', 'dd.MM.yyyy HH:mm')
  });
  return { ok: true };
}

function cikis_(p) {
  return kilitle_(function () {
    const t = tablo_();
    const satir = yetkiliSatir_(t, p);
    if (satir) t.yaz(satir, 'token', '');
    return { ok: true };
  });
}

/** Uygulama içinden hesap silme: oturum + şifre doğrulaması ister. */
function hesapSil_(p) {
  const t0 = tablo_();
  if (!yetkiliSatir_(t0, p)) return hata_('Oturumun süresi doldu. Lütfen tekrar giriş yapın.', 'OTURUM');
  return hesabiSil_(temiz_(p.kullanici), String(p.sifre || ''));
}

/** Web sayfasındaki formdan google.script.run ile çağrılır. */
function hesapSilWeb(kullanici, sifre) {
  return hesabiSil_(temiz_(kullanici), String(sifre || ''));
}

function hesabiSil_(kullanici, sifre) {
  if (!kullanici || !sifre) return hata_('Kullanıcı adı ve şifre gerekli.');
  if (kilitliMi_(kullanici)) return hata_('Çok fazla hatalı deneme. Lütfen 15 dakika sonra tekrar deneyin.', 'KILIT');
  return kilitle_(function () {
    const t = tablo_();
    const satir = t.bul(kullanici);
    if (!satir || !sifreDogruMu_(sifre, String(t.oku(satir, 'sifre')))) {
      hataliDeneme_(kullanici);
      return hata_('Kullanıcı adı veya şifre hatalı.', 'GIRIS');
    }
    t.sil(satir);
    console.log('Hesap silindi: ' + kullanici);
    return { ok: true };
  });
}

const HESAP_SIL_SAYFASI = `<!DOCTYPE html><html><head><base target="_top"><style>
body{font-family:sans-serif;max-width:420px;margin:40px auto;padding:0 16px;color:#222}
input,button{width:100%;padding:10px;margin:6px 0;box-sizing:border-box;font-size:16px}
button{background:#b00020;color:#fff;border:0;border-radius:4px}#s{margin-top:12px}
</style></head><body>
<h2>1920 QC – Hesap silme</h2>
<p>Hesabınızı ve sunucuda tutulan tüm bilgilerinizi (ad, soyad, doğum tarihi, 1920 bilgileri)
kalıcı olarak silmek için kullanıcı adınızı ve şifrenizi girin. Bu işlem geri alınamaz.</p>
<p>Telefonunuzda çektiğiniz fotoğraflar sunucuya gönderilmez; onları telefonunuzdan silebilirsiniz.</p>
<input id="k" placeholder="Kullanıcı adı" autocomplete="username">
<input id="p" type="password" placeholder="Şifre" autocomplete="current-password">
<button id="b" onclick="sil()">Hesabımı kalıcı olarak sil</button>
<div id="s"></div>
<script>
function sil(){
  var k=document.getElementById('k').value, p=document.getElementById('p').value, s=document.getElementById('s');
  if(!k||!p){s.textContent='Kullanıcı adı ve şifre gerekli.';return;}
  if(!confirm('Hesabınız kalıcı olarak silinecek. Emin misiniz?'))return;
  document.getElementById('b').disabled=true; s.textContent='Siliniyor...';
  google.script.run.withSuccessHandler(function(r){
    s.textContent = r.ok ? 'Hesabınız silindi.' : r.hata;
    document.getElementById('b').disabled = r.ok;
  }).withFailureHandler(function(){ s.textContent='Bir hata oluştu, lütfen tekrar deneyin.'; document.getElementById('b').disabled=false; })
  .hesapSilWeb(k,p);
}
</script></body></html>`;

const GIZLILIK_SAYFASI = `<!DOCTYPE html><html><head><style>
body{font-family:sans-serif;max-width:720px;margin:32px auto;padding:0 16px;line-height:1.5;color:#222}
</style></head><body>
<h2>1920 QC – Gizlilik politikası</h2>
<p><b>Toplanan bilgiler.</b> Kayıt sırasında ad, soyad, kullanıcı adı, şifre, doğum tarihi ve isteğe bağlı
1920 kullanıcı bilgileriniz ile cihazınızın Android kimliği (ANDROID_ID) alınır. Şifreniz geri çevrilemez
şekilde şifrelenerek saklanır. Giriş zamanı ve oturum anahtarı kaydedilir.</p>
<p><b>Kullanım amacı.</b> Bu bilgiler yalnızca uygulamaya giriş yapmanızı sağlamak, hesabınızı yönetmek ve
yardım taleplerinize yanıt vermek için kullanılır. Üçüncü kişilerle paylaşılmaz, satılmaz ve reklam
amacıyla kullanılmaz. Bilgiler Google E-Tablolar üzerinde saklanır.</p>
<p><b>Kamera ve mikrofon.</b> Kamera ve mikrofon yalnızca siz fotoğraf/video çektiğinizde kullanılır.
Çekilen fotoğraf ve videolar telefonunuzda kalır, sunucuya gönderilmez.</p>
<p><b>Yardım talepleri.</b> Yardım menüsünden gönderdiğiniz mesaj, adınız ve kullanıcı adınızla birlikte
destek ekibine e-posta olarak iletilir.</p>
<p><b>Hesap silme.</b> Hesabınızı uygulamadaki “Hesabımı sil” menüsünden veya
<a href="{{URL}}?sayfa=hesap-sil" target="_top">hesap silme sayfasından</a> silebilirsiniz. Silinen hesabın
sunucudaki tüm bilgileri hemen kaldırılır.</p>
<p><b>İletişim.</b> t.topduman@outlook.com, adnanturkyilmaz@hotmail.com</p>
</body></html>`;

// ---------------------------------------------------------------- Yardımcılar

function yetkiliSatir_(t, p) {
  const kullanici = temiz_(p.kullanici);
  const token = String(p.token || '');
  if (!kullanici || !token) return null;
  const satir = t.bul(kullanici);
  if (!satir) return null;
  const kayitli = String(t.oku(satir, 'token') || '');
  return kayitli && kayitli === tokenHash_(token) ? satir : null;
}

/** Telefona gönderilen profil: şifre ve token asla gönderilmez. */
function profil_(t, satir, detayli) {
  const pr = {
    kullanici: String(t.oku(satir, 'kullanici')),
    ad: String(t.oku(satir, 'ad')),
    soyad: String(t.oku(satir, 'soyad')),
    dogum: tarihMetni_(t.oku(satir, 'dogum')),
    durum: String(t.oku(satir, 'durum')),
    fotoNick: String(t.oku(satir, 'fotoNick') || '')
  };
  // 1920 bilgileri sadece "Bilgilerimi güncelle" ekranı için, oturum açmış kişinin kendisine gider.
  if (detayli) {
    pr.k1920 = String(t.oku(satir, 'k1920') || '');
    pr.s1920 = String(t.oku(satir, 's1920') || '');
  }
  return pr;
}

function formDegerleri_(p) {
  return {
    mac: temiz_(p.userMAC),
    ad: temiz_(p.userName),
    soyad: temiz_(p.userSurname),
    kullanici: temiz_(p.userKullaniciadi || p.kullanici),
    k1920: temiz_(p.user1920username) || '-',
    s1920: String(p.user1920password || '') || '-',
    dogum: temiz_(p.userBirthday) || '01.01.2023'
  };
}

function eskiKayitParametreleri_(p) {
  return p; // Alan adları aynı; kayit_ zaten bu isimleri okuyor.
}

function sifreHash_(sifre) {
  const tuz = Utilities.getUuid().replace(/-/g, '');
  return 'h1$' + tuz + '$' + hashTur_(tuz, sifre);
}

function sifreDogruMu_(sifre, kayitli) {
  if (!kayitli) return false;
  if (kayitli.startsWith('h1$')) {
    const parca = kayitli.split('$');
    return parca.length === 3 && sabitZamanEsit_(hashTur_(parca[1], sifre), parca[2]);
  }
  return sabitZamanEsit_(sifre, kayitli); // Henüz dönüştürülmemiş açık şifre.
}

function hashTur_(tuz, sifre) {
  let h = tuz + ':' + sifre;
  for (let i = 0; i < HASH_TUR; i++) {
    h = hex_(Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256, h, Utilities.Charset.UTF_8));
  }
  return h;
}

function tokenHash_(token) {
  return hex_(Utilities.computeDigest(Utilities.DigestAlgorithm.SHA_256, token, Utilities.Charset.UTF_8));
}

function hex_(bytes) {
  return bytes.map(function (b) { return ('0' + (b & 0xff).toString(16)).slice(-2); }).join('');
}

function sabitZamanEsit_(a, b) {
  a = String(a); b = String(b);
  let fark = a.length ^ b.length;
  for (let i = 0; i < Math.max(a.length, b.length); i++) {
    fark |= (a.charCodeAt(i) || 0) ^ (b.charCodeAt(i) || 0);
  }
  return fark === 0;
}

function kilitAnahtari_(kullanici) { return 'hata_' + kullanici.toLowerCase(); }

function kilitliMi_(kullanici) {
  const n = Number(CacheService.getScriptCache().get(kilitAnahtari_(kullanici)) || 0);
  return n >= MAX_HATALI_DENEME;
}

function hataliDeneme_(kullanici) {
  const c = CacheService.getScriptCache();
  const k = kilitAnahtari_(kullanici);
  c.put(k, String(Number(c.get(k) || 0) + 1), KILIT_SURESI_SN);
}

function kilitle_(fn) {
  const lock = LockService.getScriptLock();
  lock.waitLock(20000);
  try { return fn(); } finally { lock.releaseLock(); }
}

function temiz_(s) { return String(s == null ? '' : s).trim(); }

function tarihMetni_(v) {
  if (v instanceof Date) return Utilities.formatDate(v, 'Europe/Istanbul', 'dd.MM.yyyy');
  return String(v || '');
}

function hata_(mesaj, kod) { return { ok: false, hata: mesaj, kod: kod || 'HATA' }; }

function json_(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj)).setMimeType(ContentService.MimeType.JSON);
}

/** Başlık metnini karşılaştırma için sadeleştirir: "userKullanıcıAdı" → "kullaniciadi". */
function normal_(s) {
  return String(s).toLowerCase()
    .replace(/ı/g, 'i').replace(/ğ/g, 'g').replace(/ü/g, 'u').replace(/ş/g, 's').replace(/ö/g, 'o').replace(/ç/g, 'c')
    .replace(/[^a-z0-9]/g, '')
    .replace(/^item/, '').replace(/^user/, '');
}

/** Kullanıcı sayfasına erişim: sütunları başlıklardan bulur, eksik token sütunlarını ekler. */
function tablo_() {
  const ss = SPREADSHEET_ID ? SpreadsheetApp.openById(SPREADSHEET_ID) : SpreadsheetApp.getActiveSpreadsheet();
  const sh = SHEET_NAME ? ss.getSheetByName(SHEET_NAME) : ss.getSheets()[0];
  if (!sh) throw new Error('Kullanıcı sayfası bulunamadı.');

  let basliklar = sh.getRange(1, 1, 1, Math.max(1, sh.getLastColumn())).getValues()[0];
  const sutun = {};
  const eksik = [];
  Object.keys(SABIT_SUTUNLAR || {}).forEach(function (alan) { sutun[alan] = SABIT_SUTUNLAR[alan]; });
  Object.keys(SUTUNLAR).forEach(function (alan) {
    if (sutun[alan]) return;
    const adaylar = SUTUNLAR[alan];
    let idx = -1;
    // Sadece tam eşleşme: böylece "user1920username" başlığı "name" (ad) alanına karışmaz.
    for (let i = 0; i < basliklar.length && idx < 0; i++) {
      if (adaylar.indexOf(normal_(basliklar[i])) >= 0) idx = i;
    }
    if (idx < 0) eksik.push(alan); else sutun[alan] = idx + 1;
  });

  // Oturum sütunları yoksa sona ekle.
  Object.keys(OTOMATIK_EKLENEN).forEach(function (alan) {
    if (!sutun[alan]) {
      const yeniSutun = sh.getLastColumn() + 1;
      sh.getRange(1, yeniSutun).setValue(OTOMATIK_EKLENEN[alan]);
      sutun[alan] = yeniSutun;
      eksik.splice(eksik.indexOf(alan), 1);
    }
  });
  const zorunluEksik = eksik.filter(function (a) { return a !== 'fotoNick'; });
  if (zorunluEksik.length) {
    throw new Error('Tabloda şu sütunlar bulunamadı: ' + zorunluEksik.join(', ') +
      '. Kod.gs içindeki SUTUNLAR listesine başlık adlarınızı ekleyin. Bulunan başlıklar: ' + basliklar.join(' | '));
  }

  const sonSatir = sh.getLastRow();
  const kullaniciSutunu = sutun.kullanici;
  const macSutunu = sutun.mac;
  const veri = sonSatir > 1 ? sh.getRange(2, 1, sonSatir - 1, sh.getLastColumn()).getValues() : [];

  return {
    sutun: sutun,
    bul: function (kullanici) {
      const aranan = String(kullanici).trim().toLowerCase();
      for (let i = 0; i < veri.length; i++) {
        if (String(veri[i][kullaniciSutunu - 1]).trim().toLowerCase() === aranan) return i + 2;
      }
      return null;
    },
    bulCihaz: function (mac) {
      for (let i = 0; i < veri.length; i++) {
        if (String(veri[i][macSutunu - 1]).trim() === mac) return i + 2;
      }
      return null;
    },
    oku: function (satir, alan) {
      if (!sutun[alan]) return '';
      return veri[satir - 2][sutun[alan] - 1];
    },
    yaz: function (satir, alan, deger) {
      if (!sutun[alan]) return;
      sh.getRange(satir, sutun[alan]).setValue(deger);
      veri[satir - 2][sutun[alan] - 1] = deger;
    },
    sil: function (satir) {
      sh.deleteRow(satir);
      veri.splice(satir - 2, 1);
    },
    ekle: function (kayit) {
      const satir = new Array(sh.getLastColumn()).fill('');
      // Eski düzendeki tarih ve "items<n>" kimliği sütunları da doldurulsun.
      if (sutun.tarih) satir[sutun.tarih - 1] = new Date();
      if (sutun.kayitId) satir[sutun.kayitId - 1] = 'items' + sh.getLastRow();
      Object.keys(kayit).forEach(function (alan) {
        if (sutun[alan]) satir[sutun[alan] - 1] = kayit[alan];
      });
      sh.appendRow(satir);
    }
  };
}

// ---------------------------------------------------------------- Düzenleyiciden çalıştırılacaklar

/** Sütun eşleşmesini günlüğe yazar. Kurulumdan sonra bir kez çalıştırın. */
function kurulumKontrol() {
  const t = tablo_();
  const ss = SPREADSHEET_ID ? SpreadsheetApp.openById(SPREADSHEET_ID) : SpreadsheetApp.getActiveSpreadsheet();
  const sh = SHEET_NAME ? ss.getSheetByName(SHEET_NAME) : ss.getSheets()[0];
  const basliklar = sh.getRange(1, 1, 1, sh.getLastColumn()).getValues()[0];
  Object.keys(t.sutun).forEach(function (alan) {
    console.log(alan + ' → ' + t.sutun[alan] + '. sütun ("' + basliklar[t.sutun[alan] - 1] + '")');
  });
  // E-posta izni de bu adımda istensin diye kota sorgulanıyor.
  console.log('Kalan günlük e-posta kotası: ' + MailApp.getRemainingDailyQuota());
}

/** Tablodaki tüm açık metin şifreleri şifreler (geri alınamaz). */
function tumSifreleriHashle() {
  kilitle_(function () {
    const t = tablo_();
    const ss = SPREADSHEET_ID ? SpreadsheetApp.openById(SPREADSHEET_ID) : SpreadsheetApp.getActiveSpreadsheet();
    const sh = SHEET_NAME ? ss.getSheetByName(SHEET_NAME) : ss.getSheets()[0];
    let n = 0;
    for (let satir = 2; satir <= sh.getLastRow(); satir++) {
      const s = String(t.oku(satir, 'sifre') || '');
      if (s && !s.startsWith('h1$')) { t.yaz(satir, 'sifre', sifreHash_(s)); n++; }
    }
    console.log(n + ' şifre dönüştürüldü.');
  });
}
