package com.adnanturkyilmaz.myapplication.Main

import android.app.Activity
import android.app.DatePickerDialog
import android.provider.Settings
import android.widget.EditText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Kayıt ve Bilgi Güncelleme ekranlarının ortak form mantığı.
 * İki ekran neredeyse aynı kodu kopyalıyordu; güncelleme ekranındaki tarih seçici
 * yanlışlıkla kayıt ekranının alanına yazmaya çalıştığı için çöküyordu.
 *
 * @param sifreZorunlu Kayıtta şifre zorunlu; güncellemede boş bırakılırsa şifre değişmez.
 */
class KullaniciFormu(
    private val activity: Activity,
    val kullaniciAdi: EditText,
    val sifre: EditText,
    val ad: EditText,
    val soyad: EditText,
    val dogumTarihi: EditText,
    val kullanici1920: EditText,
    val sifre1920: EditText,
    private val sifreZorunlu: Boolean = true
) {
    init {
        // Doğum tarihi elle yazılmasın, takvimden seçilsin.
        dogumTarihi.isFocusableInTouchMode = false
        dogumTarihi.isLongClickable = false
        dogumTarihi.setOnClickListener { tarihSec() }
        if (!sifreZorunlu) sifre.hint = "Yeni şifre (boş bırakırsanız değişmez)"
    }

    val cihazId: String
        get() = Settings.Secure.getString(activity.contentResolver, Settings.Secure.ANDROID_ID) ?: ""

    /** Form geçerli mi? Değilse kullanıcıya gösterilecek mesajı döner, geçerliyse null. */
    fun hataMesaji(): String? {
        val yeniSifre = sifre.text.toString()
        return when {
            kullaniciAdi.metin().isEmpty() || ad.metin().isEmpty() || soyad.metin().isEmpty() ||
                    (sifreZorunlu && yeniSifre.isEmpty()) -> "Zorunlu alanlar boş bırakılamaz."
            yeniSifre.isNotEmpty() && yeniSifre.length < 4 -> "Şifre en az 4 karakter olmalıdır."
            cihazId.isEmpty() -> "Cihaz kimliği okunamadı."
            else -> null
        }
    }

    fun doldur(profil: UserApi.Profil) {
        kullaniciAdi.setText(profil.kullanici)
        sifre.setText("")
        ad.setText(profil.ad)
        soyad.setText(profil.soyad)
        dogumTarihi.setText(profil.dogum)
        kullanici1920.setText(profil.k1920)
        sifre1920.setText(profil.s1920)
    }

    /** Apps Script'e gönderilecek form alanları (sütun/parametre adları eskisiyle aynı). */
    fun parametreler(): Map<String, String> = mapOf(
        "userMAC" to cihazId,
        "userName" to ad.metin(),
        "userSurname" to soyad.metin(),
        "userKullaniciadi" to kullaniciAdi.metin(),
        "userPassword" to sifre.text.toString(),
        "user1920username" to kullanici1920.metin().ifEmpty { "-" },
        "user1920password" to sifre1920.text.toString().ifEmpty { "-" },
        "userBirthday" to dogumTarihi.metin().ifEmpty { "01.01.2023" }
    )

    private fun tarihSec() {
        val takvim = Calendar.getInstance()
        val format = SimpleDateFormat("dd.MM.yyyy", Locale.UK)
        // Alanda tarih varsa takvim o tarihte açılsın.
        runCatching { format.parse(dogumTarihi.metin()) }.getOrNull()?.let { takvim.time = it }
        DatePickerDialog(
            activity,
            { _, yil, ay, gun ->
                takvim.set(yil, ay, gun)
                dogumTarihi.setText(format.format(takvim.time))
            },
            takvim.get(Calendar.YEAR), takvim.get(Calendar.MONTH), takvim.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun EditText.metin() = text.toString().trim()
}
