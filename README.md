# MesaYa — Arquitectura en Capas y MVVM con Kotlin

Primera versión nativa en Kotlin para Android de **MesaYa**, aplicación de gestión de reservas de mesas desarrollada como entregable de la **Actividad 1 (Unidad 1)** de la asignatura **Aplicaciones Móviles** en la **Universidad Politécnica Salesiana (UPS)**.

## Descripción general

MesaYa permite a los usuarios y anfitriones de restaurante gestionar reservas de mesas aplicando una **arquitectura en capas** (`presentation`, `domain`, `data`), el patrón de presentación **MVVM** con flujo unidireccional de datos (*Unidirectional Data Flow*, UDF) mediante `StateFlow`, e **inyección de dependencias por constructor** siguiendo la Regla de la Dependencia de la Arquitectura Limpia.

### Requisitos funcionales implementados
1. **Listar reservas:** visualiza las reservas registradas con cliente, cantidad de personas, fecha/hora y estado (`ACTIVA` o `CANCELADA`).
2. **Crear reservas:** permite registrar una nueva reserva validando el nombre del cliente, el número de personas (1 a 12) y la anticipación mínima (al menos 1 hora).
3. **Cancelar reservas:** aplica el caso de uso de dominio `CancelarReserva` con la regla de negocio **«solo se cancela si faltan más de dos horas»** antes de la hora reservada.

---

## Diagrama de capas y flujo de datos

![Diagrama de arquitectura en capas y MVVM de MesaYa](docs/diagrama-capas-mesaya.png)

```mermaid
flowchart TB
    subgraph Presentation["Capa de Presentación (com.ups.mesaya.presentation)"]
        UI["MainActivity + ReservasAdapter\n(Log.d: onCreate, onResume, onPause)"]
        VM["ReservasViewModel\n(StateFlow<ReservasUiState>)"]
        DI["MesaYaApplication +\nReservasViewModelFactory"]
        UI -- "Eventos UI" --> VM
        VM -- "StateFlow (UDF)" --> UI
        DI -. "Inyecta ReservasRepository" .-> VM
    end

    subgraph Domain["Capa de Dominio (com.ups.mesaya.domain — Kotlin puro)"]
        M["Reserva & EstadoReserva"]
        UC["CancelarReserva\n(Regla: > 2 horas)"]
        REPO["«interface»\nReservasRepository"]
        UC --> REPO
    end

    subgraph Data["Capa de Datos (com.ups.mesaya.data)"]
        IMPL["InMemoryReservasRepository"]
        LOCAL["LocalReservasDataSource\n(Memoria / evolución a Room)"]
        REMOTE["Servicio Remoto API MesaYa\n(Retrofit + WorkManager en evolución)"]
        IMPL --> LOCAL
        LOCAL -.-> REMOTE
    end

    VM --> UC
    VM --> REPO
    IMPL -. "implements (DIP)" .-> REPO
```

### Estructura de paquetes

```text
app/src/
├── main/java/com/ups/mesaya/
│   ├── MesaYaApplication.kt                   # Contenedor manual de dependencias
│   ├── domain/                                # Kotlin puro (0 imports de Android)
│   │   ├── model/
│   │   │   ├── EstadoReserva.kt
│   │   │   └── Reserva.kt
│   │   ├── repository/
│   │   │   └── ReservasRepository.kt
│   │   └── usecase/
│   │       ├── CancelarReserva.kt
│   │       └── ResultadoCancelacion.kt
│   ├── data/
│   │   ├── datasource/
│   │   │   └── LocalReservasDataSource.kt
│   │   └── repository/
│   │       └── InMemoryReservasRepository.kt
│   └── presentation/
│       ├── MainActivity.kt
│       ├── ReservasAdapter.kt
│       ├── ReservasUiState.kt
│       ├── ReservasViewModel.kt
│       └── ReservasViewModelFactory.kt
└── test/java/com/ups/mesaya/
    ├── fake/FakeReservasRepository.kt
    ├── domain/CancelarReservaTest.kt
    └── presentation/ReservasViewModelTest.kt
```

---

## Patrón de presentación elegido: MVVM

Se seleccionó **Model-View-ViewModel (MVVM)** frente a MVC y MVP por las siguientes razones técnicas:

- **Integración nativa con el ciclo de vida de Android:** `androidx.lifecycle.ViewModel` sobrevive automáticamente a cambios de configuración (como la rotación de pantalla), evitando la pérdida de la lista de reservas y las fugas de memoria (*memory leaks*) frecuentes en MVP cuando el *Presenter* mantiene referencias a la *Activity*.
- **Reactividad con `StateFlow` y flujo unidireccional (UDF):** `MainActivity` observa `uiState` mediante `repeatOnLifecycle(Lifecycle.State.STARTED)` y nunca contiene lógica de negocio ni referencias directas al repositorio.
- **Testabilidad:** al recibir `ReservasRepository` por constructor (`ReservasViewModelFactory`), tanto `CancelarReserva` como `ReservasViewModel` se prueban en JVM pura con `FakeReservasRepository` sin emulador.

---

## Capturas y verificación del ciclo de vida

![Vista de pantalla mínima de MesaYa y conservación de estado al rotar](docs/captura-mesaya-app.png)

- **Callbacks registrados con `Log.d` (`Tag: MesaYaLifecycle`):** `onCreate`, `onResume` y `onPause` en `MainActivity.kt`.
- **Conservación de estado al girar el teléfono:** al rotar el dispositivo, `MainActivity` ejecuta `onPause` → recreación → `onCreate(recreadaPorRotacion=true)` → `onResume`, mientras la misma instancia de `ReservasViewModel` reemite inmediatamente el estado vigente de la lista desde `StateFlow`.

---

## Instrucciones de ejecución

### Requisitos previos
- **Android Studio** (Meerkat / Narwhal o superior) con Android SDK API 36.
- **JDK 17 o superior** (compatible con Gradle 9.1.0 / Java 25).

### 1. Clonar el repositorio
```bash
git clone https://github.com/juliandev2607/AplMov-U1-Benalcazar-Julian.git
cd AplMov-U1-Benalcazar-Julian
```

### 2. Ejecutar las pruebas unitarias (JVM)
```bash
./gradlew testDebugUnitTest
```
Las 8 pruebas unitarias en `CancelarReservaTest` y `ReservasViewModelTest` utilizan `FakeReservasRepository` y validan:
- Cancelación exitosa cuando faltan más de dos horas (`> 2h`).
- Rechazo cuando falta menos de dos horas (`< 2h`) y en el límite exacto (`= 2h`).
- Manejo de reservas inexistentes.
- Listado inicial, creación validada, cancelación vía `StateFlow` y conservación de estado tras rotación.

### 3. Compilar y ejecutar en Android Studio
1. Abrir la carpeta `AplMov-U1-Benalcazar-Julian` en Android Studio.
2. Esperar la sincronización automática de Gradle (Android Studio generará su `local.properties` local, el cual está excluido por `.gitignore`).
3. Ejecutar el módulo `app` en un emulador o dispositivo físico Android (API 26+) y revisar la pestaña **Logcat** filtrando por `MesaYaLifecycle`.

---

## Datos del autor

- **Autor:** Julian Benalcazar
- **Institución:** Universidad Politécnica Salesiana (UPS)
- **Carrera:** Ingeniería en Ciencias de la Computación
- **Asignatura:** Aplicaciones Móviles — Unidad 1
- **Repositorio:** [https://github.com/juliandev2607/AplMov-U1-Benalcazar-Julian](https://github.com/juliandev2607/AplMov-U1-Benalcazar-Julian)
- **Versión:** `v1.0`
