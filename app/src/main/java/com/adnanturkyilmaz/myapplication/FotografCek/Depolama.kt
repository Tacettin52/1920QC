package com.adnanturkyilmaz.myapplication.FotografCek

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.ContextCompat
import java.io.File
import java.util.concurrent.Executors

/**
 * Fotoğraf/video depolama.
 *
 * Play Store, "Tüm dosyalara erişim" (MANAGE_EXTERNAL_STORAGE) iznini kamera uygulamalarına
 * vermiyor. Bu yüzden:
 *  - Proje klasörleri uygulamaya ait klasörde tutulur (izin gerekmez):
 *      Android/data/com.adnanturkyilmaz.myapplication/files/Deha Tech/<proje>/<yyyy.MM.dd>/
 *    Uygulama içi galeri, klasör yeniden adlandırma ve silme burada çalışır.
 *  - Her çekimin bir kopyası telefon galerisine de eklenir (izin gerekmez, Android 10+):
 *      Pictures/Deha Tech/<proje>/<gün>/   ve   Movies/Deha Tech/<proje>/<gün>/
 *    Böylece fotoğraflar galeride görünür, bilgisayara USB ile aktarılabilir ve uygulama
 *    silinse bile kaybolmaz.
 */
object Depolama {

    const val KLASOR = "Deha Tech"
    private const val TAG = "Depolama"
    private val arkaPlan = Executors.newSingleThreadExecutor()

    /** Proje klasörlerinin bulunduğu kök klasör. */
    fun kok(context: Context): File {
        val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, KLASOR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /** Klasör adında sorun çıkaracak karakterleri temizler ("/" alt klasör oluşturuyordu). */
    fun gecerliKlasorAdi(ad: String): String =
        ad.trim().replace(Regex("[\\\\/:*?\"<>|]"), "-").trim('.', ' ')

    /**
     * Çekilen dosyanın bir kopyasını arka planda telefon galerisine ekler.
     * Dosya yolu .../<proje>/<gün>/<dosya> yapısında olmalıdır.
     */
    fun galeriyeKopyala(context: Context, dosya: File, video: Boolean) {
        val appContext = context.applicationContext
        val gun = dosya.parentFile?.name.orEmpty()
        val proje = dosya.parentFile?.parentFile?.name.orEmpty()
        arkaPlan.execute {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    mediaStoreKopya(appContext, dosya, proje, gun, video)
                } else {
                    eskiAndroidKopya(appContext, dosya, proje, gun, video)
                }
            } catch (e: Exception) {
                // Galeri kopyası olmasa da asıl dosya proje klasöründe duruyor.
                Log.e(TAG, "Galeriye kopyalanamadı: ${dosya.name}", e)
            }
        }
    }

    private fun mediaStoreKopya(context: Context, dosya: File, proje: String, gun: String, video: Boolean) {
        val anaKlasor = if (video) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
        val koleksiyon = if (video) MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        else MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

        val degerler = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, dosya.name)
            put(MediaStore.MediaColumns.MIME_TYPE, if (video) "video/mp4" else "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, listOf(anaKlasor, KLASOR, proje, gun)
                .filter { it.isNotEmpty() }.joinToString("/") + "/")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(koleksiyon, degerler) ?: return
        try {
            resolver.openOutputStream(uri)?.use { cikis -> dosya.inputStream().use { it.copyTo(cikis) } }
            degerler.clear()
            degerler.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, degerler, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
    }

    /** Android 9 (API 28): MediaStore'da klasör belirlenemediği için dosya yoluyla yazılır. */
    @Suppress("DEPRECATION")
    private fun eskiAndroidKopya(context: Context, dosya: File, proje: String, gun: String, video: Boolean) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) return
        val anaKlasor = Environment.getExternalStoragePublicDirectory(
            if (video) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
        )
        val hedef = File(File(File(File(anaKlasor, KLASOR), proje), gun), dosya.name)
        hedef.parentFile?.mkdirs()
        dosya.copyTo(hedef, overwrite = true)
        MediaScannerConnection.scanFile(context, arrayOf(hedef.path), null, null)
    }
}
