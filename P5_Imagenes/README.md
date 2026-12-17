## E5 · Editor de fotos
Carpeta: `P5_Imagenes`

- Elegir foto, cargarla más pequeña y ponerla en gris
- Brillo, contraste y rotar 90°

### Captura 1: foto cargada
La foto original mide 5664x8480. La app la carga a 708x1060.

![EJ5 foto cargada](/P5_Imagenes/captura_app.png)

### Captura 2: filtros
Foto en gris, con brillo y contraste cambiados y girada 90°.

![EJ5 filtros](../P5_Imagenes/captura_filtros.png)

### Explicación
- Las fotos del móvil son muy grandes. La app las carga más pequeñas con `inSampleSize`. Salió 8 porque así el lado grande mide 1060 px, menos de 1080.
- El gris, el brillo y el contraste se hacen con un `ColorMatrix`. La foto original no cambia.
- Para rotar se usa una `Matrix` que gira la foto 90°.
