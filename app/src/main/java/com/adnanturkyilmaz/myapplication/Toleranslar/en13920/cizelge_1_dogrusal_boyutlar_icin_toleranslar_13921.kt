package com.adnanturkyilmaz.myapplication.Toleranslar.en13920

/** EN ISO 13920 Çizelge 1 – Doğrusal boyutlar için toleranslar (± mm). */
class cizelge_1_dogrusal_boyutlar_icin_toleranslar_13921(var tolerans_sinifi:String,
                                                         var t2to30 :Int,
                                                         var t30to120 :Int,
                                                         var t120to400 :Int,
                                                         var t400to1000 :Int,
                                                         var t1000to2000 :Int,
                                                         var t2000to4000 :Int,
                                                         var t4000to8000 :Int,
                                                         var t8000to12000 :Int,
                                                         var t12000to16000 :Int,
                                                         var t16000to20000 :Int,
                                                         var t20000toover :Int) {

    /** Girilen nominal boyuta (mm) karşılık gelen ± tolerans. Standart 2 mm altını kapsamaz → null. */
    fun tolerans(boyut: Double): Int? {
        if (boyut < 2.0) return null
        val degerler = listOf(t2to30, t30to120, t120to400, t400to1000, t1000to2000, t2000to4000,
            t4000to8000, t8000to12000, t12000to16000, t16000to20000, t20000toover)
        return degerler[aralik(boyut, SINIRLAR)]
    }

    companion object {
        val SINIRLAR = doubleArrayOf(30.0, 120.0, 400.0, 1000.0, 2000.0, 4000.0, 8000.0, 12000.0, 16000.0, 20000.0)
    }
}

/** Boyutun hangi sütuna düştüğünü bulur: "üst sınır dahil" (örn. 30 → ilk sütun, 30,1 → ikinci). */
internal fun aralik(boyut: Double, sinirlar: DoubleArray): Int {
    for (i in sinirlar.indices) if (boyut <= sinirlar[i]) return i
    return sinirlar.size
}
