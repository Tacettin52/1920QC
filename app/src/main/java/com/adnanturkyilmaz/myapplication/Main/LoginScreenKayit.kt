package com.adnanturkyilmaz.myapplication.Main

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.R

class LoginScreenKayit : AppCompatActivity() {

    private lateinit var form: KullaniciFormu
    private lateinit var btnKayit: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_screen_kayit)

        form = KullaniciFormu(
            this,
            kullaniciAdi = findViewById(R.id.et_kayit_username),
            sifre = findViewById(R.id.et_kayit_Password),
            ad = findViewById(R.id.et_kayit_name),
            soyad = findViewById(R.id.et_kayit_surname),
            dogumTarihi = findViewById(R.id.et_kayit_birthday),
            kullanici1920 = findViewById(R.id.et_kayit_dhUn),
            sifre1920 = findViewById(R.id.et_kayit_dhpassword)
        )
        btnKayit = findViewById(R.id.btn_kayit_kayit)
        btnKayit.setOnClickListener { kayitOl() }
    }

    private fun kayitOl() {
        // Önce form kontrolü; eskiden alanlar boşken de giriş ekranına geçiliyordu.
        form.hataMesaji()?.let { toast(it); return }

        beklemede(true)
        // Kullanıcı adı ve cihaz tekrarı artık sunucuda kontrol ediliyor
        // (eskiden bunun için tüm kullanıcı listesi telefona indiriliyordu).
        UserApi.kayit(this, form.parametreler(),
            onOk = {
                toast("Kaydınız oluşturulmuştur. Giriş yapabilirsiniz.")
                val intent = Intent(this, LoginScreen::class.java)
                intent.putExtra("un", form.kullaniciAdi.text.toString().trim())
                startActivity(intent)
                finish()
            },
            onHata = { mesaj, _ -> beklemede(false); toast(mesaj) }
        )
    }

    private fun beklemede(bekliyor: Boolean) {
        btnKayit.isEnabled = !bekliyor
        btnKayit.alpha = if (bekliyor) 0.5f else 1f
    }

    private fun toast(mesaj: String) = Toast.makeText(this, mesaj, Toast.LENGTH_LONG).show()
}
