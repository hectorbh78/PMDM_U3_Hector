package com.ejemplo.p3_video

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {

    private val TAG = "Ciclo de vida"
    private val URL_RED =
        "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"

    private var player: ExoPlayer? = null

    private lateinit var playerView: PlayerView
    private lateinit var txtTitulo: TextView
    private lateinit var txtEstado: TextView
    private lateinit var txtError: TextView
    private lateinit var btnReintentar: Button

    private var indice = 0
    private var posicion = 0L
    private var reproducirAlVolver = true

    private val escucha = object : Player.Listener {

        override fun onPlaybackStateChanged(playbackState: Int) {
            val (nombre, texto) = when (playbackState) {
                Player.STATE_IDLE -> "IDLE" to "Parado"
                Player.STATE_BUFFERING -> "BUFFERING" to "Cargando…"
                Player.STATE_READY -> "READY" to "Listo"
                Player.STATE_ENDED -> "ENDED" to "Terminado"
                else -> "?" to "?"
            }
            Log.d(TAG, "Estado: $nombre")
            txtEstado.text = "Estado: $texto"
            if (playbackState == Player.STATE_READY) ocultarError()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            txtTitulo.text = mediaItem?.mediaMetadata?.title ?: ""
            ocultarError()
        }

        override fun onPlayerError(error: PlaybackException) {
            Log.e(TAG, "Error: ${error.errorCodeName}", error)
            val mensaje = when (error.errorCode) {
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                    "No hay conexión a internet. Comprueba la red y pulsa Reintentar."
                else ->
                    "No se puede reproducir este vídeo. Pulsa Reintentar."
            }
            txtError.text = mensaje
            txtError.visibility = View.VISIBLE
            btnReintentar.visibility = View.VISIBLE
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

        playerView = findViewById(R.id.playerView)
        txtTitulo = findViewById(R.id.txtTitulo)
        txtEstado = findViewById(R.id.txtEstado)
        txtError = findViewById(R.id.txtError)
        btnReintentar = findViewById(R.id.btnReintentar)

        if (savedInstanceState != null) {
            indice = savedInstanceState.getInt("indice", 0)
            posicion = savedInstanceState.getLong("posicion", 0L)
            reproducirAlVolver = savedInstanceState.getBoolean("reproducir", true)
        }

        findViewById<Button>(R.id.btnSiguiente).setOnClickListener {
            player?.let { it.seekTo((it.currentMediaItemIndex + 1) % it.mediaItemCount, 0L) }
        }
        findViewById<Button>(R.id.btnAnterior).setOnClickListener {
            player?.let {
                val n = it.mediaItemCount
                it.seekTo((it.currentMediaItemIndex - 1 + n) % n, 0L)
            }
        }
        btnReintentar.setOnClickListener {
            ocultarError()
            player?.prepare()
        }
    }

    override fun onStart() {
        super.onStart()
        iniciarReproductor()
    }

    override fun onStop() {
        super.onStop()
        liberarReproductor()
    }

    private fun iniciarReproductor() {
        val subtitulos = MediaItem.SubtitleConfiguration.Builder(
            Uri.parse("android.resource://$packageName/${R.raw.subtitulos}")
        )
            .setMimeType(MimeTypes.TEXT_VTT)
            .setLanguage("es")
            .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
            .build()

        val local = MediaItem.Builder()
            .setUri("android.resource://$packageName/${R.raw.video_prueba}")
            .setSubtitleConfigurations(listOf(subtitulos))
            .setMediaMetadata(MediaMetadata.Builder().setTitle("Vídeo local").build())
            .build()

        val red = MediaItem.Builder()
            .setUri(URL_RED)
            .setMediaMetadata(MediaMetadata.Builder().setTitle("Vídeo en red").build())
            .build()

        val p = ExoPlayer.Builder(this).build()
        player = p
        playerView.player = p
        p.addListener(escucha)
        p.setMediaItems(listOf(local, red), indice, posicion)
        p.playWhenReady = reproducirAlVolver
        p.prepare()
    }

    private fun liberarReproductor() {
        player?.let {
            indice = it.currentMediaItemIndex
            posicion = it.currentPosition
            reproducirAlVolver = it.playWhenReady
            it.removeListener(escucha)
            it.release()
        }
        player = null
        playerView.player = null
    }

    private fun ocultarError() {
        txtError.visibility = View.GONE
        btnReintentar.visibility = View.GONE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        player?.let {
            indice = it.currentMediaItemIndex
            posicion = it.currentPosition
            reproducirAlVolver = it.playWhenReady
        }
        outState.putInt("indice", indice)
        outState.putLong("posicion", posicion)
        outState.putBoolean("reproducir", reproducirAlVolver)
    }
}