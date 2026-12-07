package com.adnanturkyilmaz.myapplication.FotografCek

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.adnanturkyilmaz.myapplication.R
import com.adnanturkyilmaz.myapplication.databinding.ActivityMainCameraBinding
import com.google.android.material.snackbar.Snackbar
import com.google.common.util.concurrent.ListenableFuture
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors


@Suppress("DEPRECATION")
class MainCamera : AppCompatActivity() {

    var flashAyse:Int = 0
    private lateinit var binding: ActivityMainCameraBinding
    private lateinit var cameraProviderFuture: ListenableFuture<ProcessCameraProvider>
    private lateinit var cameraSelector: CameraSelector
    private var imageCapture: ImageCapture? = null
    private var cameraInfo:CameraInfo?=null
    private var cameraControl:CameraControl?=null
    private lateinit var imgCaptureExecutor: ExecutorService
    private val cameraPermissionResult =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { permissionGranted ->
            if (permissionGranted) {
                startCamera()
            } else {
                Snackbar.make(
                    binding.root,
                    "The camera permission is necessary",
                    Snackbar.LENGTH_INDEFINITE
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainCameraBinding.inflate(layoutInflater)
        setContentView(binding.root)
        cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        imgCaptureExecutor = Executors.newSingleThreadExecutor()
        val glrGelenPath = intent.getStringExtra("Yol")
        cameraPermissionResult.launch(Manifest.permission.CAMERA)

        binding.btnFlash.background = ContextCompat.getDrawable(this@MainCamera,
            R.drawable.flash_off
        )

        binding.imgCaptureBtn.setOnClickListener {
            takePhoto()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                animateFlash()
            }
        }
        binding.switchBtn.setOnClickListener {
            cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                binding.btnFlash.visibility = View.VISIBLE
            } else {
                binding.btnFlash.visibility = View.GONE
            }
            startCamera()
        }
        binding.galleryBtn.setOnClickListener {
            val intent = Intent(this, GalleryActivity::class.java)
            intent.putExtra("Yol2",glrGelenPath.toString())
            startActivity(intent)
            finish()
        }
        binding.btnFlash.setOnClickListener {
            if (flashAyse==2){
                flashAyse = 0
            }else{
                flashAyse ++
            }
            if (flashAyse == 0){
                binding.btnFlash.background = ContextCompat.getDrawable(this@MainCamera,
                    R.drawable.flash_off
                )
                startCamera()
            }else if (flashAyse == 1){
                binding.btnFlash.background = ContextCompat.getDrawable(this@MainCamera,
                    R.drawable.flash_on
                )
                startCamera()
            }else if (flashAyse == 2){
                binding.btnFlash.background = ContextCompat.getDrawable(this@MainCamera,
                    R.drawable.flash_auto
                )
                startCamera()
            }
        }
    }

    @SuppressLint("SuspiciousIndentation")
    private fun startCamera() {

        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(binding.preview.surfaceProvider)
        }

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

