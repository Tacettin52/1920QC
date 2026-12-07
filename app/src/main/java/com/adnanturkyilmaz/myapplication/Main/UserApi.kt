package com.adnanturkyilmaz.myapplication.Main

import android.content.Context
import com.adnanturkyilmaz.myapplication.BuildConfig
import com.android.volley.DefaultRetryPolicy
import com.android.volley.NoConnectionError
import com.android.volley.TimeoutError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

/**
 * Google Apps Script sunucusu ile konuşan tek yer (sunucu kodu: proje kökündeki apps-script/Kod.gs).
 *
 * Güvenlik: Eskiden tüm kullanıcıların şifreleri telefona indiriliyor ve kontrol telefonda
 * yapılıyordu. Artık şifre sadece giriş anında sunucuya gönderiliyor, sunucu bir oturum
 * anahtarı (token) veriyor ve telefonda şifre saklanmıyor.
 */
object UserApi {

    /**
     * UsersDataBase Apps Script projesinin "1920QC v2.13 - guvenli giris" dağıtımı (07.12.2026).
     * Eski sürümlerin kullandığı adres (AKfycbwo1Nj...) ayrı bir dağıtım olarak hâlâ açık;
     * herkes yeni sürüme geçince Apps Script'te "Dağıtımları yönet" ekranından arşivlenmeli.
     */
    const val URL =
        "https://script.google.com/macros/s/AKfycbwM0aoFGpcxWfZKvzeemaO19FxT4iSx097NrogPBUyuxwUspSeN5YTGUpHgOhhr6Bhu/exec"

    /** Ağ hatalarında dönen kod; sunucunun verdiği hata kodlarından ayırmak için. */
    const val KOD_AG = "AG"
    /** Sunucu oturumu tanımadığında (başka cihazdan giriş, çıkış, silinmiş hesap). */
    const val KOD_OTURUM = "OTURUM"

    // Apps Script bazen 5-10 sn sürebiliyor; Volley'in varsayılanı (2,5 sn) yetmiyor.
    private const val TIMEOUT_MS = 15_000

    data class Profil(
        val kullanici: String,
        val ad: String,
        val soyad: String,
        val dogum: String,
        val durum: String,
        val fotoNick: String,
        val k1920: String,
        val s1920: String
    )

    fun giris(
        context: Context, kullanici: String, sifre: String,
        onOk: (token: String, profil: Profil) -> Unit, onHata: (String, String) -> Unit
    ) = cagir(context, mapOf("action" to "login", "kullanici" to kullanici, "sifre" to sifre),
        onOk = { onOk(it.getString("token"), profil(it.getJSONObject("kullanici"))) }, onHata = onHata)

    fun oturum(
        context: Context, kullanici: String, token: String,
        onOk: (Profil) -> Unit, onHata: (String, String) -> Unit, timeoutMs: Int = TIMEOUT_MS
    ) = cagir(context, mapOf("action" to "oturum", "kullanici" to kullanici, "token" to token),
        timeoutMs = timeoutMs, onOk = { onOk(profil(it.getJSONObject("kullanici"))) }, onHata = onHata)

    fun kayit(context: Context, form: Map<String, String>, onOk: () -> Unit, onHata: (String, String) -> Unit) =
        cagir(context, form + ("action" to "register"), onOk = { onOk() }, onHata = onHata)

    fun guncelle(
        context: Context, kullanici: String, token: String, form: Map<String, String>,
        onOk: (Profil) -> Unit, onHata: (String, String) -> Unit
    ) = cagir(context, form + mapOf("action" to "update", "kullanici" to kullanici, "token" to token),
        onOk = { onOk(profil(it.getJSONObject("kullanici"))) }, onHata = onHata)

    fun yardim(
        context: Context, kullanici: String, token: String, mesaj: String,
        onOk: () -> Unit, onHata: (String, String) -> Unit
    ) = cagir(context, mapOf(
        "action" to "yardim", "kullanici" to kullanici, "token" to token,
        "mesaj" to mesaj, "surum" to BuildConfig.VERSION_NAME
    ), onOk = { onOk() }, onHata = onHata)

    /** Hesabı ve sunucudaki tüm bilgileri kalıcı olarak siler (Play Store şartı). */
    fun hesapSil(
        context: Context, kullanici: String, token: String, sifre: String,
        onOk: () -> Unit, onHata: (String, String) -> Unit
    ) = cagir(context, mapOf("action" to "hesapSil", "kullanici" to kullanici, "token" to token, "sifre" to sifre),
        onOk = { onOk() }, onHata = onHata)

    /** Play Console'a "Hesap silme URL'si" olarak girilecek adres. */
    const val HESAP_SILME_SAYFASI = "$URL?sayfa=hesap-sil"

    fun cikis(context: Context, kullanici: String, token: String) =
        cagir(context, mapOf("action" to "cikis", "kullanici" to kullanici, "token" to token),
            onOk = {}, onHata = { _, _ -> })

    private fun cagir(
        context: Context,
        params: Map<String, String>,
        timeoutMs: Int = TIMEOUT_MS,
        onOk: (JSONObject) -> Unit,
        onHata: (mesaj: String, kod: String) -> Unit
    ) {
        val request = object : StringRequest(
            Method.POST, URL,
            { yanit ->
                val json = try { JSONObject(yanit) } catch (e: Exception) { null }
                when {
                    json == null -> onHata("Sunucudan gelen yanıt okunamadı.", "YANIT")
                    json.optBoolean("ok") -> try {
                        onOk(json)
                    } catch (e: Exception) {
                        onHata("Sunucudan gelen veri okunamadı.", "YANIT")
                    }
                    else -> onHata(json.optString("hata", "Bilinmeyen hata."), json.optString("kod", "HATA"))
                }
            },
            { hata ->
                val mesaj = when (hata) {
                    is NoConnectionError -> "İnternet bağlantısı yok."
                    is TimeoutError -> "Sunucu yanıt vermedi. Lütfen tekrar deneyin."
                    else -> "Sunucu hatası (${hata.networkResponse?.statusCode ?: hata.javaClass.simpleName})."
                }
                onHata(mesaj, KOD_AG)
            }
        ) {
            override fun getParams(): MutableMap<String, String> = HashMap(params)
        }
        request.setRetryPolicy(DefaultRetryPolicy(timeoutMs, 0, 1f))
        request.setShouldCache(false)
        Volley.newRequestQueue(context.applicationContext).add(request)
    }

    private fun profil(o: JSONObject) = Profil(
        kullanici = o.optString("kullanici"),
        ad = o.optString("ad"),
        soyad = o.optString("soyad"),
        dogum = o.optString("dogum"),
        durum = o.optString("durum"),
        fotoNick = o.optString("fotoNick"),
        k1920 = o.optString("k1920").takeIf { it != "-" }.orEmpty(),
        s1920 = o.optString("s1920").takeIf { it != "-" }.orEmpty()
    )
}
