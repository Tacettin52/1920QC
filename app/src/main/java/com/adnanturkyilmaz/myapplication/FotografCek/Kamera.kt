package com.adnanturkyilmaz.myapplication.FotografCek

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.adnanturkyilmaz.myapplication.R
import com.adnanturkyilmaz.myapplication.databinding.ActivityKameraBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class Kamera : AppCompatActivity() {
    private lateinit var viewBinding : ActivityKameraBinding
    var flashAyse:Int = 0
    private var imageCapture: ImageCapture? = null
    //If using CameraController
    private lateinit var cameraController: LifecycleCameraController
    lateinit var fileName:String
    lateinit var photoNick:String
    //If using CameraProvider

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewBinding = ActivityKameraBinding.inflate(layoutInflater)
        setContentView(viewBinding.root)

        val sp =this.getSharedPreferences("Usersinformation",Context.MODE_PRIVATE)
        // Önceden burada yerel bir değişken tanımlanıyordu; sınıftaki photoNick hiç atanmadığı için
        // ses tuşuyla fotoğraf çekilince uygulama çöküyordu.
        photoNick = sp.getString("UserPhotoNick", null) ?: "Nick yok"

        val glrGelenPath = intent.getStringExtra("Yol")
        if (!hasPermissions(baseContext)){
            // Request camera-related permissions
            activityResultLauncher.launch(REQUIRED_PERMISSIONS)
        }else {
            startCamera()
        }



        // Fotoğraf çekmek için basılması gereken buton
        viewBinding.imgCaptureBtnn.setOnClickListener(){
            takePhoto(photoNick)
            animateFlash()
        }
        // Video çekmek için basılması gereken buton
        viewBinding.videoCaptureBtnn.setOnClickListener(){
            val gelenPath = intent.getStringExtra("Yol")
            val gelenklasrisim = intent.getStringExtra("klasorisim")

            val yeniIntent = Intent(this@Kamera, KameraVideo::class.java)
            yeniIntent.putExtra("Yol", gelenPath.toString())
            yeniIntent.putExtra("klsrisim", gelenklasrisim.toString())
            startActivity(yeniIntent)
        }
        viewBinding.galleryBtnn.setOnClickListener(){
            val intent = Intent(this, Galeri::class.java)
            intent.putExtra("Yol",glrGelenPath.toString())
            startActivity(intent)
        }
        viewBinding.switchBtnn.setOnClickListener {
            if (!::cameraController.isInitialized) return@setOnClickListener
             if (cameraController.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                 cameraController.cameraSelector =CameraSelector.DEFAULT_FRONT_CAMERA

            } else {
                 cameraController.cameraSelector =CameraSelector.DEFAULT_BACK_CAMERA
            }
            if (cameraController.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                viewBinding.btnFlashh.visibility = View.VISIBLE
            } else {
                viewBinding.btnFlashh.visibility = View.GONE
            }
            //startCamera()
        }
        viewBinding.btnFlashh.setOnClickListener {
            // 0: kapalı, 1: açık, 2: otomatik. Kamerayı yeniden başlatmadan sadece flaş modu değişir
            // (önceden kamera baştan kuruluyor ve ön kameradaysanız arka kameraya dönüyordu).
            flashAyse = (flashAyse + 1) % 3
            flasiUygula()
        }
    }

    private fun createFolder():String {

        val calendar: Calendar = Calendar.getInstance()
        val simpleDateFormat = SimpleDateFormat("yyyy.MM.dd")
        var dateTime = simpleDateFormat.format(calendar.time)
        val gelenPath = intent.getStringExtra("Yol")



        //val dehaTechCreateFolder =  File("${Environment.getExternalStorageDirectory()}/$dehaTechFolder")
        val calanderCreateFolder =
            File("$gelenPath/$dateTime")
        if (calanderCreateFolder.isDirectory) {
            //toast("Güne ait bir klasör var.")
        } else {
            //toast("Güne ait bir klasör yok.")
            calanderCreateFolder.mkdir()
        }
        val file=File("$gelenPath/$dateTime").path
        return file
    }


    //Fotoğraf çeken kodlar
    private fun takePhoto(photonickk:String){
        // Kamera izni verilmeden önce butona basılırsa çökmesin.
        if (!::cameraController.isInitialized) return


            // Create time stamped name and MediaStore entry.
            val calendar: Calendar = Calendar.getInstance()
            val simpleDateFormat = SimpleDateFormat(FILENAME_FORMAT, Locale.US)
                .format(System.currentTimeMillis())
            var dateTime = simpleDateFormat.format(calendar.time)
            //val gelenPath = intent.getStringExtra("Yol")
            val gelenPath =  createFolder()


            if (photonickk=="Nick yok"){
                var fileName = "$dateTime.jpg"
                //Log.e( "zaman",gelenPath+fileName)
                var file = File(gelenPath, fileName) //Cekilen fotorafın yolu burada belirlenmeli

                //Create output options object which contains file + metadata
                val outputOptions = ImageCapture.OutputFileOptions
                    .Builder(file)
                    .build()
                // Set up image capture listener, which is triggered after photo has been taken

                cameraController.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(this),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onError (exc: ImageCaptureException) {
                            Log.e(TAG,"Fotoğraf Çekimi Hatalı: ${exc.message}",exc)
                            Toast.makeText(this@Kamera, "Fotoğraf kaydedilemedi.", Toast.LENGTH_SHORT).show()
                        }
                        override fun onImageSaved (output: ImageCapture.OutputFileResults){
                            // Telefon galerisine (Pictures/Deha Tech/...) de bir kopya ekle.
                            Depolama.galeriyeKopyala(this@Kamera, file, video = false)
                        }
                    }
                )
            }else{
                var fileName = "$dateTime"+"_"+"$photonickk.jpg"
                //Log.e( "zaman",gelenPath+fileName)
                var file = File(gelenPath, fileName) //Cekilen fotorafın yolu burada belirlenmeli

                //Create output options object which contains file + metadata
                val outputOptions = ImageCapture.OutputFileOptions
                    .Builder(file)
                    .build()
                // Set up image capture listener, which is triggered after photo has been taken

                cameraController.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(this),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onError (exc: ImageCaptureException) {
                            Log.e(TAG,"Fotoğraf Çekimi Hatalı: ${exc.message}",exc)
                            Toast.makeText(this@Kamera, "Fotoğraf kaydedilemedi.", Toast.LENGTH_SHORT).show()
                        }
                        override fun onImageSaved (output: ImageCapture.OutputFileResults){
                            // Telefon galerisine (Pictures/Deha Tech/...) de bir kopya ekle.
                            Depolama.galeriyeKopyala(this@Kamera, file, video = false)
                        }
                    }
                )
            }

    }
    //Kamera'yı başlatan kodlar
    private fun  startCamera(){
        val previewView: PreviewView = viewBinding.previewView
        cameraController = LifecycleCameraController(baseContext)
        cameraController.bindToLifecycle(this)
        //cameraController.cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        previewView.controller = cameraController

        flasiUygula()
    }

    private fun flasiUygula() {
        if (!::cameraController.isInitialized) return
        // Önceden "kapalı" için camera2'nin FLASH_MODE_OFF (=0) sabiti kullanılıyordu;
        // CameraX'te 0 "otomatik" demek. Doğru sabitler ImageCapture içindekiler.
        val (mod, ikon) = when (flashAyse) {
            1 -> ImageCapture.FLASH_MODE_ON to R.drawable.flash_on
            2 -> ImageCapture.FLASH_MODE_AUTO to R.drawable.flash_auto
            else -> ImageCapture.FLASH_MODE_OFF to R.drawable.flash_off
        }
        cameraController.imageCaptureFlashMode = mod
        viewBinding.btnFlashh.background = ContextCompat.getDrawable(this, ikon)
    }

    private val activityResultLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions())
        {permissions ->
            // Handle Permission granted/rejected
            var permissionGranted = true
            permissions.entries.forEach{
                if (it.key in REQUIRED_PERMISSIONS && it.value == false)
                    permissionGranted = false
            }
            if (!permissionGranted){
                Toast.makeText(this,"Permission request denied",Toast.LENGTH_LONG).show()
            }else{
                startCamera()
            }
        }
    companion object{
        private const val TAG = "CameraXApp"
        private const val FILENAME_FORMAT= "yyyyMMdd_HHmmss_SSS"
        private val REQUIRED_PERMISSIONS =
            mutableListOf(
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.RECORD_AUDIO
            ).apply {
                if (Build.VERSION.SDK_INT<= Build.VERSION_CODES.P){
                    add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }.toTypedArray()
        fun hasPermissions(context: Context)= REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context,it)==PackageManager.PERMISSION_GRANTED
        }
    }
    //Fotoğraf çekerken pırpır yaptıran kod
    private fun animateFlash() {
        viewBinding.root.postDelayed({
            viewBinding.root.foreground = ColorDrawable(Color.WHITE)
            viewBinding.root.postDelayed({
                viewBinding.root.foreground = null
            }, 50)
        }, 100)
    }
    //Full ekran görünmesi için eklenen kodlar
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus){
            this.window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    //or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    //or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        }
    }
    //Ses tuşuna basınca fotoğraf çekme kodları
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val keyCode = event.keyCode
        val action = event.action
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            // Sadece tuşa ilk basışta çek. Önceden hem basınca hem bırakınca çekildiği için
            // her basışta 2 fotoğraf oluşuyordu; basılı tutunca da seri çekim yapıyordu.
            if (action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                takePhoto(photoNick)
                animateFlash()
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }



}