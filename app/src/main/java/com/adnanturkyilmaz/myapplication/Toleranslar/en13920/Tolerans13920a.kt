package com.adnanturkyilmaz.myapplication.Toleranslar.en13920

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.R
import com.adnanturkyilmaz.myapplication.Toleranslar.VeriTabaniYardimcisi
import java.text.DecimalFormat

/**
 * EN ISO 13920 tolerans hesabı.
 * Önceden: yanlış tablo adı yüzünden ekran açılırken çöküyordu ve sonuçlar ekrana değil
 * sadece Log'a yazılıyordu. Artık ölçü girildikçe/sınıf seçildikçe tablo dolduruluyor.
 */
class Tolerans13920a : AppCompatActivity() {

    private val siniflar12 = listOf("A", "B", "C", "D")
    private val siniflar3 = listOf("E", "F", "G", "H")

    private lateinit var vt: VeriTabaniYardimcisi
    private lateinit var etBoyut: EditText
    private lateinit var spinner12: Spinner
    private lateinit var spinner3: Spinner

    // Satır 1: Çizelge 1 (min / max), Satır 2: Çizelge 2 derece, Satır 3: Çizelge 2 mm/m, Satır 4: Çizelge 3
    private lateinit var r1min: TextView
    private lateinit var r1max: TextView
    private lateinit var r2a: TextView
    private lateinit var r2b: TextView
    private lateinit var r3a: TextView
    private lateinit var r3b: TextView
    private lateinit var r4a: TextView
    private lateinit var r4b: TextView

    private val df = DecimalFormat("#,##0.##")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tolerans13920)
        vt = VeriTabaniYardimcisi(this)

        etBoyut = findViewById(R.id.editTextText)
        spinner12 = findViewById(R.id.spinner2)
        spinner3 = findViewById(R.id.spinner3)
        r1min = findViewById(R.id.textView48); r1max = findViewById(R.id.textView49)
        r2a = findViewById(R.id.textView50); r2b = findViewById(R.id.textView53)
        r3a = findViewById(R.id.textView51); r3b = findViewById(R.id.textView54)
        r4a = findViewById(R.id.textView52); r4b = findViewById(R.id.textView55)

        spinner12.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, android.R.id.text1, siniflar12)
        spinner3.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, android.R.id.text1, siniflar3)

        // Önceden onNothingSelected içinde TODO() vardı; tetiklenirse uygulama çökerdi.
        val secimDinleyici = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, index: Int, p3: Long) = hesapla()
            override fun onNothingSelected(p0: AdapterView<*>?) = Unit
        }
        spinner12.onItemSelectedListener = secimDinleyici
        spinner3.onItemSelectedListener = secimDinleyici

        etBoyut.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = hesapla()
        })

        hesapla()
    }

    private fun hesapla() {
        val boyut = etBoyut.text.toString().replace(',', '.').trim().toDoubleOrNull()
        if (boyut == null || boyut <= 0.0) {
            listOf(r1min, r1max, r2a, r2b, r3a, r3b, r4a, r4b).forEach { it.text = "-" }
            return
        }
        val sinif12 = siniflar12[spinner12.selectedItemPosition.coerceAtLeast(0)]
        val sinif3 = siniflar3[spinner3.selectedItemPosition.coerceAtLeast(0)]

        try {
            // Çizelge 1 – doğrusal boyut: nominal ± tolerans
            val t1 = cizelge_1_dogrusal_boyutlar_icin_toleranslar_13921dao().getir(vt, sinif12)?.tolerans(boyut)
            if (t1 == null) {
                r1min.text = "< 2 mm"; r1max.text = "kapsam dışı"
            } else {
                r1min.text = df.format(boyut - t1)
                r1max.text = df.format(boyut + t1)
            }

            // Çizelge 2 – açısal (derece/dakika)
            r2a.text = cizelge_2_acisal_boyutlar_icin_toleranslar_derece_ve_dakika_13920dao()
                .getir(vt, sinif12)?.tolerans(boyut) ?: "-"
            r2b.text = ""

            // Çizelge 2 – açısal (mm/m) ve bu uzunluktaki karşılığı (mm)
            val t2 = cizelge_2_acisal_boyutlar_icin_toleranslar_mm_m_13920dao().getir(vt, sinif12)?.tolerans(boyut)
            if (t2 == null) {
                r3a.text = "-"; r3b.text = ""
            } else {
                r3a.text = "±${df.format(t2)} mm/m"
                r3b.text = "±${df.format(t2 * boyut / 1000.0)} mm"
            }

            // Çizelge 3 – doğrusallık / düzlemsellik / paralellik
            val t3 = cizelge_3_dogrusallik_duzlemsellik_ve_paralellik_toleranslari_13920dao().getir(vt, sinif3)?.tolerans(boyut)
            r4a.text = if (t3 == null) "≤ 30 mm" else "${df.format(t3)} mm"
            r4b.text = if (t3 == null) "kapsam dışı" else ""
        } catch (e: Exception) {
            Log.e("Tolerans13920", "Veritabanı okunamadı", e)
            Toast.makeText(this, "Tolerans tablosu okunamadı.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        vt.close()
        super.onDestroy()
    }
}
