# 🚗 CarLight Launcher

[![Android](https://img.shields.io/badge/Android-8.1%2B%20(API%2027)-3DDC84?logo=android&logoColor=white)](#)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?logo=kotlin&logoColor=white)](#)
[![Architecture](https://img.shields.io/badge/Arch-armeabi--v7a-blue)](#)
[![Footprint](https://img.shields.io/badge/Objetivo%20PSS-%E2%89%A4%2040%20MB-success)](#)
[![Developer](https://img.shields.io/badge/Developed%20by-KencrigDev-black?style=flat&logo=github)](https://github.com/kencrisg)

**CarLight Launcher** es una pantalla de inicio para radios **Topway TS7** con Android 8.1, 1 GB de RAM y pantalla de 1024 × 600. Integra Organic Maps, radio FM, música Bluetooth y recordatorios del vehículo.

## 📐 Pantalla de inicio

| Izquierda · 208 dp | Centro · 568 dp | Derecha · 208 dp |
|---|---|---|
| Velocímetro o datos del viaje | Próxima maniobra, pantalla completa y recarga | Radio FM y controles de sintonía |
| Hora, fecha y acceso a Ajustes | Mapa interactivo de Organic Maps | Mi auto con el odómetro y hasta tres recordatorios |
| Reproducción Bluetooth | Botón GPS en la esquina inferior derecha | Tres accesos personalizables y el botón Apps |

En la TS7 a densidad mdpi, el mapa pasó de 504 a **568 píxeles de ancho**. Las columnas simétricas y los cuatro espacios de 10 dp mantienen el centro del mapa en el eje central de la pantalla.

### 🗺️ Organic Maps y controles táctiles

Organic Maps se ejecuta detrás del panel flotante de CarLight. Puedes arrastrar el mapa y hacer zoom con dos dedos. `TouchRegion` reserva las zonas de los botones y de la próxima maniobra para que CarLight reciba esos toques.

| Botón | Acción | Área táctil |
|---|---|---|
| Pantalla completa | Oculta el panel y deja Organic Maps a pantalla completa. | 76 × 60 dp |
| Recargar | Vuelve a mostrar el panel o trae el mapa al frente. | 76 × 60 dp |
| GPS | Pulsa «Mi ubicación» de Organic Maps mediante el servicio de accesibilidad de CarLight. | 96 × 96 dp |

Los tres círculos miden **44 dp** y comparten iconos blancos, sombra suave y el degradado del color de acento. El margen táctil del GPS se extiende hacia el interior del mapa para facilitar la pulsación. El marco se difumina hacia afuera y el modo oscuro de CarLight deja intactos los colores de Organic Maps.

Al arrancar, CarLight comprueba la disponibilidad del GPS e intenta recuperar el seguimiento de la ubicación. Durante una ruta puede mostrar la próxima maniobra si tiene acceso a las notificaciones de Organic Maps.

**Si solo aparece el botón de pantalla completa**, comprueba que Organic Maps esté instalado y que CarLight tenga permiso para mostrarse sobre otras aplicaciones. Si falla el centrado, revisa el servicio de accesibilidad de CarLight y la ubicación de Organic Maps.

### 📻 Radio FM Nativa Topway
- **Control directo vía AIDL:** Comunicación directa con el centro de comandos de fábrica Topway (`com.tw.service.xt` / `ITWCommandAidl`).
- **Sincronización en tiempo real:** Lectura de frecuencia y dial activo mediante monitoreo de eventos y logs nativos del SoC Spreadtrum (`LogcatRadioWatcher`), ofreciendo respuesta instantánea sin interferir con el chip de hardware FM.
- **Acceso rápido:** Cambio de emisora, búsqueda y visualización de presintonías P1-P6 directamente en el panel.

### 🎵 Música Bluetooth (A2DP / AVRCP)
- **Control de reproducción:** Anterior, Reproducir/Pausa, Siguiente integrados mediante sesión AVRCP nativa (`MediaBrowser` / `MediaController`).
- **Metadatos en vivo:** Título de pista y artista obtenidos vía broadcasts propietarios de Topway (`com.android.getelementattrrsp`, `com.tw.btmusic.info`).
- **Detección de estado:** Indicador visual de conexión de teléfono inteligente y apertura de la app BT con un toque.

### 🎨 Apariencia y animaciones

En **Ajustes → Apariencia** puedes elegir el tema, el fondo, el color de acento y la transparencia del vidrio. Las tarjetas tienen sombras suaves y el perfil de la ciudad se dibuja con menos contraste. El cajón de aplicaciones usa un degradado opaco para ocultar el contenido del inicio.

| Efectos visuales | Comportamiento |
|---|---|
| Mínimos | Conserva el movimiento del velocímetro y del dial de la radio. |
| Elegante | Añade respuesta al toque, giro del botón de recarga y transiciones en el viaje, música, emisoras, maniobras, aplicaciones y ajustes. |
| Completos | Añade la entrada escalonada de las tarjetas, el pulso del marco al centrar el mapa, el disco giratorio y el ecualizador animado. |

**Elegante** es el valor inicial si no hay una selección guardada. Las preferencias anteriores de Mínimos y Completos se conservan al actualizar. En Elegante y Completos, las barras de mantenimiento se llenan al crear el panel y se actualizan directamente durante el viaje.

### Reloj animado

El icono sigue la hora local y los límites de día y noche guardados en **Ajustes → Pantalla**, independientemente del tema o de las luces del vehículo. Con los horarios predeterminados, de 06:30 a 11:59 se ve el sol con una nube en movimiento, de 12:00 a 18:29 el sol con rayos giratorios y desde las 18:30 la luna con estrellas que titilan. La ilustración indica el momento del día y no consulta el clima.

El movimiento se activa con **Elegante** o **Completos** y se pausa al ocultar el panel o abrir el cajón de aplicaciones. **Mínimos** muestra el icono estático correspondiente a cada franja.

### 🚗 Conducción

Toca el velocímetro para alternar entre la velocidad GPS y la computadora de viaje. Esta muestra distancia, tiempo en movimiento, velocidad media y velocidad máxima. Mantén pulsada la tarjeta para reiniciar el viaje. En **Ajustes → Conducción** puedes configurar la alerta de velocidad.

### 🔧 Mi auto y mantenimiento

Toca **Mi auto → Mantenimiento** e ingresa el kilometraje actual del tablero. A partir de esa lectura, CarLight suma la distancia medida por GPS para estimar el odómetro. Puedes corregirlo manualmente. Los registros se guardan en la radio.

| Recordatorio | Configuración inicial | Datos que puedes editar |
|---|---|---|
| Aceite de motor | 5.000 km o 6 meses | Kilometraje del último cambio, duración en km y meses |
| Aceite de caja | 40.000 km | Kilometraje del último cambio, duración en km y meses |
| Banda de distribución | Pendiente de configurar | Kilometraje del último cambio y duración en km |
| Matriculación | Pendiente de elegir mes | Mes de vencimiento anual |

Estos valores son los que trae la aplicación. Ajusta los intervalos según el plan de mantenimiento de tu vehículo.

- **Para registrar un cambio anterior**, toca la fila e ingresa la lectura del tablero en ese momento y la duración. El próximo cambio se calcula sumando ambos valores. Editar los kilómetros conserva la fecha registrada.
- **Para registrar un cambio de hoy**, pulsa **Hecho**. Se guardan el kilometraje y la fecha actuales y se mantiene el intervalo configurado.
- En los aceites se aplica el primer límite que se alcance. Introduce `0` en km o meses para desactivar ese límite. Al menos uno debe quedar activo.

#### Avisos en el inicio y notificaciones

La tarjeta muestra **hasta tres recordatorios** con icono, valor restante y barra de progreso. Primero aparecen los vencidos, después los próximos y finalmente los que están al día. Los empates se ordenan por la proporción del intervalo consumida. La banda participa en esta selección una vez configurada.

El aviso ámbar se activa cuando quedan **500 km o el 10 % del intervalo**, lo que ocurra primero. Por fecha, el aviso comienza a los 15 días restantes para los aceites y a los 45 días para la matriculación. Los vencidos se muestran en rojo.

La **banda de distribución** también genera una notificación de Android al acercarse al límite y otra al alcanzarlo, aunque no aparezca entre los tres recordatorios del inicio. Toca la notificación para abrir Mi auto.

Por ejemplo, si cambiaste la banda a los **100.000 km** y registraste una duración de **50.000 km**, el aviso preventivo comienza a los **145.000 km** y el cambio vence a los **150.000 km**.

### ⛽ Mi auto y gasolina

Registra las cargas en galones e indica cuándo llenaste el tanque. Con dos cargas completas, CarLight calcula el rendimiento en km/galón. La pantalla también muestra autonomía estimada, costo por kilómetro y gasto del mes.

### 🌓 Modo Día / Noche y Control de Brillo
- Modos: Automático (por horario o aprendizaje de sensor de luces), Día y Noche.
- Ajuste y persistencia directa de brillo en `Settings.System.SCREEN_BRIGHTNESS`.
- Asistente de aprendizaje de señal de faros del auto mediante `TWUtil` (rango amplio de IDs MCU Topway).

### 🛡️ Tolerancia a Fallos y Convivencia con el Sistema
- **Integración con Marcha Atrás:** Detección instantánea de la cámara de retroceso (`ReverseActivity` y `onReverseStatus`) ocultando el panel para priorizar la maniobra.
- **Control de Volumen:** Efecto peek traslúcido y deshabilitación táctil temporal mientras el diálogo de volumen del MCU está activo.
- **Auto-recuperación (A11ySelfHeal):** Monitorea y restaura los servicios de accesibilidad si el administrador de tareas agresivo de Topway mata procesos en segundo plano.

---

## Rendimiento

La aplicación usa vistas nativas de Android y ViewBinding. El fondo se genera en segundo plano y se reutiliza para el efecto de vidrio. El presupuesto de memoria del proyecto es de 40 MB PSS.

## 🛠️ Tecnologías y Requisitos

| Componente | Requisito / Detalle |
|---|---|
| **Lenguaje** | Kotlin 2.1.20 |
| **Android SDK** | `compileSdk 36`, `minSdk 27` (Android 8.1 Oreo), `targetSdk 27` |
| **Plataforma Hardware** | Topway TS7 (Allwinner / Spreadtrum SC7731E / Cortex-A7) |
| **Arquitectura NDK** | `armeabi-v7a` exclusivamente |
| **Compilación** | Gradle 9.3.1, Android Gradle Plugin 8.12.0, JDK 17 |
| **Optimizador** | R8 (Minificación y encogimiento de recursos activado) |

---

## 🚀 Compilación e Instalación

### 1. Compilar el APK

```bash
# Compilar versión Debug
./gradlew assembleDebug

# Compilar versión Release optimizada con R8 (firmada con debug key para fácil instalación)
./gradlew assembleRelease
# Salida: app/build/outputs/apk/release/app-release.apk
```

### 2. Instalar o actualizar por ADB

Para Wi-Fi, usa la dirección que aparece en la radio. La IP del ejemplo puede cambiar. Si usas USB, ejecuta `adb devices -l` y asigna a `RADIO` el número de serie de la radio en lugar de la dirección IP.

```bash
RADIO="192.168.110.216:5555"
adb connect "$RADIO"
adb devices -l
```

Comprueba que el dispositivo seleccionado sea la radio, especialmente si también tienes un emulador abierto. Ejecuta los siguientes comandos en la misma terminal.

```bash
adb -s "$RADIO" shell getprop ro.product.model
adb -s "$RADIO" install -r app/build/outputs/apk/release/app-release.apk
adb -s "$RADIO" shell am start -n com.carlight.launcher/.ui.HomeActivity
```

La opción `-r` actualiza la aplicación conservando los datos si la firma es compatible. Si Android indica un conflicto de firma, comprueba la clave de la instalación anterior antes de desinstalar. Desinstalar borra los registros locales.

### 3. Configurar permisos

Activa **CarLight** en **Ajustes de Android → Accesibilidad** para detectar la aplicación en primer plano y pulsar «Mi ubicación». Hazlo desde el menú para conservar los demás servicios de accesibilidad activos.

```bash
# Panel flotante sobre Organic Maps
adb -s "$RADIO" shell appops set com.carlight.launcher SYSTEM_ALERT_WINDOW allow

# Velocímetro, distancia de viaje y odómetro estimado
adb -s "$RADIO" shell pm grant com.carlight.launcher android.permission.ACCESS_FINE_LOCATION

# Control del brillo de la radio
adb -s "$RADIO" shell appops set com.carlight.launcher WRITE_SETTINGS allow

# Frecuencia FM y detección del modo de ubicación de Organic Maps al arrancar
adb -s "$RADIO" shell pm grant com.carlight.launcher android.permission.READ_LOGS

# Próxima maniobra de Organic Maps
adb -s "$RADIO" shell cmd notification allow_listener com.carlight.launcher/com.carlight.launcher.nav.NavNotificationListener
```

### 4. Establecer como launcher predeterminado (opcional)

```bash
# Fijar CarLight Launcher como pantalla de inicio
adb -s "$RADIO" shell cmd package set-home-activity com.carlight.launcher/.ui.HomeActivity

# (Opcional) Si deseas volver al launcher de fábrica en cualquier momento:
# adb -s "$RADIO" shell cmd package set-home-activity com.dofun.variety/com.dofun.overseasvariety.Launcher
```

---

## 📁 Estructura del Código

```text
app/src/main/
├── aidl/com/tw/service/xt/aidl/   # Interfaces AIDL clonadas de Topway (ITWCommandAidl, callbacks)
├── java/com/carlight/launcher/
│   ├── apps/                      # Repositorio de aplicaciones, caché e IconPack dinámico
│   ├── calls/                     # Monitor de llamadas HFP y overlay para telefonía
│   ├── car/                       # CarData y avisos de banda de distribución (BeltNotification)
│   ├── drive/                     # TripComputer y cálculo de métricas de viaje
│   ├── gps/                       # Sincronización GPS y automatización de centrado en mapa
│   ├── media/                     # Clientes de audio Bluetooth A2DP/AVRCP
│   ├── nav/                       # Interacción con Organic Maps y listener de maniobras
│   ├── night/                     # Controlador día/noche y detector de señal de faros
│   ├── overlay/                   # Ventana flotante, TouchRegion, ForegroundWatcher y A11y
│   ├── prefs/                     # Preferencias y persistencia SharedPreferences
│   ├── radio/                     # Fuentes de radio FM Topway y visor de logcat
│   ├── speed/                     # Proveedor de velocidad por satélite
│   ├── topway/                    # Clientes de comandos Topway AIDL
│   └── ui/                        # HomeActivity, SettingsActivity, Dashboard, Motion y efectos visuales
└── res/                           # Diseños XML optimizados, paletas día/noche y drawables vectoriales
```

---

## 👨‍💻 Autor y Créditos

Proyecto implementado por:
- **KencrigDev** - *Ingeniería inversa, desarrollo del launcher y optimizaciones de bajo nivel para Topway TS7.*
- GitHub: [@kencrisg](https://github.com/kencrisg)

---

## 📄 Licencia

Este proyecto se distribuye bajo fines de desarrollo personal y optimización de dispositivos automotrices de recursos limitados. Consulta el repositorio para más detalles sobre términos y licencias.
