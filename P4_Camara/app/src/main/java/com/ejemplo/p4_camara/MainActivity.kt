package com.ejemplo.p4_camara

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val TAG = "P4"

    private var grabadora: MediaRecorder? = null
    private var reproductor: MediaPlayer? = null
    private var archivoActual: File? = null
    private var ultimaNota: File? = null
    private var grabando = false
    private var inicio = 0L

    private lateinit var txtEstado: TextView
    private lateinit var txtCrono: TextView
    private lateinit var txtNota: TextView
    private lateinit var barraNivel: ProgressBar
    private lateinit var btnGrabar: Button
    private lateinit var btnEscuchar: Button

    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            if (grabando) {
                val seg = (SystemClock.elapsedRealtime() - inicio) / 1000
                txtCrono.text = "%02d:%02d".format(seg / 60, seg % 60)
                val amplitud = grabadora?.maxAmplitude ?: 0
                barraNivel.progress = amplitud * 100 / 32767
                handler.postDelayed(this, 100)
            }
        }
    }

    private val pedirPermiso = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        Log.d(TAG, "Permiso de micrófono concedido: $concedido")
        if (concedido) {
            iniciarGrabacion()
        } else {
            txtEstado.text = "Sin permiso del micrófono: no se puede grabar."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        txtEstado = findViewById(R.id.txtEstado)
        txtCrono = findViewById(R.id.txtCrono)
        txtNota = findViewById(R.id.txtNota)
        barraNivel = findViewById(R.id.barraNivel)
        btnGrabar = findViewById(R.id.btnGrabar)
        btnEscuchar = findViewById(R.id.btnEscuchar)

        btnEscuchar.isEnabled = false
        btnGrabar.setOnClickListener { alPulsarGrabar() }
        btnEscuchar.setOnClickListener { escuchar() }
    }

    private fun alPulsarGrabar() {
        if (grabando) {
            pararGrabacion()
            return
        }
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED -> iniciarGrabacion()

            shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO) ->
                AlertDialog.Builder(this)
                    .setTitle("Permiso del micrófono")
                    .setMessage("La grabadora necesita el micrófono para grabar tus notas de voz. Sin este permiso no puede funcionar.")
                    .setPositiveButton("Entendido") { _, _ ->
                        pedirPermiso.launch(Manifest.permission.RECORD_AUDIO)
                    }
                    .setNegativeButton("Ahora no", null)
                    .show()

            else -> pedirPermiso.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    @Suppress("DEPRECATION")
    private fun iniciarGrabacion() {
        detenerReproduccion()
        val carpeta = getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: filesDir
        val marca = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val archivo = File(carpeta, "nota_$marca.m4a")

        val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(this) else MediaRecorder()
        try {
            rec.setAudioSource(MediaRecorder.AudioSource.MIC)
            rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            rec.setOutputFile(archivo.absolutePath)
            rec.prepare()
            rec.start()
        } catch (e: Exception) {
            Log.e(TAG, "No se pudo iniciar la grabación", e)
            rec.release()
            txtEstado.text = "No se pudo iniciar la grabación"
            return
        }

        grabadora = rec
        archivoActual = archivo
        grabando = true
        inicio = SystemClock.elapsedRealtime()
        btnGrabar.text = "Parar"
        btnEscuchar.isEnabled = false
        txtEstado.text = "Grabando…"
        handler.post(ticker)
    }

    private fun pararGrabacion() {
        val rec = grabadora ?: return
        val duracion = SystemClock.elapsedRealtime() - inicio
        val archivo = archivoActual
        var correcto = true

        try {
            rec.stop()
        } catch (e: RuntimeException) {
            correcto = false
        }
        rec.release()
        grabadora = null
        grabando = false
        handler.removeCallbacks(ticker)
        barraNivel.progress = 0
        btnGrabar.text = "Grabar"

        if (archivo != null) {
            if (!correcto || duracion < 1000) {
                archivo.delete()
                txtEstado.text = "Grabación de menos de 1 segundo: descartada"
            } else {
                ultimaNota = archivo
                val kb = archivo.length() / 1024
                txtNota.text = "${archivo.name} ($kb KB)"
                txtEstado.text = "Nota guardada"
                Log.d(TAG, "Ruta: ${archivo.absolutePath}")
            }
        }
        btnEscuchar.isEnabled = ultimaNota != null
    }

    private fun escuchar() {
        val nota = ultimaNota ?: return
        detenerReproduccion()
        try {
            reproductor = MediaPlayer().apply {
                setDataSource(nota.absolutePath)
                setOnCompletionListener {
                    detenerReproduccion()
                    txtEstado.text = "Reproducción terminada"
                }
                prepare()
                start()
            }
            txtEstado.text = "Reproduciendo…"
        } catch (e: Exception) {
            Log.e(TAG, "No se pudo reproducir", e)
            txtEstado.text = "No se pudo reproducir la nota"
        }
    }

    private fun detenerReproduccion() {
        reproductor?.release()
        reproductor = null
    }

    override fun onStop() {
        super.onStop()
        if (grabando) pararGrabacion()
        detenerReproduccion()
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }
}