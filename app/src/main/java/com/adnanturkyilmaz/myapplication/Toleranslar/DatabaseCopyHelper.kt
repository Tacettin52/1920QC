package com.adnanturkyilmaz.myapplication.Toleranslar

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

/**
 * assets klasöründeki hazır SQLite veritabanını uygulamanın veritabanı klasörüne kopyalar.
 *
 * Önceki sürümdeki sorunlar:
 *  - Paket adı başka bir projeden kalmıştı (com.info.sqlitekullanimihazirveritabani).
 *  - Yol "/data/data/..." diye elle yazılmıştı.
 *  - Veritabanı bir kez kopyalandıktan sonra hiç güncellenmiyordu; assets'teki dosyayı
 *    değiştirseniz bile eski kullanıcılar eski tabloyu görüyordu.
 *
 * assets'teki .sqlite dosyasını her değiştirdiğinizde [DB_SURUMU]'nü 1 artırın;
 * telefonlardaki kopya otomatik yenilenir.
 */
class DatabaseCopyHelper(context: Context) {

    private val appContext = context.applicationContext
    private val dbDosyasi: File = appContext.getDatabasePath(DB_NAME)

    fun ac(): SQLiteDatabase {
        val prefs = appContext.getSharedPreferences("veritabani", Context.MODE_PRIVATE)
        if (!dbDosyasi.exists() || prefs.getInt(DB_NAME, 0) < DB_SURUMU) {
            kopyala()
            prefs.edit().putInt(DB_NAME, DB_SURUMU).apply()
        }
        return SQLiteDatabase.openDatabase(dbDosyasi.path, null, SQLiteDatabase.OPEN_READONLY)
    }

    private fun kopyala() {
        dbDosyasi.parentFile?.mkdirs()
        val gecici = File(dbDosyasi.path + ".tmp")
        appContext.assets.open(DB_NAME).use { giris ->
            gecici.outputStream().use { cikis -> giris.copyTo(cikis) }
        }
        // Yarım kalmış kopya bırakmamak için önce geçici dosyaya yazıp sonra yer değiştiriyoruz.
        dbDosyasi.delete()
        File(dbDosyasi.path + "-journal").delete()
        File(dbDosyasi.path + "-wal").delete()
        File(dbDosyasi.path + "-shm").delete()
        if (!gecici.renameTo(dbDosyasi)) {
            gecici.copyTo(dbDosyasi, overwrite = true)
            gecici.delete()
        }
    }

    companion object {
        const val DB_NAME = "tolerans_table_13920.sqlite"
        const val DB_SURUMU = 1
    }
}
