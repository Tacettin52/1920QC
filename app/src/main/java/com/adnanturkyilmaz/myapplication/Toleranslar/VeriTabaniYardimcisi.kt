package com.adnanturkyilmaz.myapplication.Toleranslar

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase

/**
 * Tolerans veritabanına erişim.
 *
 * Önceki sürüm SQLiteOpenHelper'dan türüyordu ve onCreate içinde assets'tekinden farklı isimde
 * boş bir tablo oluşturuyordu; DAO ise üçüncü bir isimle ("..._13920") sorgu yaptığı için
 * EN 13920 ekranı açılırken "no such table" hatasıyla çöküyordu.
 * Artık doğrudan assets'ten kopyalanan hazır veritabanı salt-okunur açılıyor.
 */
class VeriTabaniYardimcisi(context: Context) {

    private val baglanti = lazy { DatabaseCopyHelper(context).ac() }
    val db: SQLiteDatabase by baglanti

    fun close() {
        if (baglanti.isInitialized()) db.close()
    }
}

/** "4,5" gibi virgüllü metinleri de sayıya çevirir (tablolarda bazı değerler metin olarak duruyor). */
fun Cursor.sayi(kolon: String): Double {
    val i = getColumnIndexOrThrow(kolon)
    return getString(i)?.replace(',', '.')?.trim()?.toDoubleOrNull() ?: 0.0
}

fun Cursor.metin(kolon: String): String = getString(getColumnIndexOrThrow(kolon)) ?: ""
