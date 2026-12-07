package com.adnanturkyilmaz.myapplication.Main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import com.adnanturkyilmaz.myapplication.BuildConfig
import com.adnanturkyilmaz.myapplication.FotografCek.FotografCek
import com.adnanturkyilmaz.myapplication.KaynakMuhendisligi.IsiGirdisiHesapla.kayMuhUyg
import com.adnanturkyilmaz.myapplication.R
import com.adnanturkyilmaz.myapplication.Toleranslar.MainTolerance
import com.adnanturkyilmaz.myapplication.Yemeklistesi.YemekActivity
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var navView: NavigationView

    private companion object {
        private const val TAG = "MainActivity"
        /** Sunucu e-posta gönderemezse telefonun e-posta uygulaması bu adreslerle açılır. */
        private val YARDIM_ADRESLERI = arrayOf("t.topduman@outlook.com", "adnanturkyilmaz@hotmail.com")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        //Navigation Drawer
        val drawerLayout: DrawerLayout = findViewById(R.id.drawerLayout)
        navView = findViewById(R.id.nav_view)
        toggle = ActionBarDrawerToggle(this, drawerLayout, R.string.open, R.string.close)
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        kullaniciAdiniGoster()
        navView.setNavigationItemSelectedListener {
            when (it.itemId) {
                R.id.update_my_information -> startActivity(Intent(this, LoginScreenGuncelleme::class.java))
                R.id.yardim -> helpMe()
                R.id.cikis -> showYesNoQuestion()
                R.id.hesap_sil -> hesapSilSor()
            }
            true
        }

        bilgileriYenile()

        // Fotoğraf: depolama izni artık gerekmiyor (bkz. FotografCek/Depolama.kt).
        findViewById<ImageView>(R.id.imageView).setOnClickListener {
            startActivity(Intent(this, FotografCek::class.java))
        }
        findViewById<ImageView>(R.id.imageView2).setOnClickListener {
            startActivity(Intent(this, kayMuhUyg::class.java))
        }
        findViewById<ImageView>(R.id.imageView7).setOnClickListener {
            startActivity(Intent(this, YemekActivity::class.java))
        }
        findViewById<ImageView>(R.id.imageView10).setOnClickListener {
            startActivity(Intent(this, MainTolerance::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Bilgi güncelleme ekranından dönünce menüdeki isim de güncel olsun.
        kullaniciAdiniGoster()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (toggle.onOptionsItemSelected(item)) return true
        return super.onOptionsItemSelected(item)
    }

    /** Arka planda kullanıcı bilgilerini (durum, foto nick vb.) sunucudan tazeler. */
    private fun bilgileriYenile() {
        val kullanici = Oturum.kullanici(this) ?: return
        val token = Oturum.token(this) ?: return
        UserApi.oturum(this, kullanici, token,
            onOk = { profil ->
                Oturum.kaydet(this, profil)
                kullaniciAdiniGoster()
                if (profil.durum == Oturum.DURUM_KILITLI) {
                    startActivity(Intent(this, BakimActivity::class.java))
                    finish()
                }
            },
            onHata = { mesaj, kod ->
                if (kod == UserApi.KOD_OTURUM) {
                    // Başka cihazdan giriş yapılmış ya da hesap silinmiş.
                    Oturum.yerelTemizle(this)
                    toast("Oturumunuzun süresi doldu, lütfen tekrar giriş yapın.")
                    startActivity(Intent(this, LoginScreen::class.java))
                    finish()
                } else {
                    // Çevrimdışıyken her açılışta hata göstermeye gerek yok.
                    Log.w(TAG, "Kullanıcı bilgileri yenilenemedi: $mesaj")
                }
            }
        )
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    private fun showYesNoQuestion() {
        AlertDialog.Builder(this)
            .setTitle("Kullanıcı çıkışı")
            .setMessage("Kullanıcı hesabınızdan çıkış yapmak istediğinize emin misiniz?")
            .setIcon(R.drawable.exit_to_app)
            .setPositiveButton("Evet") { _, _ ->
                Oturum.cikis(this)
                startActivity(Intent(this, LoginScreen::class.java))
                finish()
            }
            .setNegativeButton("Hayır", null)
            .show()
    }

    /** Play Store şartı: kullanıcı hesabını uygulama içinden silebilmeli. */
    private fun hesapSilSor() {
        val sifreAlani = EditText(this).apply {
            hint = "Şifreniz"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val kap = android.widget.FrameLayout(this).apply {
            val p = (20 * resources.displayMetrics.density).toInt()
            setPadding(p, p / 2, p, 0)
            addView(sifreAlani)
        }
        AlertDialog.Builder(this)
            .setTitle("Hesabımı sil")
            .setMessage("Hesabınız ve sunucudaki tüm bilgileriniz kalıcı olarak silinecek. " +
                    "Telefondaki fotoğraflarınız silinmez. Onaylamak için şifrenizi girin.")
            .setView(kap)
            .setPositiveButton("Kalıcı olarak sil") { _, _ -> hesapSil(sifreAlani.text.toString()) }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun hesapSil(sifre: String) {
        val kullanici = Oturum.kullanici(this)
        val token = Oturum.token(this)
        if (sifre.isEmpty()) { toast("Şifre girmediniz."); return }
        if (kullanici.isNullOrEmpty() || token.isNullOrEmpty()) { toast("Önce giriş yapmalısınız."); return }
        UserApi.hesapSil(this, kullanici, token, sifre,
            onOk = {
                Oturum.yerelTemizle(this)
                toast("Hesabınız silindi.")
                startActivity(Intent(this, LoginScreen::class.java))
                finish()
            },
            onHata = { mesaj, _ -> toast(mesaj) }
        )
    }

    private fun helpMe() {
        val dialogLayout = layoutInflater.inflate(R.layout.help_edit_text_layout, null)
        val editText = dialogLayout.findViewById<EditText>(R.id.mainhelp_et_edittext)
        AlertDialog.Builder(this)
            .setTitle("Yardım")
            .setView(dialogLayout)
            .setPositiveButton("Gönder") { _, _ -> yardimGonder(editText.text.toString().trim()) }
            .setNegativeButton("İptal", null)
            .show()
    }

    /**
     * Yardım talebi sunucu üzerinden e-posta olarak iki adrese gider
     * (önceden "Gönder" hiçbir şey yapmıyordu). Sunucuya ulaşılamazsa telefonun
     * e-posta uygulaması aynı adreslerle açılır.
     */
    private fun yardimGonder(mesaj: String) {
        if (mesaj.isEmpty()) {
            toast("Lütfen yardım almak istediğiniz konuyu yazın.")
            return
        }
        val kullanici = Oturum.kullanici(this)
        val token = Oturum.token(this)
        if (kullanici.isNullOrEmpty() || token.isNullOrEmpty()) {
            epostaIleGonder(mesaj)
            return
        }
        UserApi.yardim(this, kullanici, token, mesaj,
            onOk = { toast("Yardım talebiniz gönderildi.") },
            onHata = { _, _ -> epostaIleGonder(mesaj) }
        )
    }

    private fun epostaIleGonder(mesaj: String) {
        val kim = "${Oturum.adSoyad(this)} (${Oturum.kullanici(this).orEmpty()})"
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            putExtra(Intent.EXTRA_EMAIL, YARDIM_ADRESLERI)
            putExtra(Intent.EXTRA_SUBJECT, "1920 QC - Yardım talebi")
            putExtra(Intent.EXTRA_TEXT, "$mesaj\n\n---\nGönderen: $kim\nSürüm: ${BuildConfig.VERSION_NAME}")
        }
        try {
            startActivity(Intent.createChooser(intent, "Sunucuya ulaşılamadı. E-posta ile gönderin"))
        } catch (e: Exception) {
            toast("Yardım talebi gönderilemedi ve telefonda e-posta uygulaması bulunamadı.")
        }
    }

    private fun kullaniciAdiniGoster() {
        val header = navView.getHeaderView(0)
        val tv: TextView = header.findViewById(R.id.user_name22)
        tv.text = Oturum.adSoyad(this)
    }
}
