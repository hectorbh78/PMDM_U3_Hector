## E4 · Grabadora de notas de voz
Carpeta: `P4_Camara`

- Pedir permiso del micrófono
- Grabar, parar y escuchar
- Cronómetro y medidor de nivel

![EJ4 grabadora](/P4_Camara/notasave_P4.png)

![EJ4 Device Explorer](/P4_Camara/explorador_P4.png)

**Explicación**
- El permiso `RECORD_AUDIO` se pide al pulsar Grabar. Si lo había negado antes, la app explica para qué sirve. Si lo niega, no se cierra.
- `MediaRecorder` graba en formato `.m4a`.
- El nombre lleva la fecha y la hora: `nota_AAAAMMDD_HHMMSS.m4a`.
- Se muestra el nombre y el tamaño en KB.
- `MediaPlayer` reproduce la última nota.
- Las grabaciones de menos de 1 segundo se borran.
