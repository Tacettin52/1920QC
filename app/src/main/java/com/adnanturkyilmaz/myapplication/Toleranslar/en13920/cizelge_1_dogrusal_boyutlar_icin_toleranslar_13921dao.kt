package com.adnanturkyilmaz.myapplication.Toleranslar.en13920

import com.adnanturkyilmaz.myapplication.Toleranslar.VeriTabaniYardimcisi
import com.adnanturkyilmaz.myapplication.Toleranslar.sayi

class cizelge_1_dogrusal_boyutlar_icin_toleranslar_13921dao {

    // Önceden "..._13920" diye var olmayan bir tablo sorgulanıyordu → uygulama çöküyordu.
    private val tablo = "cizelge_1_dogrusal_boyutlar_icin_toleranslar"

    fun getir(vt: VeriTabaniYardimcisi, sinif: String): cizelge_1_dogrusal_boyutlar_icin_toleranslar_13921? =
        vt.db.rawQuery("SELECT * FROM $tablo WHERE tolerans_sinifi = ?", arrayOf(sinif)).use { c ->
            if (!c.moveToFirst()) return@use null
            cizelge_1_dogrusal_boyutlar_icin_toleranslar_13921(
                sinif,
                c.sayi("t2to30").toInt(),
                c.sayi("t30to120").toInt(),
                c.sayi("t120to400").toInt(),
                c.sayi("t400to1000").toInt(),
                c.sayi("t1000to2000").toInt(),
                c.sayi("t2000to4000").toInt(),
                c.sayi("t4000to8000").toInt(),
                c.sayi("t8000to12000").toInt(),
                c.sayi("t12000to16000").toInt(),
                c.sayi("t16000to20000").toInt(),
                c.sayi("t20000toover").toInt()
            )
        }
}
