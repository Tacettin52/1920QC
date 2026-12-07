package com.adnanturkyilmaz.myapplication.Toleranslar.en13920

import com.adnanturkyilmaz.myapplication.Toleranslar.VeriTabaniYardimcisi
import com.adnanturkyilmaz.myapplication.Toleranslar.sayi

class cizelge_3_dogrusallik_duzlemsellik_ve_paralellik_toleranslari_13920dao {

    private val tablo = "cizelge_3_dogrusallik_duzlemsellik_ve_paralellik_toleranslari"

    fun getir(vt: VeriTabaniYardimcisi, sinif: String): cizelge_3_dogrusallik_duzlemsellik_ve_paralellik_toleranslari_13920? =
        vt.db.rawQuery("SELECT * FROM $tablo WHERE tolerans_sinifi = ?", arrayOf(sinif)).use { c ->
            if (!c.moveToFirst()) return@use null
            cizelge_3_dogrusallik_duzlemsellik_ve_paralellik_toleranslari_13920(
                sinif,
                c.sayi("t30to120"), c.sayi("t120to400"), c.sayi("t400to1000"), c.sayi("t1000to2000"),
                c.sayi("t2000to4000"), c.sayi("t4000to8000"), c.sayi("t8000to12000"),
                c.sayi("t12000to16000"), c.sayi("t16000to20000"), c.sayi("t20000toover")
            )
        }
}
