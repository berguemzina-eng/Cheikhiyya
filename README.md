# الطريقة الشيخية — App Android nativa en Kotlin (100% offline)

Proyecto Android **nativo** (Kotlin + Jetpack Compose). Sin WebView,
sin llamadas de red: **el permiso de INTERNET ni siquiera está
declarado** en `AndroidManifest.xml`, así que el sistema operativo
bloquea cualquier intento de conexión aunque el código lo intentara.
La única excepción es "الكتاب الذهبي", que abre el navegador externo
del teléfono (como cualquier enlace a redes sociales) solo cuando el
usuario lo toca explícitamente.

## Versión 2.2

**Regla de contenido:** todo el contenido viene únicamente de www.cheikhiyya.com.

- **المواسم والمناسبات**: solo lo que cita www.cheikhiyya.com (موسم عين بني
  مطهر، موسم سيدي الشيخ وموسم أبي حفص بالأبيض، موسم سيدي أحمد بن الشيخ
  بجرادة) + المولد النبوي (`util/Hijri.kt`, `data/Extras.kt`).
- **Recordatorios**: notificación de wird mañana/tarde (horas ajustables) y
  aviso de ocasiones próximas (`util/Reminders.kt`). Ajustes → التذكير.
- **خريطة الزوايا**: 18 zauias con botón «الطريق» que abre Google Maps.
- **حكمة اليوم** en la portada (solo dichos y versos que aparecen en la web).
- **Compartir como imagen** (versos y hikma, 1080×1350) — `util/ShareCard.kt`.
- **Widget** «بيت اليوم» para la pantalla de inicio — `util/VerseWidget.kt`.
- **سياسة الخصوصية** en la app + `PRIVACY.md`; texto de Google Play en `STORE_LISTING.md`.
- Corregido: «زاوية سيدي الحاج إبراهيم» (Adrar) estaba en la lista de Marruecos.

**Carpetas nuevas** (súbelas también): `java/.../util/`, `res/xml/`, `res/layout/`.

## Versión 2.1 — dos diseños a elegir

En الإعدادات ← «تصميم التطبيق» se elige entre:
- **الزمرّد والنور** (nuevo, por defecto): barra inferior, pestañas الأوراد y المكتبة.
- **الكلاسيكي** (el de la versión 1.2): portada con cabecera verde y
  cuadrícula, menú lateral, fondo crema y modo noche para toda la app.
El cambio es inmediato y se guarda. El resto de pantallas (lectura,
مسبحة, الأوراد…) se adaptan a los colores del diseño elegido.

## Versión 2.0 — diseño «الزمرّد والنور»

- **Nuevo diseño**: fondo esmeralda oscuro con dorado y estrella de ocho
  puntas; pantallas de lectura en papel claro (o modo noche).
- **Barra inferior** con 4 pestañas: الرئيسية، الأوراد، المكتبة، البحث
  (sustituye al menú lateral).
- **الرئيسية**: saludo según la hora, fecha hégira, anillo del «ورد اليوم»,
  verso del día, accesos a los awrad, «تابع القراءة» y «اكتشف».
- **الأوراد**: lista diaria (حزب الفلاح، الأذكار، المسبحة، الياقوتة،
  الحضرة) que se marca como hecha y se reinicia cada día. La مسبحة se
  marca sola al llegar a 100.
- **المكتبة**: favoritos + todas las secciones.
- **Lectura**: letra Amiri, primera palabra destacada, favoritos (🔖),
  botón de modo noche, compartir y anterior/siguiente.
- **المسبحة**: anillo de 33 cuentas que se iluminan al contar.
- **Letra Amiri**: se descarga sola en GitHub Actions (paso «Descargar
  tipografía Amiri»). Si falla, la app usa la letra del sistema.

## Novedades de la versión 1.2

- **Contenido nuevo de www.cheikhiyya.com** (adaptado): وفاة سيدي الشيخ
  وألقابه، ملوك المغرب السعديون والطريقة، نسبة القصيدة الياقوتة، سيدي
  خليفة, y una sección nueva **سلسلة الشيخ سيدي بوعمامة** (presentación +
  resúmenes de 10 episodios), en `data/SiteExtra.kt`.
- **Corregido**: 3 biografías (سيدي أحمد بن بحوص، سيدي قدور بن حمزة،
  سيدي لخضر بن قومار) existían pero no estaban registradas y salía
  «سيضاف قريبا».
- **Portada**: fecha hégira del día y tarjeta «بيت اليوم من الياقوتة»
  (cambia cada día), más accesos a la serie de Bouamama y al buscador.
- **Artículos**: título grande, tiempo de lectura, texto más legible y
  botones «السابق / التالي» dentro de cada sección.

## Novedades de la versión 1.1

- **Modo nocturno** y **tamaño de letra** ajustable (pantalla الإعدادات,
  icono ⚙ en la portada o en el menú). Se guardan en el teléfono.
- **Contadores guardados**: المسبحة (uno por cada dhikr), حزب الفلاح y
  الحضرة ya no vuelven a cero al salir. Botón ↻ arriba para ponerlos a cero.
