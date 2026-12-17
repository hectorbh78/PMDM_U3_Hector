# UD3 · Integración de contenidos multimedia
**Módulo 0489 · PMDM · 2.º DAM**

| Ejercicio | Nombre | Estado |
|---|---|---|
| E1 | Botonera de sonidos | Completado |
| E2 | Lista de reproducción | Completado |
| E3 | Reproductor de vídeo | Completado |
| E4 | Grabadora de notas de voz | Completado |
| E5 | Editor de fotos | Completado |

---

## E1 · Botonera de sonidos
Carpeta: `P1_Sonidos`

- Tres botones con tres sonidos que suenan a la vez
- Música en bucle y barra de volumen
- Velocidad, silencio y `onStart()` / `onStop()`

![EJ1 botonera](./P1_Sonidos/captura_p1.png)

**Explicación**
- `SoundPool` reproduce sonidos cortos y deja que suenen varios a la vez.
- `setMaxStreams()` es el número de sonidos que pueden sonar a la vez. Puse 3.
- `MediaPlayer` reproduce la música. Con `isLooping = true` se repite.
- La barra de volumen va de 0 a 100 y cambia el volumen de la música.
- Los sonidos se crean en `onStart()` y se liberan en `onStop()` para no gastar memoria.

---

## E2 · Lista de reproducción
Carpeta: `P2_Reproductor`

- Barra de progreso con el tiempo `0:12 / 0:20`
- Tres pistas con Anterior / Siguiente
- Pista rota saltada y disco que gira

![EJ2 reproductor](./P2_Reproductor/cap1_P2.png)
![EJ2 pista rota](./P2_Reproductor/cap2roto_P2.png)

**Explicación**
- La barra se actualiza cada segundo con la posición de la canción. Si la arrastro, salta a ese punto.
- Las pistas son un círculo: después de la 3 vuelve a la 1.
- Cuando acaba una pista, pasa sola a la siguiente.
- **¿Qué pasa si `onError` devuelve `false`?** Android cree que la pista ha terminado y el reproductor queda roto. Si devuelve `true`, le digo que ya lo he arreglado yo.
- Si una pista está rota, la app avisa y pasa a la siguiente sin cerrarse.

---

## E3 · Reproductor de vídeo
Carpeta: `P3_Video`

- Vídeo que se reproduce al abrir la app
- Lista de vídeos y estado en pantalla
- Subtítulos, Reintentar y posición al girar

![EJ3 vídeo](UD3_Trabajo/P3_Video/captura_app.png)

![EJ3 Logcat](UD3_Trabajo/P3_Video/captura_logcat.png)

**Explicación**
- El vídeo lo reproduce `ExoPlayer` y se ve en un `PlayerView`.
- La lista tiene un vídeo del móvil y otro de internet.
- El estado se muestra en español: «Cargando…», «Listo» y «Terminado».
- **Estados en Logcat:** `IDLE` → `BUFFERING` → `READY` → `ENDED`.
- Si hay error, sale un mensaje y un botón Reintentar.
- Al girar el móvil se guarda el segundo del vídeo y sigue desde ahí.

---

## E4 · Grabadora de notas de voz
Carpeta: `P4_Camara`

- Pedir permiso del micrófono
- Grabar, parar y escuchar
- Cronómetro y medidor de nivel

![EJ4 grabadora](UD3_Trabajo/P4_Camara/captura_app.png)

![EJ4 Device Explorer](UD3_Trabajo/P4_Camara/captura_device_explorer.png)

**Explicación**
- El permiso `RECORD_AUDIO` se pide al pulsar Grabar. Si lo había negado antes, la app explica para qué sirve. Si lo niega, no se cierra.
- `MediaRecorder` graba en formato `.m4a`.
- El nombre lleva la fecha y la hora: `nota_AAAAMMDD_HHMMSS.m4a`.
- Se muestra el nombre y el tamaño en KB.
- `MediaPlayer` reproduce la última nota.
- Las grabaciones de menos de 1 segundo se borran.

---

## E5 · Editor de fotos
Carpeta: `P5_Imagenes`

- Elegir foto, cargarla más pequeña y ponerla en gris
- Brillo, contraste y rotar 90°

### Captura 1: foto cargada
La foto original mide 5664x8480. La app la carga a 708x1060.

![EJ5 foto cargada](./P5_Imagenes/captura_app.png)

### Captura 2: filtros
Foto en gris, con brillo y contraste cambiados y girada 90°.

![EJ5 filtros](./P5_Imagenes/captura_filtros.png)

### Explicación
- Las fotos del móvil son muy grandes. La app las carga más pequeñas con `inSampleSize`. Salió 8 porque así el lado grande mide 1060 px, menos de 1080.
- El gris, el brillo y el contraste se hacen con un `ColorMatrix`. La foto original no cambia.
- Para rotar se usa una `Matrix` que gira la foto 90°.
