package com.adnanturkyilmaz.myapplication.Main

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.R

class LoginScreen : AppCompatActivity() {

    private lateinit var etKullanici: EditText
    private lateinit var etSifre: EditText
    private lateinit var btnGiris: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_screen)

        etKullanici = findViewById(R.id.et_login_UserName)
        etSifre = findViewById(R.id.et_login_Password)
        btnGiris = findViewById(R.id.btn_login_giris)

        // Kayıt sayfasından dönülürse kullanıcı adı hazır gelsin (şifre artık taşınmıyor).
        intent.getStringExtra("un")?.takeIf { it.isNotEmpty() }?.let { etKullanici.setText(it) }

        btnGiris.setOnClickListener {
            closeKeyboard(btnGiris)
            val kullanici = etKullanici.text.toString().trim()
            val sifre = etSifre.text.toString()
            when {
                kullanici.isEmpty() && sifre.isEmpty() -> toast("Lütfen Kullanıcı Adı ve Parola giriniz.")
                kullanici.isEmpty() -> toast("Lütfen kullanıcı adınızı giriniz.")
                sifre.isEmpty() -> toast("Lütfen şifrenizi giriniz.")
                else -> girisYap(kullanici, sifre)
            }
        }

        findViewById<TextView>(R.id.tw_login_kayit).setOnClickListener {
            startActivity(Intent(this, LoginScreenKayit::class.java))
        }
    }

    private fun girisYap(kullanici: String, sifre: String) {
        beklemede(true)
        // Şifre kontrolü artık sunucuda yapılıyor; telefona kimsenin şifresi inmiyor.
        UserApi.giris(this, kullanici, sifre,
            onOk = { token, profil ->
                beklemede(false)
                Oturum.kaydet(this, profil, token)
                when {
                    Oturum.aktifMi(profil.durum) -> {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                    profil.durum == Oturum.DURUM_KILITLI -> {
                        startActivity(Intent(this, BakimActivity::class.java))
                        finish()
                    }
                    else -> {
                        Oturum.yerelTemizle(this)
                        toast("Hesabınız henüz aktif değil.")
                    }
                }
            },
            onHata = { mesaj, _ ->
                beklemede(false)
                toast(mesaj)
            }
        )
    }

    private fun beklemede(bekliyor: Boolean) {
        btnGiris.isEnabled = !bekliyor
        btnGiris.alpha = if (bekliyor) 0.5f else 1f
    }

    private fun toast(mesaj: String) = Toast.makeText(this, mesaj, Toast.LENGTH_LONG).show()

    //Klavyenin kapatılması için kullanılan fonksiyondur.
    private fun closeKeyboard(view: View) {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }
}
