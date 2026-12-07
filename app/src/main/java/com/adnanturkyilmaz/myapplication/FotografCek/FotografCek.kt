package com.adnanturkyilmaz.myapplication.FotografCek

import android.content.Intent
import android.os.Bundle
import android.view.ContextMenu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView.AdapterContextMenuInfo
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.R
import java.io.File

/**
 * Proje klasörleri listesi.
 * Klasörler artık uygulamaya ait klasörde tutuluyor (bkz. [Depolama]); bu yüzden
 * "Tüm dosyalara erişim" izni istenmiyor.
 */
class FotografCek : AppCompatActivity() {

    private lateinit var folderNameEt: EditText
    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private val projeler = arrayListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fotograf_cek)

        folderNameEt = findViewById(R.id.folderNameEt)
        listView = findViewById(R.id.simple_listview)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, projeler)
        listView.adapter = adapter

        //Listview de bir projeye tıklandığında kamera açılır
        listView.setOnItemClickListener { _, _, position, _ ->
            val proje = projeler[position]
            val intent = Intent(this, Kamera::class.java)
            intent.putExtra("Yol", File(Depolama.kok(this), proje).path)
            intent.putExtra("klasorisim", proje)
            startActivity(intent)
        }
        // Uzun basınca Sil / İsim değiştir menüsü
        registerForContextMenu(listView)

        findViewById<Button>(R.id.createFolderBtn).setOnClickListener { createFolder() }
    }

    override fun onResume() {
        super.onResume()
        listeyiYenile()
    }

    private fun listeyiYenile() {
        projeler.clear()
        Depolama.kok(this).listFiles { f -> f.isDirectory }?.map { it.name }?.sorted()?.let { projeler.addAll(it) }
        adapter.notifyDataSetChanged()
    }

    private fun createFolder() {
        val folderName = Depolama.gecerliKlasorAdi(folderNameEt.text.toString())
        val file = File(Depolama.kok(this), folderName)
        when {
            folderName.isEmpty() -> toast("Klasör oluşturulamadı. Lütfen bir klasör adı giriniz.")
            file.isDirectory -> toast("$folderName adında bir klasör var.")
            file.mkdirs() -> {
                toast("$folderName klasörü oluşturuldu.")
                folderNameEt.setText("")
                listeyiYenile()
            }
            else -> toast("Klasör oluşturulamadı.")
        }
    }

    override fun onCreateContextMenu(menu: ContextMenu, v: View, menuInfo: ContextMenu.ContextMenuInfo?) {
        super.onCreateContextMenu(menu, v, menuInfo)
        if (v.id == R.id.simple_listview) menuInflater.inflate(R.menu.menu_liste, menu)
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val info = item.menuInfo as? AdapterContextMenuInfo ?: return super.onContextItemSelected(item)
        val proje = projeler.getOrNull(info.position) ?: return true
        return when (item.itemId) {
            R.id.sil -> { silmeSor(proje); true }
            R.id.isim_degistir -> { yeniIsimSor(proje); true }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun yeniIsimSor(proje: String) {
        val dialogLayout = layoutInflater.inflate(R.layout.edit_text_layout, null)
        val editText = dialogLayout.findViewById<EditText>(R.id.et_new_folder_name)
        editText.setText(proje)
        AlertDialog.Builder(this)
            .setTitle("Yeni klasör ismi giriniz.")
            .setView(dialogLayout)
            .setPositiveButton("OK") { _, _ ->
                val yeni = Depolama.gecerliKlasorAdi(editText.text.toString())
                when {
                    yeni.isEmpty() -> toast("Klasör ismi girmediniz.")
                    yeni == proje -> toast("Aynı klasör ismi girilemez.")
                    projeler.any { it.equals(yeni, ignoreCase = true) } ->
                        toast("Bu klasör ismi mevcut. Lütfen farklı bir klasör ismi giriniz.")
                    File(Depolama.kok(this), proje).renameTo(File(Depolama.kok(this), yeni)) -> {
                        toast("$proje isimli klasör $yeni olarak değiştirildi.")
                        listeyiYenile()
                    }
                    else -> toast("Klasör ismi değiştirilemedi.")
                }
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun silmeSor(proje: String) {
        AlertDialog.Builder(this)
            .setTitle("Klasör Sil")
            .setIcon(R.drawable.delete_folder_black)
            .setMessage("$proje isimli klasörü silmek istediğinize emin misiniz?\n\n" +
                    "Telefon galerisindeki (Pictures/Deha Tech) kopyalar silinmez.")
            .setPositiveButton("Sil") { _, _ ->
                if (File(Depolama.kok(this), proje).deleteRecursively()) {
                    toast("$proje isimli klasör silindi.")
                } else {
                    toast("Klasör silinemedi.")
                }
                listeyiYenile()
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
