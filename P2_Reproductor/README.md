## E2 · Lista de reproducción
Carpeta: `P2_Reproductor`

- Barra de progreso con el tiempo `0:12 / 0:20`
- Tres pistas con Anterior / Siguiente
- Pista rota saltada y disco que gira

![EJ2 reproductor](/P2_Reproductor/cap1_P2.png)
![EJ2 pista rota](/P2_Reproductor/cap2roto_P2.png)

**Explicación**
- La barra se actualiza cada segundo con la posición de la canción. Si la arrastro, salta a ese punto.
- Las pistas son un círculo: después de la 3 vuelve a la 1.
- Cuando acaba una pista, pasa sola a la siguiente.
- **¿Qué pasa si `onError` devuelve `false`?** Android cree que la pista ha terminado y el reproductor queda roto. Si devuelve `true`, le digo que ya lo he arreglado yo.
- Si una pista está rota, la app avisa y pasa a la siguiente sin cerrarse.
