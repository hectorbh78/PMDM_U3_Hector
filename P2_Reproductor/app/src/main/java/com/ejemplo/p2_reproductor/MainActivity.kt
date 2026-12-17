package com.ejemplo.p2_reproductor

import android.animation.ObjectAnimator
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.animation.LinearInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.switchmaterial.SwitchMaterial

class Pista(val titulo: String, val recurso: Int)

class MainActivity : AppCompatActivity() {

    private val TAG = "P2"

    private val pistasNormales = listOf(
        Pista("Pista 1", R.raw.pista1),
        Pista("Pista 2", R.raw.pista2),
        Pista("Pista 3", R.raw.pista3)
    )
    private val pistaRota = Pista("Pista rota", R.raw.pista_rota)
    private var pistas: List<Pista> = pistasNormales

    private var indice = 0
    private var mediaPlayer: MediaPlayer? = null
    private var preparado = false
    private var arrastrando = false

    private lateinit var disco: ImageView
    private lateinit var txtPista: TextView
    private lateinit var txtTiempo: TextView
    private lateinit var seekProgreso: SeekBar
    private lateinit var btnPlay: Button
    private lateinit var switchRota: SwitchMaterial
    private lateinit var animador: ObjectAnimator

    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            val mp = mediaPlayer
            if (mp != null && preparado && !arrastrando) {
                seekProgreso.progress = mp.currentPosition
                txtTiempo.text = "${formato(mp.currentPosition)} / ${formato(mp.duration)}"
            }
            handler.postDelayed(this, 500)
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

        disco = findViewById(R.id.disco)
        txtPista = findViewById(R.id.txtPista)
        txtTiempo = findViewById(R.id.txtTiempo)
        seekProgreso = findViewById(R.id.seekProgreso)
        btnPlay = findViewById(R.id.btnPlay)
        switchRota = findViewById(R.id.switchRota)

        animador = ObjectAnimator.ofFloat(disco, "rotation", 0f, 360f).apply {
            duration = 4000
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
        }

        var reproducir = false
        if (savedInstanceState != null) {
            indice = savedInstanceState.getInt("indice", 0)
            reproducir = savedInstanceState.getBoolean("sonando", false)
            if (savedInstanceState.getBoolean("conRota", false)) {
                switchRota.isChecked = true
                pistas = pistasNormales + pistaRota
            }
        }

        btnPlay.setOnClickListener {
            val mp = mediaPlayer
            if (mp == null || !preparado) return@setOnClickListener
            if (mp.isPlaying) pausar() else reproducirAhora()
        }
        findViewById<Button>(R.id.btnSiguiente).setOnClickListener { siguiente() }
        findViewById<Button>(R.id.btnAnterior).setOnClickListener { anterior() }

        seekProgreso.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                if (fromUser && preparado) {
                    txtTiempo.text = "${formato(p)} / ${formato(mediaPlayer?.duration ?: 0)}"
                }
            }
            override fun onStartTrackingTouch(s: SeekBar?) {
                arrastrando = true
            }
            override fun onStopTrackingTouch(s: SeekBar?) {
                arrastrando = false
                if (preparado) mediaPlayer?.seekTo(seekProgreso.progress)
            }
        })

        switchRota.setOnCheckedChangeListener { _, marcado ->
            pistas = if (marcado) pistasNormales + pistaRota else pistasNormales
            if (indice >= pistas.size) indice = 0
            cargarPista(indice, false)
        }

        handler.post(ticker)
        cargarPista(indice, reproducir)
    }

    private fun cargarPista(i: Int, reproducir: Boolean) {
        liberar()
        indice = i
        val pista = pistas[indice]

        txtPista.text = "${indice + 1}/${pistas.size} · ${pista.titulo}"
        txtTiempo.text = "0:00 / 0:00"
        seekProgreso.progress = 0
        btnPlay.text = "Play"
        animador.pause()

        val mp = MediaPlayer()
        mediaPlayer = mp
        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setOnErrorListener { _, what, extra ->
                Log.e(TAG, "onError what=$what extra=$extra")
                pistaDanada(pista)
                true
            }
            mp.setOnPreparedListener {
                preparado = true
                seekProgreso.max = it.duration
                txtTiempo.text = "0:00 / ${formato(it.duration)}"
                Log.d(TAG, "Preparada: ${pista.titulo}")
                if (reproducir) reproducirAhora()
            }
            mp.setOnCompletionListener {
                Log.d(TAG, "Terminada: ${pista.titulo}")
                siguiente()
            }
            resources.openRawResourceFd(pista.recurso).use {
                mp.setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            mp.prepareAsync()
        } catch (e: Exception) {
            Log.e(TAG, "No se pudo cargar ${pista.titulo}", e)
            pistaDanada(pista)
        }
    }

    private fun pistaDanada(pista: Pista) {
        Toast.makeText(
            this,
            "La pista \"${pista.titulo}\" está dañada. Se salta.",
            Toast.LENGTH_LONG
        ).show()
        siguiente()
    }

    private fun reproducirAhora() {
        mediaPlayer?.start()
        btnPlay.text = "Pausa"
        if (!animador.isStarted) animador.start() else animador.resume()
    }

    private fun pausar() {
        mediaPlayer?.pause()
        btnPlay.text = "Play"
        animador.pause()
    }

    private fun siguiente() = cargarPista((indice + 1) % pistas.size, true)
    private fun anterior() = cargarPista((indice - 1 + pistas.size) % pistas.size, true)

    private fun liberar() {
        preparado = false
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun formato(ms: Int): String = "%d:%02d".format(ms / 60000, (ms / 1000) % 60)

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("indice", indice)
        outState.putBoolean("sonando", preparado && mediaPlayer?.isPlaying == true)
        outState.putBoolean("conRota", switchRota.isChecked)
    }

    override fun onStop() {
        super.onStop()
        if (preparado && mediaPlayer?.isPlaying == true) pausar()
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        animador.cancel()
        liberar()
        super.onDestroy()
    }
}