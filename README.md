# MusicPP

Reproductor de música para Android, **sin anuncios, sin cuentas y sin internet**. Solo tu música.

## Qué hace

- **Encuentra sola tus canciones**: busca en todo el celular los MP3, M4A, FLAC, OGG, etc. (ignora audios de menos de 30 s, como notas de voz).
- **Playlists propias**: crear, renombrar, eliminar, agregar varias canciones a la vez, reordenar y quitar.
- **Reproducción**: play/pausa, siguiente/anterior, aleatorio, repetir (todo / una), cola editable, "reproducir a continuación".
- **Segundo plano**: sigue sonando con la pantalla apagada y tiene controles en la notificación, en la pantalla bloqueada y en audífonos Bluetooth. Se pausa si desconectas los audífonos.
- **Portadas** del álbum (las que trae el archivo).
- **Letras**:
  - Archivos `.lrc` con el mismo nombre que la canción (`Cielito lindo.mp3` → `Cielito lindo.lrc`) o `Artista - Título.lrc`.
  - Si el `.lrc` tiene tiempos, la línea actual se resalta y puedes tocar una línea para saltar a ese momento.
  - También lee la letra guardada dentro del MP3 (etiqueta ID3).
  - En Android 13 o más nuevo, elige en **Ajustes → Carpeta de letras** la carpeta donde guardas los `.lrc`.
- **Ecualizador** con preajustes (Rock, Pop, Jazz…) y bandas manuales; se guarda tu configuración.
- **Temporizador para dormir** (5 a 90 min): baja el volumen poco a poco y pausa.
- Buscador sin importar acentos y orden por título, artista o recientes.
- Tema oscuro.

## Cómo obtener el APK (sin instalar nada en tu compu)

1. Crea un repositorio nuevo en GitHub (por ejemplo `MusicPP`) y sube **todo el contenido** de esta carpeta, incluida la carpeta oculta `.github`.
2. GitHub compila solo: entra a la pestaña **Actions** y espera a que termine "Compilar APK" (unos 5 minutos).
3. Ve a **Releases** (columna derecha de tu repo) y descarga `MusicPP.apk` desde el celular.
4. Ábrelo y permite "instalar apps de origen desconocido" cuando Android lo pida.

Cada vez que subas cambios, se genera un APK nuevo.

> Si la compilación falla, abre el paso rojo en Actions, copia el error y pásamelo para corregirlo.

## Compilar en tu compu (opcional)

Abre la carpeta con **Android Studio** (Ladybug o más nuevo) y presiona ▶ Run con el celular conectado.

## Tecnología

- Kotlin + Jetpack Compose (Material 3)
- Media3 / ExoPlayer y MediaSession para la reproducción en segundo plano
- Coil para las portadas
- Las playlists se guardan en un archivo JSON dentro de la app

## Estructura

```
app/src/main/java/com/rene/musicpp/
├── data/        canciones, playlists y letras (.lrc e ID3)
├── playback/    servicio de reproducción, ecualizador, temporizador
├── ui/          pantallas (canciones, playlists, reproductor, ajustes)
└── util/        utilidades de texto y tiempo
```