- **Buscador** (icono 🔍): busca en artículos, zauias, sheikhs, الياقوتة,
  الحضرة y حزب الفلاح, sin importar tashkil, tatwil ni hamzas. Un resultado
  de الياقوتة abre la pantalla directamente en ese verso.
- **Compartir** artículos y versos de الياقوتة (WhatsApp, etc.).
- **Imagen y audio en artículos**: los campos `imageRes` / `audioRes`
  ya funcionan (antes estaban declarados pero no se mostraban).
- **Galerías de fotos** listas: الصور (شيوخ / زوايا) y المتحف (كتب / رسائل).
- **Recitación de الياقوتة** con resaltado del verso que se está recitando.
- **Compilación más estable** (versión de Gradle fija en GitHub Actions)
  y **firma para Google Play** opcional.
- Navegación simplificada: las rutas especiales están en una sola lista
  (`NATIVE_ROUTES` en `nav/Navigation.kt`).

## Cómo añadir fotos (sin tocar código)

Copia las imágenes a `app/src/main/res/drawable/` con estos nombres
(minúsculas, numeradas desde 1, sin saltos):

| Sección | Nombres |
|---|---|
| صور شيوخ الطريقة | `gallery_cheikhs_1.jpg`, `gallery_cheikhs_2.jpg`, … |
| صور زوايا الطريقة | `gallery_zaouia_1.jpg`, … |
| المتحف — كتب | `gallery_kotob_1.jpg`, … |
| المتحف — رسائل | `gallery_rasail_1.jpg`, … |

La galería aparece sola. Pulsando una foto se abre a pantalla completa
con zoom de dos dedos. Mientras no haya fotos, se ve el aviso
«سيضاف قريبا» (o la lista de títulos en el museo).

## Recitación de الياقوتة

1. Copia el audio a `app/src/main/res/raw/yaqouta.mp3` (crea la carpeta
   `raw` si no existe). Aparece un reproductor encima de los versos.
2. Para resaltar el verso recitado y seguirlo automáticamente, rellena
   `YAQOUTA_TIMINGS_MS` en `data/YaqoutaAudio.kt` con el inicio de cada
   verso en milisegundos. Aparecerá además un botón ▶ en cada verso para
   escuchar desde ahí.

## Versión firmada para Google Play

1. Crea tu clave una sola vez en tu ordenador (guárdala bien, sin ella
   no podrás actualizar la app en Play):
   `keytool -genkey -v -keystore cheikhiyya.jks -keyalg RSA -keysize 2048 -validity 10000 -alias cheikhiyya`
2. Conviértela a texto: `base64 -w0 cheikhiyya.jks > clave.txt`
3. En GitHub → Settings → Secrets and variables → Actions, crea:
   `KEYSTORE_BASE64` (contenido de clave.txt), `KEYSTORE_PASSWORD`,
   `KEY_ALIAS` (`cheikhiyya`) y `KEY_PASSWORD`.
4. El workflow generará además el artefacto `cheikhiyya-app-release`
   con `app-release.apk` y `app-release.aab` (el .aab es el que se sube
   a Google Play). Recuerda subir `versionCode` en `app/build.gradle.kts`
   en cada nueva publicación.

## Contenido ya completo (texto real, offline)

- **الرئيسية** — portada con 10 accesos rápidos.
- **التصوف** — pantalla propia con diseño visual (3 niveles del din,
  5 pilares, qué no es tasawwuf).
- **الطريقة الشيخية** — historia, citas de al-Rifa'i/al-Sha'rani/al-Junayd,
  misión, tribus adherentes.
- **العهد والبيعة وآداب الذكر** — ritual de iniciación completo.
- **شروط الانتساب** — 11 condiciones de validez + 14 de perfección.
- **شيوخ الطريقة** — 6 biografías (incluye سيدي حمزة, el sheikh actual,
  con su biografía completa).
- **أشهر الزوايا** — **19 de 22** zauias, por país (Argelia/Marruecos).
  Faltan: بوعرفة, ز ش بوعمامة.
- **سلسلة الطريقة** — 2 versiones (resumida y detallada), con selector
  y un árbol vectorial dorado decorativo.
- **من خريجي الطريقة** — **20 de ~24** discípulos con biografía real.
- **أجداد سيدي الشيخ** — **4/4 completos**.
- **الأذكار والأوراد** — حزب الفلاح (contador), الحضرة (24 versos +
  contador), الياقوتة (178 versos, con función de guardar posición de
  lectura tipo marcador), الأذكار العامة, المسبحة (contador de tasbih
  interactivo con 6 dhikr y metas seleccionables).
- **المتحف** — كتب y رسائل, catálogo con los títulos reales (las
  páginas originales son galerías de fotos sin texto transcribible).
- **الكتاب الذهبي** — enlace externo al grupo de Facebook real.
- **إتصل بنا** — redes sociales reales.

Todo el texto vive en `app/src/main/java/com/cheikhiyya/tariqa/data/`
(`Articles.kt`, `ZawiyasExtra.kt`, `Kharijeen.kt`, `Ancestors.kt`,
`Silsila.kt`, `HizbAlFalah.kt`, `Hadra.kt`, `Yaqouta.kt`, `Museum.kt`)
— es texto Kotlin puro, sin red.

