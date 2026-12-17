package com.ejemplo.p1_sonidos

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial

class MainActivity : AppCompatActivity() {

    private var soundPool: SoundPool? = null
    private var mediaPlayer: MediaPlayer? = null
    private var idEfecto1 = 0
    private var idEfecto2 = 0
    private var idEfecto3 = 0

    private lateinit var btnMusica: Button
    private lateinit var txtVolumen: TextView
    private lateinit var txtVelocidad: TextView
    private lateinit var seekVolumen: SeekBar
    private lateinit var seekVelocidad: SeekBar
    private lateinit var switchSilencio: SwitchMaterial

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnMusica = findViewById(R.id.btnMusica)
        txtVolumen = findViewById(R.id.txtVolumen)
        txtVelocidad = findViewById(R.id.txtVelocidad)
        seekVolumen = findViewById(R.id.seekVolumen)
        seekVelocidad = findViewById(R.id.seekVelocidad)
        switchSilencio = findViewById(R.id.switchSilencio)

        // NIVEL 1: tres botones, tres efectos
        findViewById<Button>(R.id.btnEfecto1).setOnClickListener { sonar(idEfecto1) }
        findViewById<Button>(R.id.btnEfecto2).setOnClickListener { sonar(idEfecto2) }
        findViewById<Button>(R.id.btnEfecto3).setOnClickListener { sonar(idEfecto3) }

        // NIVEL 2: botón Play/Pausa de la música
        btnMusica.setOnClickListener {
            val mp = mediaPlayer ?: return@setOnClickListener
            if (mp.isPlaying) {
                mp.pause()
                btnMusica.text = "Play"
            } else {
                mp.start()
                btnMusica.text = "Pausa"
            }
        }

        // NIVEL 2: barra de volumen 0-100
        seekVolumen.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) = aplicarVolumen()
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        // RETO: barra de velocidad 0.5x - 2.0x
        seekVelocidad.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                txtVelocidad.text = "Velocidad efectos: ${velocidad()}x"
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        // RETO: interruptor Silencio
        switchSilencio.setOnCheckedChangeListener { _, _ -> aplicarVolumen() }
    }

    // RETO: los recursos se CREAN en onStart...
    override fun onStart() {
        super.onStart()

        val atributos = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(3)               // hasta 3 sonidos a la vez
            .setAudioAttributes(atributos)
            .build()

        soundPool?.let {
            idEfecto1 = it.load(this, R.raw.efecto_beep, 1)
            idEfecto2 = it.load(this, R.raw.efecto_boing, 1)
            idEfecto3 = it.load(this, R.raw.efecto_tambor, 1)
        }

        mediaPlayer = MediaPlayer.create(this, R.raw.pista1).apply {
            isLooping = true                // música en bucle
        }

        btnMusica.text = "Play"
        aplicarVolumen()
    }

    // ...y se LIBERAN en onStop
    override fun onStop() {
        super.onStop()
        soundPool?.release()
        soundPool = null
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun sonar(id: Int) {
        val vol = if (switchSilencio.isChecked) 0f else 1f
        // play(id, volumenIzq, volumenDer, prioridad, repetir, velocidad)
        soundPool?.play(id, vol, vol, 1, 0, velocidad())
    }

    private fun velocidad(): Float = 0.5f + seekVelocidad.progress / 10f

    private fun aplicarVolumen() {
        val vol = if (switchSilencio.isChecked) 0f else seekVolumen.progress / 100f
        mediaPlayer?.setVolume(vol, vol)
        txtVolumen.text = "Volumen: ${seekVolumen.progress}%"
    }
}