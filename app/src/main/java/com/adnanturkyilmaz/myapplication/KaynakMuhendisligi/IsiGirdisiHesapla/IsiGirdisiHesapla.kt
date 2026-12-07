package com.adnanturkyilmaz.myapplication.KaynakMuhendisligi.IsiGirdisiHesapla

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.R
import java.text.DecimalFormat

class isiGirdisiHesapla : AppCompatActivity() {

    private val termalEff = listOf("1", "0.8", "0.6")

    private lateinit var etAkim: EditText
    private lateinit var etVoltaj: EditText
    private lateinit var etHiz: EditText
    private lateinit var spinner: Spinner
    private lateinit var tvSonuc: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_isi_girdisi_hesapla)

        etAkim = findViewById(R.id.editTextCurrent)
        etVoltaj = findViewById(R.id.editTextVoltage)
        etHiz = findViewById(R.id.editTextTravelSpeed)
        spinner = findViewById(R.id.spinner)
        tvSonuc = findViewById(R.id.textView13)

        // Önceki sürümde onNothingSelected içinde TODO() vardı (tetiklenirse çökerdi);
        // değer zaten hesaplama anında selectedItemPosition'dan okunduğu için dinleyiciye gerek yok.
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, android.R.id.text1, termalEff)

        findViewById<Button>(R.id.button2).setOnClickListener { isiGirdisiHesapla() }
        findViewById<Button>(R.id.button).setOnClickListener { hizHesaplaDialog() }
    }

    private fun isiGirdisiHesapla() {
        closeKeyboard(tvSonuc)
        val amper = etAkim.sayi()
        val voltaj = etVoltaj.sayi()
        val hiz = etHiz.sayi()
        when {
            amper == null || voltaj == null || hiz == null -> toast("Lütfen gerekli bilgileri giriniz.")
            amper <= 0 || voltaj <= 0 -> toast("Akım ve voltaj sıfırdan büyük olmalıdır.")
            hiz <= 0 -> toast("Kaynak hızı sıfırdan büyük olmalıdır.")
            else -> {
                val k = termalEff[spinner.selectedItemPosition.coerceAtLeast(0)].toDouble()
                // Q = k · U · I · 60 / (v · 1000)   [kJ/mm, v: mm/dak]
                val sonuc = (amper * voltaj * k * 60) / (hiz * 1000)
                tvSonuc.text = DecimalFormat("#.###").format(sonuc)
            }
        }
    }

    private fun hizHesaplaDialog() {
        val tasarim = layoutInflater.inflate(R.layout.alert_tasarim_travel_speed, null)
        val etUzunluk = tasarim.findViewById<EditText>(R.id.editTextWeldLengthtext)
        val etSure = tasarim.findViewById<EditText>(R.id.editTextWeldTimeText)

        AlertDialog.Builder(this)
            .setTitle("Travel Speed Calculation")
            .setMessage("Travel Speed'i hesaplamak için 'Kaynak Uzunluğunu' ve 'Kaynak Süresini' giriniz.")
            .setView(tasarim)
            .setPositiveButton("Hesapla") { _, _ ->
                val uzunluk = etUzunluk.sayi()
                val sure = etSure.sayi()
                when {
                    uzunluk == null || sure == null -> toast("Lütfen gerekli bilgileri giriniz")
                    sure <= 0 -> toast("Kaynak süresi sıfırdan büyük olmalıdır.")
                    else -> etHiz.setText(DecimalFormat("#.##").format(uzunluk / sure * 60).replace(',', '.'))
                }
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    /** "1,5" ve "1.5" ikisini de kabul eder; geçersizse null (önceden NumberFormatException ile çöküyordu). */
    private fun EditText.sayi(): Double? = text.toString().trim().replace(',', '.').toDoubleOrNull()

    //Klavyenin kapatılması için kullanılan fonksiyondur.
    private fun closeKeyboard(view: View) {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