## Qué falta por rellenar

Pendiente real (nombres ya en el menú, esperando texto/imágenes):

- **2 zauias**: بوعرفة, ز ش بوعمامة — sin contenido fiable encontrado
  tras varias búsquedas.
- **~4 discípulos**: سيدي احمد البطيوي، سيدي احمد بن بودي، سيدي ابو
  عبد الله — sin contenido fiable encontrado todavía.
- **Fotos**: las 4 galerías ya están programadas; solo faltan las
  imágenes reales (ver «Cómo añadir fotos»).

**Para añadir una sección nueva:**
1. Escribe el texto como un nuevo `Article(...)` en el archivo de
   datos que corresponda (o crea uno nuevo si es contenido especial).
2. En `Menu.kt`, conecta esa entrada con `articleId = "tu_nuevo_id"`
   (las que faltan usan `articleId = pending("...")`).
3. Si la sección necesita una pantalla especial (como los contadores
   de dhikr), créala en `ui/screens/` y regístrala en
   `nav/Navigation.kt`.

## Diseño islámico y logo

- **Splash screen**: `ui/screens/SplashScreen.kt` — logo real sobre
  fondo verde con patrón geométrico, dura **exactamente 3 segundos**.
- **Logo real integrado** ✅ en splash, portada, menú lateral, barras
  superiores de todas las pantallas, e icono de la app —
  `res/drawable/logo_circular.png` y `logo_horizontal.png`.
- **Cabecera de portada**: silueta festoneada (`ScallopedShape.kt`),
  medallón dorado con resplandor radial (`IslamicMedallion.kt`),
  ornamentos de esquina.
- **Árbol de la silsila**: `SilsilaTree.kt`, motivo vectorial propio
  con ramas doradas y nodos verdes.
- **Divisores ornamentales**: `IslamicDivider.kt`, roseta de 8 puntas
  entre secciones de texto.
- Si más adelante quieres cambiar el logo, solo reemplaza esos dos
  PNG en `res/drawable/` manteniendo el mismo nombre.

## Imágenes y audio (offline)

- **Imágenes**: pon los archivos `.png`/`.jpg` en
  `app/src/main/res/drawable/` (nombres en minúsculas, sin espacios).
  Luego referencia el nombre (sin extensión) en el campo `imageRes`
  del `Article` correspondiente.
- **Audio**: pon los `.mp3` en `app/src/main/res/raw/` y referencia
  el nombre en `audioRes`. El proyecto ya incluye Media3/ExoPlayer.

Como el entorno de trabajo usado para construir esta app no tiene
acceso a internet para descargar binarios, las fotos/audios reales se
añaden subiéndolos directamente al chat de trabajo, o arrastrándolos
tú mismo a las carpetas indicadas.

## Generar el APK

### Opción A — GitHub Actions (recomendada, sin instalar nada)

El proyecto incluye `.github/workflows/build.yml`, 100% Gradle puro:

1. Sube este proyecto a un repo de GitHub.
2. Pestaña **Actions** → el workflow **build** corre solo, o dale a
   **Run workflow**.
3. Al terminar en verde ✅, entra en la ejecución → **Artifacts** →
   descarga `cheikhiyya-app-debug` → ahí está el `.apk`.

### Opción B — Android Studio (en tu ordenador)

1. Abre la carpeta del proyecto con Android Studio.
2. Deja que sincronice Gradle automáticamente.
3. `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`.

## Publicar en Google Play

Ver «Versión firmada para Google Play» más arriba.

## Estructura del proyecto

```
app/src/main/java/com/cheikhiyya/tariqa/
 ├─ MainActivity.kt          punto de entrada, splash, fuerza RTL
 ├─ data/
 │   ├─ Models.kt            modelos MenuNode / Article
 │   ├─ Menu.kt              árbol completo del menú lateral
 │   ├─ Articles.kt          artículos principales (Tasawwuf, Tariqa...)
 │   ├─ ZawiyasExtra.kt      19 zauias adicionales
 │   ├─ Kharijeen.kt         20 biografías de discípulos
 │   ├─ Ancestors.kt         4 ancestros de sidi Cheikh
 │   ├─ Silsila.kt           las 2 cadenas espirituales
 │   ├─ Museum.kt            catálogo del museo
 │   ├─ HizbAlFalah.kt       wird completo con repeticiones
 │   ├─ Hadra.kt             24 versos + dhikr de apertura/cierre
 │   ├─ Yaqouta.kt           178 versos
 │   ├─ YaqoutaAudio.kt      audio y tiempos de cada verso
 │   └─ SearchIndex.kt       índice del buscador
 ├─ settings/
 │   └─ AppSettings.kt       modo nocturno, tamaño de letra, contadores
 ├─ nav/
 │   └─ Navigation.kt        Drawer + NavHost (rutas)
 └─ ui/
     ├─ theme/                colores, formas, patrones decorativos
     └─ screens/              ~20 pantallas (Home, artículos, dhikr...)
```
