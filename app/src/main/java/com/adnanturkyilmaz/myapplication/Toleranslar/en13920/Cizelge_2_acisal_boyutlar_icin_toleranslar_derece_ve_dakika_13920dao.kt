package com.adnanturkyilmaz.myapplication.Toleranslar.en13920

import com.adnanturkyilmaz.myapplication.Toleranslar.VeriTabaniYardimcisi
import com.adnanturkyilmaz.myapplication.Toleranslar.metin

class cizelge_2_acisal_boyutlar_icin_toleranslar_derece_ve_dakika_13920dao {

    private val tablo = "cizelge_2_acisal_boyutlar_icin_toleranslar_derece_ve_dakika"

    fun getir(vt: VeriTabaniYardimcisi, sinif: String): cizelge_2_acisal_boyutlar_icin_toleranslar_derece_ve_dakika_13920? =
        vt.db.rawQuery("SELECT * FROM $tablo WHERE tolerans_sinifi = ?", arrayOf(sinif)).use { c ->
            if (!c.moveToFirst()) return@use null
            cizelge_2_acisal_boyutlar_icin_toleranslar_derece_ve_dakika_13920(
                sinif, c.metin("tupto400"), c.metin("t400to1000"), c.metin("t1000toover")
            )
        }
}
