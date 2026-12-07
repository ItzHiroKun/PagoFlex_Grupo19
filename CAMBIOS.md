# Cambios de esta entrega (login por roles)

## Cómo aplicarlos
1. Copia el contenido de esta carpeta sobre tu proyecto (mismas rutas; reemplaza cuando pregunte).
2. **Elimina** `app/src/main/java/.../ui/screen/RoleSelectorScreen.kt` (ya no se usa y permitía entrar sin contraseña).
3. Sync Gradle → `Build > Rebuild`. Corre los tests: `./gradlew testDebugUnitTest`.
4. Desinstala la app anterior del dispositivo/emulador (la BD pasa a versión 2) y ejecuta.
5. Genera de nuevo el APK firmado, reemplaza `entregables/app-release.apk` (y `app/release/`) y haz commit/push.

## Archivos nuevos
utils: `Roles`, `PasswordUtils`, `AuthValidator`
viewmodel: `AdminViewModel`
ui: `components/FormFields`, `screen/LoginScreen`, `RegistroScreen`, `RecuperarPasswordScreen`, `EditarPerfilScreen`, `HomeAdminScreen`
tests: `PasswordUtilsTest`, `AuthValidatorTest`, `AdminViewModelTest`

## Archivos modificados
`UsuarioEntity` (+passwordHash, salt) · `DatabaseSeeder` (rol 4, admin, claves hasheadas) · `PagoFlexDao` (+3 métodos) · `AppDatabase` (v2) · `SessionViewModel` (login/registro/recuperar/perfil; se eliminan `loginByRut` y `selectRole`) · `Screen` · `AppNavigation` · `PerfilScreen` (botón "Editar datos") · `FakePagoFlexDao`, `SessionViewModelTest`, `DatabaseSeederTest` · `README.md`
