package com.adnanturkyilmaz.myapplication.Main

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.R

class LoginScreenGuncelleme : AppCompatActivity() {

    private lateinit var form: KullaniciFormu
    private lateinit var btnKaydet: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_screen_guncelleme)

        form = KullaniciFormu(
            this,
            kullaniciAdi = findViewById(R.id.et_kayit_usernamee),
            sifre = findViewById(R.id.et_kayit_Passwordd),
            ad = findViewById(R.id.et_kayit_namee),
            soyad = findViewById(R.id.et_kayit_surnamee),
            dogumTarihi = findViewById(R.id.et_kayit_birthdayy),
            kullanici1920 = findViewById(R.id.et_kayit_dhUnn),
            sifre1920 = findViewById(R.id.et_kayit_dhpasswordd),
            sifreZorunlu = false
        )
        // Kullanıcı adı satır anahtarı olarak kullanıldığı için değiştirilemesin.
        form.kullaniciAdi.isEnabled = false
        btnKaydet = findViewById(R.id.btn_kayit_kayitt)
        btnKaydet.setOnClickListener { guncelle() }

        bilgileriGetir()
    }

    /** Güncel bilgiler sunucudan gelir; 1920 bilgileri artık telefonda saklanmıyor. */
    private fun bilgileriGetir() {
        val kullanici = Oturum.kullanici(this)
        val token = Oturum.token(this)
        if (kullanici.isNullOrEmpty() || token.isNullOrEmpty()) { oturumBitti(); return }

        beklemede(true)
        UserApi.oturum(this, kullanici, token,
            onOk = { profil ->
                form.doldur(profil)
                beklemede(false)
            },
            onHata = { mesaj, kod ->
                if (kod == UserApi.KOD_OTURUM) oturumBitti()
                else { toast("$mesaj Bilgiler yüklenemedi."); finish() }
            }
        )
    }

    private fun guncelle() {
        form.hataMesaji()?.let { toast(it); return }
        val kullanici = Oturum.kullanici(this) ?: return oturumBitti()
        val token = Oturum.token(this) ?: return oturumBitti()

        beklemede(true)
        UserApi.guncelle(this, kullanici, token, form.parametreler(),
            onOk = { profil ->
                Oturum.kaydet(this, profil)
                toast("Bilgileriniz güncellendi.")
                finish()
            },
            onHata = { mesaj, kod ->
                beklemede(false)
                if (kod == UserApi.KOD_OTURUM) oturumBitti() else toast(mesaj)
            }
        )
    }

    private fun oturumBitti() {
        Oturum.yerelTemizle(this)
        toast("Oturumunuzun süresi doldu, lütfen tekrar giriş yapın.")
        startActivity(Intent(this, LoginScreen::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        finish()
    }

    private fun beklemede(bekliyor: Boolean) {
        btnKaydet.isEnabled = !bekliyor
        btnKaydet.alpha = if (bekliyor) 0.5f else 1f
    }

    private fun toast(mesaj: String) = Toast.makeText(this, mesaj, Toast.LENGTH_LONG).show()
}
