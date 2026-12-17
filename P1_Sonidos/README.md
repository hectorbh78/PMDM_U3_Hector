## E1 · Botonera de sonidos
Carpeta: `P1_Sonidos`

- Tres botones con tres sonidos que suenan a la vez
- Música en bucle y barra de volumen
- Velocidad, silencio y `onStart()` / `onStop()`

![EJ1 botonera](/P1_Sonidos/captura_p1.png)

**Explicación**
- `SoundPool` reproduce sonidos cortos y deja que suenen varios a la vez.
- `setMaxStreams()` es el número de sonidos que pueden sonar a la vez. Puse 3.
- `MediaPlayer` reproduce la música. Con `isLooping = true` se repite.
- La barra de volumen va de 0 a 100 y cambia el volumen de la música.
- Los sonidos se crean en `onStart()` y se liberan en `onStop()` para no gastar memoria.