                    if (flashAyse==0){
                        imageCapture = ImageCapture.Builder()
                            .setFlashMode(ImageCapture.FLASH_MODE_OFF)
                            .build()
                    }else if(flashAyse==1){
                        imageCapture = ImageCapture.Builder()
                            .setFlashMode(ImageCapture.FLASH_MODE_ON)
                            .build()
                    }else if (flashAyse==2){
                        imageCapture = ImageCapture.Builder()
                            .setFlashMode(ImageCapture.FLASH_MODE_AUTO)
                            .build()
                    }
            updateCameraUi()
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
            } catch (e: Exception) {
                //Log.d(TAG, "Use case binding failed")
            }
        }, ContextCompat.getMainExecutor(this))
    }
    //Zoom özelliği için gerekli fonksiyondur.
    private fun updateCameraUi(){
        val cameraSelector = cameraSelector
        val preview = Preview.Builder().build().also{
            it.setSurfaceProvider(binding.preview.surfaceProvider)
        }
        val cameraProvider = cameraProviderFuture.get()
        val camera = cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
        val cameraControl = camera.cameraControl
        val cameraInfo = camera.cameraInfo
        val currentZoomRatio = cameraInfo.zoomState.value?.zoomRatio

        binding.zoomSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                cameraControl.setLinearZoom(progress / 100.toFloat())
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    var ayse = 1
    @SuppressLint("SimpleDateFormat")
    private fun takePhoto() {

        cameraInfo?.hasFlashUnit()==true
        ImageCapture.Builder().setFlashMode(ImageCapture.FLASH_MODE_ON)

        imageCapture?.let {
            val calendar: Calendar = Calendar.getInstance()
            val simpleDateFormat = SimpleDateFormat("yyyyMMdd_HHmmss")
            val dateTime = simpleDateFormat.format(calendar.time)
            val gelenPath = intent.getStringExtra("Yol")
            var fileName = "$dateTime.jpg"
            //Log.e( "zaman",gelenPath+fileName)
            var file = File(gelenPath, fileName) //Cekilen fotorafın yolu burada belirlenmeli
/*
            //Saniyede birden fazla fotoğraf çekilecekse, fotoğrafın ismini değiştirmek için aşağıdaki kodlar kullanılacak.
            Log.e("hataaaa1",file.toString())

            var path = Paths.get(file.toString())
            val isDir = Files.isDirectory(path)
            if (isDir) {
                Log.e("hataaaa4",file.toString())
            } else {
                println("Directory doesn't exist!!")
            }

            if(file.isDirectory){

            }else{
                var fileNameYeni="$dateTime (0$ayse).jpg"
                ayse++
                file = File(gelenPath, fileNameYeni)
                Log.e("hataaaa2",ayse.toString())
                Log.e("hataaaa3",fileNameYeni.toString())
            }*/

            val outputFileOptions = ImageCapture.OutputFileOptions.Builder(file).build()
            it.takePicture(
                outputFileOptions,
                imgCaptureExecutor,
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        //Log.i(Tag, "The image has been saved in ${file.toUri()}")
                    }
                    override fun onError(exception: ImageCaptureException) {
                        Toast.makeText(binding.root.context,"Error taking photo, Fotoğraf çekiminde hata var.",Toast.LENGTH_LONG).show()
                        //Log.d(TAG, "Error taking photo:$exception")
                    }
                })
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun animateFlash() {
        binding.root.postDelayed({
            binding.root.foreground = ColorDrawable(Color.WHITE)
            binding.root.postDelayed({
                binding.root.foreground = null
            }, 50)
        }, 100)
    }



    companion object {
        val TAG = "MainActivity"
        private const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS =
            mutableListOf (
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
            ).apply {
                if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                    add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }.toTypedArray()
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
   /* private fun cameraTouchControls(cameraControl: CameraControl, cameraInfo: CameraInfo) {
        val listener = object : ScaleGestureDetector.SimpleOnScaleGestureListener() {

            override fun onScale(detector: ScaleGestureDetector): Boolean {

                val currentZoomRatio = cameraInfo.zoomState.value?.zoomRatio ?: 0F

                binding.zoomSeekBar.progress = currentZoomRatio.toInt()

                val delta = detector.scaleFactor

                cameraControl.setZoomRatio(currentZoomRatio * delta)

                return true
            }
        }

        val scaleGestureDetector = ScaleGestureDetector(baseContext, listener)

        binding.preview.setOnTouchListener { _, event ->
            scaleGestureDetector.onTouchEvent(event)
            if (event.action == MotionEvent.ACTION_DOWN) {
                val factory = binding.preview.meteringPointFactory
                val point = factory.createPoint(event.x, event.y)
                val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF)
                    .setAutoCancelDuration(5, TimeUnit.SECONDS)
                    .build()
                cameraControl.startFocusAndMetering(action)
            }
            true
        }
    }*/




}
