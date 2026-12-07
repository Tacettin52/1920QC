package com.adnanturkyilmaz.myapplication.Toleranslar.en13920

/**
 * EN ISO 13920 Çizelge 3 – Doğrusallık, düzlemsellik ve paralellik toleransları (mm).
 * Değerler 0,5 / 1,5 gibi ondalıklı olduğu için Int yerine Double kullanılıyor
 * (Int'te 0,5 → 0 olarak okunuyordu).
 */
data class cizelge_3_dogrusallik_duzlemsellik_ve_paralellik_toleranslari_13920(var tolerans_sinifi:String,
                                                                               var t30to120 :Double,
                                                                               var t120to400 :Double,
                                                                               var t400to1000 :Double,
                                                                               var t1000to2000 :Double,
                                                                               var t2000to4000 :Double,
                                                                               var t4000to8000 :Double,
                                                                               var t8000to12000 :Double,
                                                                               var t12000to16000 :Double,
                                                                               var t16000to20000 :Double,
                                                                               var t20000toover :Double) {

    /** Standart 30 mm altını kapsamaz → null. */
    fun tolerans(boyut: Double): Double? {
        if (boyut <= 30.0) return null
        val degerler = listOf(t30to120, t120to400, t400to1000, t1000to2000, t2000to4000,
            t4000to8000, t8000to12000, t12000to16000, t16000to20000, t20000toover)
        return degerler[aralik(boyut, SINIRLAR)]
    }

    companion object {
        val SINIRLAR = doubleArrayOf(120.0, 400.0, 1000.0, 2000.0, 4000.0, 8000.0, 12000.0, 16000.0, 20000.0)
    }
}
