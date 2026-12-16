package com.ejemplo.p5_imagenes

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial
import kotlin.math.max

class MainActivity : AppCompatActivity() {

    private lateinit var imagen: ImageView
    private lateinit var info: TextView
    private lateinit var switchGris: SwitchMaterial
    private lateinit var seekBrillo: SeekBar
    private lateinit var seekContraste: SeekBar

    private var bitmap: Bitmap? = null

    private val selector = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) cargarFoto(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imagen = findViewById(R.id.imagen)
        info = findViewById(R.id.info)
        switchGris = findViewById(R.id.switchGris)
        seekBrillo = findViewById(R.id.seekBrillo)
        seekContraste = findViewById(R.id.seekContraste)

        findViewById<Button>(R.id.btnElegir).setOnClickListener {
            selector.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        findViewById<Button>(R.id.btnRotar).setOnClickListener { rotar90() }

        switchGris.setOnCheckedChangeListener { _, _ -> aplicarFiltro() }

        val listener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) = aplicarFiltro()
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        }
        seekBrillo.setOnSeekBarChangeListener(listener)
        seekContraste.setOnSeekBarChangeListener(listener)
    }

    private fun cargarFoto(uri: Uri) {
        val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opciones)
        }
        val ancho = opciones.outWidth
        val alto = opciones.outHeight

        var muestreo = 1
        while (max(ancho, alto) / muestreo >= 1080) {
            muestreo *= 2
        }
        Log.d("E5", "Original: ${ancho}x$alto -> inSampleSize=$muestreo")

        // Paso 3: decodificar de verdad, ya reducida
        val opcionesReales = BitmapFactory.Options().apply { inSampleSize = muestreo }
        bitmap = contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opcionesReales)
        }

        bitmap?.let {
            info.text = "Original ${ancho}x$alto · cargada ${it.width}x${it.height} · inSampleSize=$muestreo"
            Log.d("E5", "Cargada: ${it.width}x${it.height}")
        }
        imagen.setImageBitmap(bitmap)
        aplicarFiltro()
    }

    private fun aplicarFiltro() {
        val matriz = ColorMatrix()

        if (switchGris.isChecked) matriz.setSaturation(0f)

        val brillo = (seekBrillo.progress - 100).toFloat()
        val contraste = seekContraste.progress / 100f
        val desplazamiento = brillo + 128f * (1 - contraste)

        val ajuste = ColorMatrix(floatArrayOf(
            contraste, 0f, 0f, 0f, desplazamiento,
            0f, contraste, 0f, 0f, desplazamiento,
            0f, 0f, contraste, 0f, desplazamiento,
            0f, 0f, 0f, 1f, 0f
        ))
        matriz.postConcat(ajuste)

        imagen.colorFilter = ColorMatrixColorFilter(matriz)
    }

    private fun rotar90() {
        val actual = bitmap ?: return
        val m = Matrix().apply { postRotate(90f) }
        bitmap = Bitmap.createBitmap(actual, 0, 0, actual.width, actual.height, m, true)
        imagen.setImageBitmap(bitmap)
        aplicarFiltro()
    }
}