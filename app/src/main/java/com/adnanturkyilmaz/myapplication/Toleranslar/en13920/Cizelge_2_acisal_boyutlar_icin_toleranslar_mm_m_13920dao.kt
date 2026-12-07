package com.adnanturkyilmaz.myapplication.Toleranslar.en13920

import com.adnanturkyilmaz.myapplication.Toleranslar.VeriTabaniYardimcisi
import com.adnanturkyilmaz.myapplication.Toleranslar.sayi

class cizelge_2_acisal_boyutlar_icin_toleranslar_mm_m_13920dao {

    private val tablo = "cizelge_2_acisal_boyutlar_icin_toleranslar_mm_m"

    fun getir(vt: VeriTabaniYardimcisi, sinif: String): cizelge_2_acisal_boyutlar_icin_toleranslar_mm_m_13920? =
        vt.db.rawQuery("SELECT * FROM $tablo WHERE tolerans_sinifi = ?", arrayOf(sinif)).use { c ->
            if (!c.moveToFirst()) return@use null
            cizelge_2_acisal_boyutlar_icin_toleranslar_mm_m_13920(
                sinif, c.sayi("tupto400"), c.sayi("t400to1000"), c.sayi("t1000toover")
            )
        }
}
