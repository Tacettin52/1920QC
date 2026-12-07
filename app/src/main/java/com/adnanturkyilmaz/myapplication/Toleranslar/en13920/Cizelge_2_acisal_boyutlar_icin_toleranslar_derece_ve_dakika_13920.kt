package com.adnanturkyilmaz.myapplication.Toleranslar.en13920

/** EN ISO 13920 Çizelge 2 – Açısal boyutlar için toleranslar (derece ve dakika, örn. "±20'"). */
data class cizelge_2_acisal_boyutlar_icin_toleranslar_derece_ve_dakika_13920(var tolerans_sinifi:String,
                                                                             var tupto400 :String,
                                                                             var t400to1000 :String,
                                                                             var t1000toover :String) {
    /** boyut: açının kısa kenarının uzunluğu (mm). */
    fun tolerans(boyut: Double): String =
        listOf(tupto400, t400to1000, t1000toover)[aralik(boyut, SINIRLAR_CIZELGE_2)]
}

internal val SINIRLAR_CIZELGE_2 = doubleArrayOf(400.0, 1000.0)
