# Cuicacalli

*Cuicacalli* significa **«casa del canto»** en náhuatl: así se llamaban las casas donde se enseñaba a cantar y danzar.
(Antes esta app se llamaba MusicPP.)

Reproductor de música para Android, **sin anuncios, sin cuentas y sin internet**. Solo tu música.

## Novedades de la 1.6

- **Scroll más fluido**, sobre todo en celulares de gama baja: el APK ahora se compila en versión optimizada
  (antes salía la de depuración), el código se precompila al instalar y el fondo tornasol se pinta una sola vez.

## Novedades de la 1.5

- **Nuevo nombre: Cuicacalli.** Se instala encima de MusicPP y conserva tus playlists, favoritas y ajustes.
- **Temas** (Ajustes → Apariencia): seis de fábrica con nombres en náhuatl — Cozamalotl (arcoíris), Itztli (obsidiana),
  Tonatiuh (sol), Cuauhtla (bosque), Yohualli (noche) y Teponaztli (tambor) — y puedes **guardar los tuyos** con nombre.
  Mantén presionado uno tuyo para borrarlo.
- **Color libre**: el círculo arcoíris al final de cada fila abre un selector para elegir cualquier color de acento,
  de fondo, de la letra y del texto.
- **Fondo vivo**: el fondo puede tomar los colores de la **portada** de la canción que suena, o ser **una foto tuya**,
  con controles para oscurecer y desenfocar. (El desenfoque de fotos necesita Android 12 o más nuevo.)
- **Formas y tamaños**: portadas redondeadas, cuadradas, en círculo o como **disco que gira** mientras suena;
  esquinas ajustables; lista compacta, normal o amplia; lista con o sin portadas; título en mayúsculas o normal.

## Novedades de la 1.4

- **Arreglado**: títulos, íconos y textos que salían negros (y no se veían) sobre el fondo oscuro, sobre todo en el reproductor.
- La hora, la batería y los botones de Android ahora siempre se ven claros, aunque el celular esté en modo claro.
- **Texto de la app personalizable** (Ajustes → Apariencia → Texto de la app): color y fuente de títulos, listas y botones.

## Novedades de la 1.3

- **Letra personalizable** (Ajustes → Apariencia → Letra de las canciones): color (blanco, acento, crema, dorado, rosa, menta, celeste), fuente (Moderna, Clásica, Máquina, Manuscrita), tamaño y negrita, con vista previa en vivo.

## Novedades de la 1.2

- **Ajustes → Apariencia**: elige el estilo **Tornasol** o **Minimalista** (fondo negro liso, tarjetas planas, sin brillos), el color de acento (7 opciones), qué tan intensos son los brillos del fondo y el tamaño de la letra de las canciones. Los cambios se ven al instante.
- **La letra ya no se pierde en el fondo**: se muestra sobre un panel oscuro, con sombra y más contraste; los brillos bajan mientras ves la letra.

## Novedades de la 1.1

- **Carpetas**: pestaña «Mis Carpetas» en cuadrícula. Las grabaciones, WhatsApp, tonos y alarmas se ocultan solas; puedes mostrar u ocultar cualquier carpeta desde su menú ⋮.
- **Crear carpetas** (se crean de verdad dentro de *Música*) y **mover canciones** entre carpetas: menú ⋮ → «Mover a carpeta…», o mantén presionada una canción para seleccionar varias. En Android 11+ el sistema pide permiso una vez por cada movimiento.
- **Favoritas** con el corazón del reproductor.
- **Más rápida**: ahora se compila la versión optimizada (R8), con perfiles de arranque y menos redibujados.
- **Nuevo diseño** de vidrio oscuro con brillos tornasol.

> Importante: la 1.1 usa una firma fija. Si tenías la 1.0, desinstálala una vez antes de instalar esta. De aquí en adelante, cada APK nuevo se instala encima sin perder nada.

## Qué hace

- **Encuentra sola tus canciones**: busca en todo el celular los MP3, M4A, FLAC, OGG, etc. (ignora audios de menos de 30 s, tonos y grabaciones).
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

1. Crea un repositorio nuevo en GitHub (por ejemplo `Cuicacalli`) y sube **todo el contenido** de esta carpeta, incluida la carpeta oculta `.github`.
2. GitHub compila solo: entra a la pestaña **Actions** y espera a que termine "Compilar APK" (unos 5 minutos).
3. Ve a **Releases** (columna derecha de tu repo) y descarga `Cuicacalli.apk` desde el celular.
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
