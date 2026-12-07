package com.adnanturkyilmaz.myapplication.FotografCek

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import com.adnanturkyilmaz.myapplication.databinding.ActivityKameraVideoBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class KameraVideo : AppCompatActivity() {

    private lateinit var _binding: ActivityKameraVideoBinding
    //private lateinit var sharedViewModel: SharedViewModel///------------------------------------------------------------

    private var videoCapture: VideoCapture<Recorder>? = null
    private var recording: Recording? = null

    private lateinit var cameraExecutor: ExecutorService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding= ActivityKameraVideoBinding.inflate(layoutInflater)
        setContentView(_binding.root)

        if (!Kamera.hasPermissions(baseContext)){
            // Request camera-related permissions
            activityResultLauncher.launch(REQUIRED_PERMISSIONS)
        }else {
            startCamera()
        }

        _binding.videoCaptureButton.setOnClickListener { captureVideo() }

        cameraExecutor = Executors.newSingleThreadExecutor()

    }

    private fun createFolder():String {
        val calendar: Calendar = Calendar.getInstance()
        val simpleDateFormat = SimpleDateFormat("yyyy.MM.dd")
        var dateTime = simpleDateFormat.format(calendar.time)
        val gelenPath = intent.getStringExtra("Yol")
        Log.e("videoya gelen",gelenPath.toString())
        //val dehaTechCreateFolder =  File("${Environment.getExternalStorageDirectory()}/$dehaTechFolder")
        val calanderCreateFolder =
            File("$gelenPath/$dateTime")
        if (calanderCreateFolder.isDirectory) {
            //toast("Güne ait bir klasör var.")
        } else {
            //toast("Güne ait bir klasör yok.")
            calanderCreateFolder.mkdir()
        }
        val file= File("$gelenPath/$dateTime").path
        return file
    }
    /*override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVideoBinding.inflate(inflater, container, false)
        return _binding.root
    }*/

    private fun captureVideo() {

        val klsrisim = intent.getStringExtra("klsrisim")
        val calendar1: Calendar = Calendar.getInstance()
        val simpleDateFormat1 = SimpleDateFormat("yyyy.MM.dd")
        var dateTime1 = simpleDateFormat1.format(calendar1.time)

        // Check if the VideoCapture use case has been created: if not, do nothing.
        val videoCapture = this.videoCapture ?: return

        _binding.videoCaptureButton.isEnabled = false

        // If there is an active recording in progress, stop it and release the current recording.
        // We will be notified when the captured video file is ready to be used by our application.
        val curRecording = recording
        if (curRecording != null) {
            curRecording.stop()
            recording = null
            return
        }

        // To start recording, we create a new recording session.
        // First we create our intended MediaStore video content object,
        // with system timestamp as the display name(so we could capture multiple videos).
        val name = SimpleDateFormat(FILENAME_FORMAT, Locale.US)
            .format(System.currentTimeMillis())
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            //put(MediaStore.MediaColumns.RELATIVE_PATH,"Deha Tech")
            Log.e("Creeeeete",createFolder())
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "Deha Tech/$klsrisim/$dateTime1")
            }
        }

        val calendar: Calendar = Calendar.getInstance()
        val simpleDateFormat = SimpleDateFormat(FILENAME_FORMAT, Locale.US)
            .format(System.currentTimeMillis())
        var dateTime = simpleDateFormat.format(calendar.time)
        //val gelenPath = intent.getStringExtra("Yol")
        val gelenPath =  createFolder()
        var fileName = "$dateTime.mp4"
        var file = File(gelenPath, fileName)



        // Video önce proje klasörüne kaydedilir (uygulama içi galeride görünsün diye),
        // bitince Movies/Deha Tech/... altına galeri kopyası eklenir. Önceki MediaStore yolu
        // ("Deha Tech/...") Android'in izin verdiği ana klasörlerden biri olmadığı için hata veriyordu.
        val fileOutputOptions = FileOutputOptions.Builder(file).build()

       /* val mediaStoreOutputOptions = MediaStoreOutputOptions
            .Builder(KameraVideo().contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
            .setContentValues(contentValues)
            .build()*/

        recording = videoCapture.output
            .prepareRecording(this, fileOutputOptions)
            .apply {
                // Enable Audio for recording
                if (
                    PermissionChecker.checkSelfPermission(this@KameraVideo, Manifest.permission.RECORD_AUDIO) ==
                    PermissionChecker.PERMISSION_GRANTED
                ) {
                    withAudioEnabled()
                }
            }
            .start(ContextCompat.getMainExecutor(this)) { recordEvent ->
                when(recordEvent) {
                    is VideoRecordEvent.Start -> {
                        _binding.videoCaptureButton.apply {
                            text = "Bitir"
                            isEnabled = true
                        }
                    }
                    is VideoRecordEvent.Finalize -> {
                        if (!recordEvent.hasError()) {
                            Depolama.galeriyeKopyala(this@KameraVideo, file, video = true)
                            Toast.makeText(this@KameraVideo, "Video kaydedildi.", Toast.LENGTH_SHORT).show()
                            /*parentFragmentManager.beginTransaction()
                                .replace(androidx.camera.video.R.id.container, VideoViewFragment.newInstance(recordEvent.outputResults.outputUri))
                                .addToBackStack(null)
                                .commit()
                            Log.d(TAG, msg)*/
                        } else {
                            recording?.close()
                            recording = null
                            Log.e(TAG, "Video capture ends with error: ${recordEvent.error}")
                        }
                        _binding.videoCaptureButton.apply {
                            text = "Başla"
                            isEnabled = true
                        }
                    }
                }
            }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            // Used to bind the lifecycle of cameras to the lifecycle owner
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            // Preview
            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(_binding.videoPreviewView.surfaceProvider)
                }

            // Video
            val recorder = Recorder.Builder()
                .setQualitySelector(
                    QualitySelector.from(
                        Quality.HIGHEST,
                        FallbackStrategy.higherQualityOrLowerThan(Quality.SD)
                    )
                )
                .build()


            videoCapture = VideoCapture.withOutput(recorder)

            // Select back camera as a default
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                // Unbind use cases before rebinding
                cameraProvider.unbindAll()

                // Bind use cases to camera
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, videoCapture)
            } catch(exc: Exception) {
                Log.e(TAG, "Use case binding failed", exc)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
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
                Toast.makeText(this,"Permission request denied", Toast.LENGTH_LONG).show()
            }else{
                startCamera()
            }
        }
    companion object{
        private const val TAG = "CameraXApp"
        const val FILENAME_FORMAT= "yyyy-MM-dd-HH-mm-ss-SSS"
        private val REQUIRED_PERMISSIONS =
            mutableListOf(
                android.Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
            ).apply {
                if (Build.VERSION.SDK_INT<= Build.VERSION_CODES.P){
                    add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }.toTypedArray()
        fun hasPermissions(context: Context)= REQUIRED_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(context,it)== PackageManager.PERMISSION_GRANTED
        }
    }

    // Önceki onBackPressed, Kamera'yı klasör yolu ("Yol") olmadan yeniden açıyordu;
    // sonraki fotoğraflar "null/tarih" klasörüne kaydediliyordu. Kamera artık arka planda açık
    // kaldığı için varsayılan geri davranışı doğrudan o ekrana döner.
}