# 📝 FabiTodo — Gestor de Tareas Inteligente, Moderno y Multilingüe

**FabiToDo** (v2.2.2) es un organizador de tareas para Android, construido con **Jetpack Compose**, **Material 3 (Material You)** y una arquitectura reactiva orientada al rendimiento.

Repositorio oficial: [https://github.com/Fabi-Apps/FabiToDo](https://github.com/Fabi-Apps/FabiToDo)

La aplicación equilibra privacidad (funcionamiento local-first con persistencia en **Room Database** y copias de seguridad automáticas en carpeta local) con sincronización en la nube (**Firebase Auth & Firestore** y acceso con Google Credentials Manager). Además, integra un asistente semántico potenciado por **Gemini AI**.

---

## Características Principales

### 1. Localización y Soporte Multilingüe Completo
FabiToDo incluye traducciones nativas para **16 idiomas**:
* **Inglés** (predeterminado)
* **Español** (`es`)
* **Árabe** (`ar`, con soporte RTL)
* **Catalán** (`ca`)
* **Alemán** (`de`)
* **Euskera** (`eu`)
* **Francés** (`fr`)
* **Gallego** (`gl`)
* **Italiano** (`it`)
* **Japonés** (`ja`)
* **Neerlandés** (`nl`)
* **Polaco** (`pl`)
* **Portugués** (`pt`)
* **Ruso** (`ru`)
* **Turco** (`tr`)
* **Chino simplificado** (`zh`)

### 2. Inteligencia Artificial (Gemini AI Companion)
* **Autocategorización** de tareas según su contenido.
* **Sugerencia de prioridades** a partir de la urgencia y la fecha de vencimiento.
* **Generación de subtareas** paso a paso desde una sola descripción.

### 3. Seguridad, Autenticación y Copias de Seguridad
* **Inicio de sesión flexible:** acceso con Google (Credentials Manager API) o uso completo en modo local.
* **Sincronización en la nube:** respaldo continuo con **Firestore** cuando se vincula una cuenta.
* **Copias locales manuales y automáticas:** exportación e importación con cifrado opcional por contraseña, además de respaldos periódicos automáticos (diarios o semanales) en una carpeta local elegida por el usuario, conservando las 5 copias más recientes.
* **Endurecimiento del manifiesto:** bloqueo explícito de tráfico sin cifrar (`android:usesCleartextTraffic="false"`).

### 4. Recordatorios Exactos y Papelera Inteligente
* Programación exacta de alertas con `AlarmManager` y el permiso `SCHEDULE_EXACT_ALARM`.
* Reprogramación automática tras reinicio del dispositivo (`BOOT_COMPLETED`).
* Papelera con retención configurable (por ejemplo, 30 días) para restaurar tareas eliminadas por accidente.

---

## 🎨 Especificaciones Visuales y de Diseño (Material 3)

* **Tema Visual "Cosmic Slate":** Colores oscuros profundos combinados con tonalidades modernas que reducen la fatiga visual.
* **Espaciado y Grid Estricto:** Diseño adaptativo basado plenamente en la cuadrícula de **8dp** de Material Design 3, ofreciendo un lienzo limpio, espacioso y sumamente escaneable.
* **Dinámico y Personalizado:** Soporte nativo para la recolección de colores dinámicos del sistema (Material You en Android 12+), complementado con una paleta de acentos estéticos seleccionables a mano.
* **Micro-interacciones Gratificantes:** Transiciones suaves de entrada y salida, retroalimentación táctil refinada, ripple effects nativos y estados interactivos accesibles con objetivos táctiles mínimos de **48dp x 48dp**.

---

## 🏗️ Navegación por la Carpeta de Pruebas (`app/src/test/`)

¿Qué es este directorio? Aquí reside la suite de pruebas automatizadas del proyecto. FabiTodo utiliza un entorno ágil de simulación que permite correr pruebas robustas de sistema en tu ordenador local sin necesidad de arrancar un emulador Android físico lento o conectar un dispositivo real.

La suite incluye los siguientes archivos clave en `app/src/test/java/com/fabian/todolist/`:

1.  **`ExampleRobolectricTest.kt`** (CUJ Testing):
    *   Utiliza **Robolectric** para recrear el entorno de ejecución del SDK de Android 14+ (API 36) directamente sobre la Máquina Virtual de Java (JVM).
    *   Verifica la lectura correcta de recursos del sistema (`strings.xml`, `R.string.app_name`).
    *   Simula la inicialización asíncrona de los servicios de Firebase (`FirebaseApp`).
    *   Prueba el lanzamiento controlado de la pantalla de inicio para confirmar que no ocurran crasheos o problemas de dependencias en el arranque (`launch main activity`).

2.  **`GreetingScreenshotTest.kt`** (Pruebas de Regresión Visual):
    *   Combina el framework **Roborazzi** con el motor nativo de renderizado gráfico de Robolectric (`@GraphicsMode(GraphicsMode.Mode.NATIVE)`).
    *   Dibuja composables específicos de manera idéntica a como se verían en la pantalla física de un dispositivo de gama alta (por ejemplo, un *Google Pixel 8*).
    *   Captura una imagen PNG del widget y la compara con la línea base almacenada en el repositorio (`src/test/screenshots/`), alertando de manera analítica en caso de que un cambio accidental de código rompa la apariencia, tipografía, bordes o padding diseñados.

### 🚀 Cómo Correr las Pruebas
*   **Ejecutar todas las pruebas unitarias y de arquitectura:**
    ```bash
    gradle :app:testDebugUnitTest
    ```
*   **Verificar que los elementos visuales sigan siendo perfectos:**
    ```bash
    gradle :app:verifyRoborazziDebug
    ```
*   **Volver a capturar las capturas base (si cambiaste el diseño intencionalmente):**
    ```bash
    gradle :app:recordRoborazziDebug
    ```

---

## ⚡ Optimización y Compilación (ProGuard)

### 🔒 Reglas de ProGuard Profesional (`app/proguard-rules.pro`)
El compilador utiliza reglas avanzadas de empaquetado para reducir el tamaño del APK e impedir la ingeniería inversa. Se ha configurado soporte preciso para:
*   Evitar la ofuscación de los modelos y entidades centrales del dominio (`Task`, `Subtask`).
*   Mantener íntegros los metadatos de Jetpack Compose Runtime e interactores de flujos.
*   Preservar las firmas asíncronas de base de datos **Room**, parsers reflexivos de **Moshi JSON**, drivers de la red interna de **Retrofit/OkHttp**, APIs de autenticación de **Firebase**, cargadores asíncronos de imágenes **Coil**, y despachadores asíncronos en segundo plano de **WorkManager**.

---

## 💻 Comandos Rápidos de Consola

Usa los siguientes comandos listos desde el directorio raíz de la app en la terminal:

| Acción | Comando | Ruta del APK resultante |
| :--- | :--- | :--- |
| **Compilar en modo de prueba (Debug)** | `gradle assembleDebug` | `/app/build/outputs/apk/debug/app-debug.apk` |
| **Pruebas de Código y Lint** | `gradle compileDebugKotlin` | Verifica sintaxis e importaciones en toda la app |
