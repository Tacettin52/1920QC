package com.adnanturkyilmaz.myapplication.Main

import android.content.Context
import android.content.SharedPreferences

/**
 * Giriş yapan kullanıcının telefonda tutulan bilgileri.
 *
 * Telefonda artık ŞİFRE SAKLANMIYOR (ne uygulama şifresi ne de 1920 şifresi); sadece sunucunun
 * verdiği oturum anahtarı (token) ve ekranda gösterilen ad/soyad gibi bilgiler tutuluyor.
 */
object Oturum {
    private const val PREFS = "Usersinformation"

    const val KULLANICI = "kullanici"
    const val TOKEN = "token"
    const val AD = "Name"
    const val SOYAD = "Surname"
    const val DOGUM_TARIHI = "UserBirthday"
    const val FOTO_NICK = "UserPhotoNick" // Kamera bu anahtarı okuyor.
    const val DURUM = "VIP"               // Eski sürümlerle uyumlu kalsın diye anahtar adı değiştirilmedi.

    /** Eski sürümlerin açık metin sakladığı anahtarlar; ilk açılışta silinir. */
    const val ESKI_SIFRE = "sifre"
    private val ESKI_ANAHTARLAR = listOf(ESKI_SIFRE, "1920Username", "1920UserPassword", "1920UserSurname", "Birthday")

    const val DURUM_AKTIF = "Aktif"
    const val DURUM_VIP = "VIP"
    const val DURUM_KILITLI = "Kilitli"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun kaydet(context: Context, profil: UserApi.Profil, token: String? = null) {
        val e = prefs(context).edit()
            .putString(KULLANICI, profil.kullanici)
            .putString(AD, profil.ad)
            .putString(SOYAD, profil.soyad)
            .putString(DOGUM_TARIHI, profil.dogum)
            .putString(FOTO_NICK, profil.fotoNick)
            .putString(DURUM, profil.durum)
        if (token != null) e.putString(TOKEN, token)
        ESKI_ANAHTARLAR.forEach { e.remove(it) }
        e.apply()
    }

    fun kullanici(context: Context): String? = prefs(context).getString(KULLANICI, null)
    fun token(context: Context): String? = prefs(context).getString(TOKEN, null)
    fun durum(context: Context): String? = prefs(context).getString(DURUM, null)
    fun adSoyad(context: Context): String =
        "${prefs(context).getString(AD, "")} ${prefs(context).getString(SOYAD, "")}".trim()

    fun girisYapilmis(context: Context) = !kullanici(context).isNullOrEmpty() && !token(context).isNullOrEmpty()

    /** Eski sürümden kalan, telefonda açık metin saklanmış şifre (yalnızca bir kez token almak için). */
    fun eskiSifre(context: Context): String? = prefs(context).getString(ESKI_SIFRE, null)

    fun yeniOturumGerekli(context: Context) = !girisYapilmis(context) &&
            !kullanici(context).isNullOrEmpty() && !eskiSifre(context).isNullOrEmpty()

    fun aktifMi(durum: String?) = durum == DURUM_AKTIF || durum == DURUM_VIP

    fun cikis(context: Context) {
        val k = kullanici(context)
        val t = token(context)
        if (!k.isNullOrEmpty() && !t.isNullOrEmpty()) UserApi.cikis(context, k, t)
        prefs(context).edit().clear().apply()
    }

    /** Sunucu oturumu tanımadığında: sunucuya haber vermeden yerel bilgileri temizler. */
    fun yerelTemizle(context: Context) = prefs(context).edit().clear().apply()
}
