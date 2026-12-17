## E3 · Reproductor de vídeo
Carpeta: `P3_Video`

- Vídeo que se reproduce al abrir la app
- Lista de vídeos y estado en pantalla
- Subtítulos, Reintentar y posición al girar

![EJ3 vídeo](/P3_Video/subtitulos_P3.png)

![EJ3 Logcat](/P3_Video/logcat_P3.png)

**Explicación**
- El vídeo lo reproduce `ExoPlayer` y se ve en un `PlayerView`.
- La lista tiene un vídeo del móvil y otro de internet.
- El estado se muestra en español: «Cargando…», «Listo» y «Terminado».
- **Estados en Logcat:** `IDLE` → `BUFFERING` → `READY` → `ENDED`.
- Si hay error, sale un mensaje y un botón Reintentar.
- Al girar el móvil se guarda el segundo del vídeo y sigue desde ahí.
