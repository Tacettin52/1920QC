package com.adnanturkyilmaz.myapplication.Main

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.R
import com.adnanturkyilmaz.myapplication.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private val splashSuresi = 1600L
    private val handler = Handler(Looper.getMainLooper())
    private var baslangic = 0L
    private var yonlendirildi = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        val animasyon1 = AnimationUtils.loadAnimation(this, R.anim.animasyon1)
        val animasyon2 = AnimationUtils.loadAnimation(this, R.anim.animasyon2)
        binding.imageView6.animation = animasyon1
        binding.baslik.animation = animasyon2
        binding.aciklama.animation = animasyon2

        baslangic = SystemClock.elapsedRealtime()

        when {
            Oturum.girisYapilmis(this) -> oturumuDogrula()
            // Eski sürümden güncellenen telefon: telefonda kayıtlı şifreyle bir kez token al,
            // sonra şifre telefondan silinir.
            Oturum.yeniOturumGerekli(this) -> eskiOturumuTasi()
            else -> git(LoginScreen::class.java)
        }
    }

    private fun oturumuDogrula() {
        // Açılışta en fazla 8 sn bekle; internet yoksa uygulama burada takılı kalmasın.
        UserApi.oturum(this, Oturum.kullanici(this)!!, Oturum.token(this)!!, timeoutMs = 8_000,
            onOk = { profil ->
                Oturum.kaydet(this, profil)
                yonlendir(profil.durum)
            },
            onHata = { mesaj, kod -> hata(mesaj, kod) }
        )
    }

    private fun eskiOturumuTasi() {
        UserApi.giris(this, Oturum.kullanici(this)!!, Oturum.eskiSifre(this)!!,
            onOk = { token, profil ->
                Oturum.kaydet(this, profil, token) // Eski şifre ve 1920 bilgileri burada silinir.
                yonlendir(profil.durum)
            },
            onHata = { mesaj, kod -> hata(mesaj, kod) }
        )
    }

    private fun yonlendir(durum: String) {
        when {
            durum == Oturum.DURUM_KILITLI -> git(BakimActivity::class.java)
            Oturum.aktifMi(durum) -> git(MainActivity::class.java)
            else -> {
                Toast.makeText(this, "Hesabınız aktif değil.", Toast.LENGTH_LONG).show()
                Oturum.yerelTemizle(this)
                git(LoginScreen::class.java)
            }
        }
    }

    private fun hata(mesaj: String, kod: String) {
        if (kod == UserApi.KOD_AG) {
            // Çevrimdışı: daha önce giriş yapılmış ve hesap kilitli değilse uygulamayı aç
            // (kamera, kronometre, hesaplamalar internetsiz de çalışır).
            if (Oturum.durum(this) == Oturum.DURUM_KILITLI) {
                git(BakimActivity::class.java)
            } else {
                Toast.makeText(this, "$mesaj Çevrimdışı devam ediliyor.", Toast.LENGTH_SHORT).show()
                git(MainActivity::class.java)
            }
        } else {
            // Oturum geçersiz (başka cihazdan giriş, şifre değişikliği, silinmiş hesap vb.)
            Oturum.yerelTemizle(this)
            Toast.makeText(this, "Lütfen tekrar giriş yapın.", Toast.LENGTH_LONG).show()
            git(LoginScreen::class.java)
        }
    }

    /** Splash animasyonu en az [splashSuresi] kadar görünsün, sonra hedef ekrana geç. */
    private fun git(hedef: Class<*>) {
        if (yonlendirildi) return
        yonlendirildi = true
        val gecen = SystemClock.elapsedRealtime() - baslangic
        handler.postDelayed({
            if (!isFinishing) {
                startActivity(Intent(this, hedef))
                finish()
            }
        }, (splashSuresi - gecen).coerceAtLeast(0))
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
