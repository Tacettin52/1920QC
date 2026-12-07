package com.adnanturkyilmaz.myapplication.FotografCek

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.adnanturkyilmaz.myapplication.R
import java.io.File

class Galeri : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_galeri)

        val gelenPath = intent.getStringExtra("Yol")
        val imageRecycler = findViewById<RecyclerView>(R.id.imageRecycler)
        val progressBar = findViewById<ProgressBar>(R.id.recycler_progress)

        imageRecycler.layoutManager = GridLayoutManager(this, 4)
        imageRecycler.setHasFixedSize(true)

        if (gelenPath.isNullOrEmpty()) {
            Toast.makeText(this, "Proje klasörü bulunamadı.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        progressBar.visibility = View.VISIBLE
        val dosyalar = dosyalariTopla(File(gelenPath))
        imageRecycler.adapter = ImageAdapter(this, dosyalar, gelenPath)
        progressBar.visibility = View.GONE
        if (dosyalar.isEmpty()) {
            Toast.makeText(this, "Bu projede henüz fotoğraf yok.", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        /**
         * Proje klasöründeki ve içindeki gün klasörlerindeki (yyyy.MM.dd) tüm dosyaları
         * en yeniden en eskiye sıralı döner. Galeri ızgarası ve tam ekran görünüm aynı listeyi
         * kullandığı için tıklanan fotoğrafın sırası iki ekranda da aynıdır.
         *
         * Önceden: klasörler "isim uzunluğu 10 mu" diye ayırt ediliyordu, liste sıralanmıyordu
         * ve klasör okunamazsa (null) uygulama çöküyordu.
         */
        fun dosyalariTopla(klasor: File): List<File> {
            val sonuc = ArrayList<File>()
            klasor.listFiles()?.forEach { f ->
                if (f.isDirectory) {
                    f.listFiles()?.filter { it.isFile }?.let { sonuc.addAll(it) }
                } else if (f.isFile) {
                    sonuc.add(f)
                }
            }
            return sonuc.sortedWith(compareByDescending<File> { it.lastModified() }.thenByDescending { it.name })
        }
    }
}
