# AppPagoFlex - Grupo 36

Aplicación móvil nativa en Kotlin y Jetpack Compose para recaudación y gestión de pagos, conectada a microservicios propios (Spring Boot) y a una API externa, con autenticación por roles, pruebas unitarias y APK firmado.

## 1. Nombre del proyecto
**AppPagoFlex_Grupo36**

## 2. Integrantes
* **Ignacio Andree Vera Sánchez** — <describir aporte>
* **<NOMBRE DEL SEGUNDO INTEGRANTE>** — <describir aporte>

## 3. Funcionalidades
* **Autenticación completa:** inicio de sesión con RUT o correo + contraseña, registro de usuarios, recuperación de contraseña y edición de perfil (datos y cambio de contraseña).
* **4 roles con privilegios diferenciados:**
  | Rol | Qué puede hacer |
  |---|---|
  | R-01 Usuario Final | Ver compromisos, pagar (simulado), comprobantes, % de cumplimiento, indicadores económicos |
  | R-02 Agente PagoFlex | Atender y resolver reportes de pago |
  | R-03 Ejecutivo Empresa Cliente | Registrar/anular compromisos y ver tasa de cobranza |
  | R-04 Administrador | Listar usuarios, asignar roles y eliminar cuentas |
* **Seguridad:** contraseñas guardadas con sal aleatoria y hash SHA-256 iterado (nunca en texto plano); mensaje genérico ante credenciales inválidas; el auto-registro solo crea Usuarios Finales (los roles con privilegios los asigna un Administrador); validación de RUT con Módulo 11 y ocultamiento parcial del RUT.
* **Formularios validados:** íconos y mensaje de error por campo; la lógica vive en `utils/AuthValidator` y los ViewModels, no en la UI.
* **Recursos nativos:** cámara (FileProvider) y galería para la foto de perfil.
* **Persistencia local:** Room (usuarios, roles, empresas, compromisos, pagos) y DataStore (modo oscuro).
* **Animaciones:** errores y confirmaciones animadas, color animado del botón de tema, `animateContentSize` en listas.
* **Calidad:** pruebas unitarias con JUnit, Kotest y MockK; cobertura medida con JaCoCo.

## 4. Cuentas de demostración
| Rol | Usuario (RUT o correo) | Contraseña |
|---|---|---|
| Usuario Final | `12.345.678-5` / `juan.perez@email.com` | `Usuario123` |
| Agente | `carlos.agente@pagoflex.cl` | `Agente123` |
| Ejecutivo | `ana.morales@electricas.cl` | `Ejecutivo123` |
| Administrador | `admin@pagoflex.cl` | `Admin1234` |

*(Solo para demostración/evaluación.)*

## 5. Endpoints
### Microservicio propio (Spring Boot)
* **Base URL:** `http://localhost:8080/` (túnel ADB: `adb reverse tcp:8080 tcp:8080`)
* `GET /api/compromisos` · `GET /api/compromisos/usuario/{rut}` · `POST /api/compromisos` · `PUT /api/compromisos/{id}/pagar` · `DELETE /api/compromisos/{id}`

### API externa (Mindicador.cl)
* **Base URL:** `https://mindicador.cl/` — `GET /api` (UF, dólar, euro, IPC, UTM)

## 6. Cómo ejecutar
1. Levantar primero los microservicios (carpeta `<RUTA_MICROSERVICIOS>`), puerto 8080.
2. Con dispositivo/emulador conectado: `adb reverse tcp:8080 tcp:8080`.
3. Abrir el proyecto en Android Studio, sincronizar Gradle y ejecutar (`minSdk 24`, JDK 11+).
4. Pruebas: `./gradlew testDebugUnitTest` · Cobertura: `./gradlew jacocoTestReport`.
5. Nota: al cambiar la versión de la base local (v2) se recrea la BD; si falla la instalación, desinstalar la app previa.

## 7. APK firmado
* APK: `entregables/app-release.apk`
* Keystore: `entregables/pagoflex_key.jks` (configuración de firma en `app/build.gradle.kts`)

## 8. Código fuente
* App móvil: este repositorio, carpeta `app/`.
* Microservicios: `<RUTA_O_URL_DEL_CODIGO_DE_MICROSERVICIOS>`

## 9. Evidencia de trabajo colaborativo
Historial de commits por persona en GitHub y tablero Trello: `<ENLACES>`.
