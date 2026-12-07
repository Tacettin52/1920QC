package com.adnanturkyilmaz.myapplication.Toleranslar.en13920

/** EN ISO 13920 Çizelge 2 – Açısal boyutlar için toleranslar (± mm/m). */
data class cizelge_2_acisal_boyutlar_icin_toleranslar_mm_m_13920(var tolerans_sinifi:String,
                                                                 var tupto400 :Double,
                                                                 var t400to1000 :Double,
                                                                 var t1000toover :Double) {
    /** boyut: açının kısa kenarının uzunluğu (mm). Dönen değer ± mm/m. */
    fun tolerans(boyut: Double): Double =
        listOf(tupto400, t400to1000, t1000toover)[aralik(boyut, SINIRLAR_CIZELGE_2)]
}
