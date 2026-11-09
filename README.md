# Bistrio

Aplicación móvil multiplataforma (Android e iOS) para la gestión de atención al cliente de cafés bistró: menú, pedidos con pago por QR, comandas, ventas y apertura y cierre de caja.

- **Stack:** Kotlin Multiplatform y Compose Multiplatform; casi todo el código vive en `shared`.
- **Paquete (Android) y bundle ID (iOS):** `com.bistrio.app`.

## Estructura

```
androidApp/   Aplicación Android (Application, Activity, manifiesto)
iosApp/       Proyecto de Xcode que consume el framework Shared
shared/       Código compartido: commonMain, androidMain, iosMain y pruebas
config/       Configuración de Detekt (se activa en HU-04)
gradle/       Catálogo de versiones (libs.versions.toml) y wrapper
```

## Requisitos

- Android Studio (última estable) con JDK 17 o superior.
- Mac con Xcode para compilar iOS (al menos una vez por semana).

## Compilar y ejecutar

**Android** (Windows o Mac):

```
./gradlew :androidApp:assembleDebug
```

O ejecutar la configuración `androidApp` desde Android Studio.

**iOS** (solo en la Mac): abrir `iosApp/iosApp.xcodeproj` en Xcode, elegir un simulador y ejecutar. La fase de compilación de Xcode llama a `./gradlew :shared:embedAndSignAppleFrameworkForXcode`.

**Pruebas de `commonTest`:**

```
./gradlew :shared:allTests
```

## Archivos que nunca se versionan

`google-services.json`, `GoogleService-Info.plist`, `local.properties`, claves (`*.jks`, `*.keystore`, `*.p8`) y la clave de Localise (`LOCO_API_KEY`, en `~/.gradle/gradle.properties`). Guarda una copia de respaldo de los archivos de Firebase fuera del repositorio.

## Ramas y commits

- `main` es la rama protegida: solo recibe cambios ya revisados.
- Cada historia se trabaja en su propia rama: `feature/hu-XX-descripcion-corta`.
- Mensajes de commit con prefijo e identificador de la historia:
  - `feat(HU-26): alta de productos del menú`
  - `fix(HU-47): número correlativo repetido`
  - `chore(HU-01): proyecto base`
  - `docs: convenciones de capas`
  - `test(HU-66): cálculo de cambio en efectivo`
  - `refactor: …`
