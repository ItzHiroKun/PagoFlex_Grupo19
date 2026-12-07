package com.example.apppagoflex_grupo36.viewmodel

import com.example.apppagoflex_grupo36.data.local.DatabaseSeeder
import com.example.apppagoflex_grupo36.utils.PasswordUtils
import com.example.apppagoflex_grupo36.utils.Roles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeDao: FakePagoFlexDao
    private lateinit var viewModel: SessionViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeDao = FakePagoFlexDao()
        viewModel = SessionViewModel(fakeDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialSessionState_isEmpty() {
        val state = viewModel.sessionState.value
        assertNull(state.usuarioActual)
        assertNull(state.rolActual)
        assertNull(state.empresaActual)
        assertFalse(state.isLoggedIn)
    }

    @Test
    fun testSelectUser_endUser_updatesSessionWithUserAndRole() = runTest {
        val user = DatabaseSeeder.usuariosInitial[0]
        viewModel.selectUser(user)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.sessionState.value
        assertEquals(user, state.usuarioActual)
        assertEquals(1, state.rolActual?.idRol)
        assertNull(state.empresaActual)
        assertTrue(state.isLoggedIn)
    }

    @Test
    fun testSelectUser_executive_updatesSessionWithCompany() = runTest {
        val user = DatabaseSeeder.usuariosInitial[3]
        viewModel.selectUser(user)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.sessionState.value
        assertEquals(3, state.rolActual?.idRol)
        assertEquals(1L, state.empresaActual?.idEmpresa)
        assertTrue(state.isLoggedIn)
    }

    // ------------------------------------------------------------ login

    @Test
    fun login_porRutConClaveCorrecta_abreSesion() = runTest {
        val r = viewModel.login("12.345.678-5", DatabaseSeeder.CLAVE_DEMO_USUARIO)
        assertEquals(AuthResultado.Exito, r)
        assertEquals("Juan Pérez", viewModel.sessionState.value.usuarioActual?.nombreUsuario)
        assertTrue(viewModel.sessionState.value.isLoggedIn)
    }

    @Test
    fun login_porCorreoSinImportarMayusculas_abreSesion() = runTest {
        val r = viewModel.login("  CARLOS.AGENTE@pagoflex.cl ", DatabaseSeeder.CLAVE_DEMO_AGENTE)
        assertEquals(AuthResultado.Exito, r)
        assertEquals(Roles.AGENTE, viewModel.sessionState.value.rolActual?.idRol)
    }

    @Test
    fun login_cadaRolEntraConSuPropioPerfil() = runTest {
        val casos = listOf(
            "12.345.678-5" to (DatabaseSeeder.CLAVE_DEMO_USUARIO to Roles.USUARIO_FINAL),
            "carlos.agente@pagoflex.cl" to (DatabaseSeeder.CLAVE_DEMO_AGENTE to Roles.AGENTE),
            "ana.morales@electricas.cl" to (DatabaseSeeder.CLAVE_DEMO_EJECUTIVO to Roles.EJECUTIVO),
            "admin@pagoflex.cl" to (DatabaseSeeder.CLAVE_DEMO_ADMIN to Roles.ADMINISTRADOR)
        )
        for ((id, par) in casos) {
            viewModel.logout()
            assertEquals(AuthResultado.Exito, viewModel.login(id, par.first))
            assertEquals(par.second, viewModel.sessionState.value.rolActual?.idRol)
        }
    }

    @Test
    fun login_claveIncorrecta_retornaErrorYNoAbreSesion() = runTest {
        val r = viewModel.login("12.345.678-5", "ClaveMala123")
        assertTrue(r is AuthResultado.Error)
        assertFalse(viewModel.sessionState.value.isLoggedIn)
    }

    @Test
    fun login_usuarioInexistente_mismoMensajeQueClaveIncorrecta() = runTest {
        val inexistente = viewModel.login("noexiste@mail.cl", "Clave1234") as AuthResultado.Error
        val claveMala = viewModel.login("12.345.678-5", "ClaveMala123") as AuthResultado.Error
        assertEquals(claveMala.mensaje, inexistente.mensaje)
    }

    @Test
    fun login_camposInvalidosOVacios_retornaError() = runTest {
        assertTrue(viewModel.login("", "Clave1234") is AuthResultado.Error)
        assertTrue(viewModel.login("12.345.678-9", "Clave1234") is AuthResultado.Error)
        assertTrue(viewModel.login("12.345.678-5", "") is AuthResultado.Error)
    }

    @Test
    fun login_cuentaSinClaveGuardada_noPermiteEntrar() = runTest {
        val sinClave = DatabaseSeeder.usuariosInitial[0].copy(passwordHash = "", salt = "")
        fakeDao.updateUsuario(sinClave)
        assertTrue(viewModel.login("12.345.678-5", "") is AuthResultado.Error)
        assertTrue(viewModel.login("12.345.678-5", "Clave1234") is AuthResultado.Error)
    }

    // --------------------------------------------------------- registro

    @Test
    fun registrarUsuario_datosValidos_creaUsuarioFinalConClaveHasheada() = runTest {
        val r = viewModel.registrarUsuario("Pedro Soto", "17.654.321-3", "Pedro@Mail.cl", "Clave1234", "Clave1234")
        assertEquals(AuthResultado.Exito, r)

        val creado = fakeDao.getUsuarioByCorreo("pedro@mail.cl")
        assertNotNull(creado)
        assertEquals(Roles.USUARIO_FINAL, creado!!.idRol)
        assertNotEquals("Clave1234", creado.passwordHash)
        assertTrue(PasswordUtils.verificar("Clave1234", creado.salt, creado.passwordHash))
    }

    @Test
    fun registrarUsuario_rutRepetido_retornaError() = runTest {
        val r = viewModel.registrarUsuario("Otro Juan", "12.345.678-5", "otro@mail.cl", "Clave1234", "Clave1234")
        assertTrue(r is AuthResultado.Error)
    }

    @Test
    fun registrarUsuario_correoRepetido_retornaError() = runTest {
        val r = viewModel.registrarUsuario("Otro Juan", "17.654.321-3", "juan.perez@email.com", "Clave1234", "Clave1234")
        assertTrue(r is AuthResultado.Error)
        assertNull(fakeDao.getUsuarioByRut("17.654.321-3"))
    }

    @Test
    fun registrarUsuario_claveDebilOConfirmacionDistinta_retornaError() = runTest {
        assertTrue(viewModel.registrarUsuario("Pedro Soto", "17.654.321-3", "p@mail.cl", "123", "123") is AuthResultado.Error)
        assertTrue(viewModel.registrarUsuario("Pedro Soto", "17.654.321-3", "p@mail.cl", "Clave1234", "Clave9999") is AuthResultado.Error)
    }

    @Test
    fun registrarUsuario_luegoPuedeIniciarSesion() = runTest {
        viewModel.registrarUsuario("Pedro Soto", "17.654.321-3", "pedro@mail.cl", "Clave1234", "Clave1234")
        assertEquals(AuthResultado.Exito, viewModel.login("pedro@mail.cl", "Clave1234"))
    }

    // ------------------------------------------------------- recuperar

    @Test
    fun recuperarPassword_datosCoinciden_cambiaClave() = runTest {
        val r = viewModel.recuperarPassword("12.345.678-5", "JUAN.PEREZ@email.com", "NuevaClave9", "NuevaClave9")
        assertEquals(AuthResultado.Exito, r)
        assertTrue(viewModel.login("12.345.678-5", DatabaseSeeder.CLAVE_DEMO_USUARIO) is AuthResultado.Error)
        assertEquals(AuthResultado.Exito, viewModel.login("12.345.678-5", "NuevaClave9"))
    }

    @Test
    fun recuperarPassword_correoNoCoincide_retornaError() = runTest {
        val r = viewModel.recuperarPassword("12.345.678-5", "otro@mail.cl", "NuevaClave9", "NuevaClave9")
        assertTrue(r is AuthResultado.Error)
    }

    @Test
    fun recuperarPassword_claveInvalida_retornaError() = runTest {
        val r = viewModel.recuperarPassword("12.345.678-5", "juan.perez@email.com", "corta", "corta")
        assertTrue(r is AuthResultado.Error)
    }

    // ---------------------------------------------------------- perfil

    @Test
    fun actualizarPerfil_sinSesion_retornaError() = runTest {
        assertTrue(viewModel.actualizarPerfil("Nombre Nuevo", "nuevo@mail.cl") is AuthResultado.Error)
    }

    @Test
    fun actualizarPerfil_datosValidos_actualizaBdYSesion() = runTest {
        viewModel.login("12.345.678-5", DatabaseSeeder.CLAVE_DEMO_USUARIO)
        val r = viewModel.actualizarPerfil("Juan P. Pérez", "Juan.Nuevo@mail.cl")
        assertEquals(AuthResultado.Exito, r)
        assertEquals("Juan P. Pérez", viewModel.sessionState.value.usuarioActual?.nombreUsuario)
        assertEquals("juan.nuevo@mail.cl", fakeDao.getUsuarioById(1)?.correo)
    }

    @Test
    fun actualizarPerfil_correoDeOtraCuenta_retornaError() = runTest {
        viewModel.login("12.345.678-5", DatabaseSeeder.CLAVE_DEMO_USUARIO)
        val r = viewModel.actualizarPerfil("Juan Pérez", "maria.gonzalez@email.com")
        assertTrue(r is AuthResultado.Error)
    }

    @Test
    fun cambiarPassword_claveActualIncorrecta_retornaError() = runTest {
        viewModel.login("12.345.678-5", DatabaseSeeder.CLAVE_DEMO_USUARIO)
        assertTrue(viewModel.cambiarPassword("MalaClave1", "NuevaClave9", "NuevaClave9") is AuthResultado.Error)
    }

    @Test
    fun cambiarPassword_datosValidos_permiteLoginConLaNueva() = runTest {
        viewModel.login("12.345.678-5", DatabaseSeeder.CLAVE_DEMO_USUARIO)
        assertEquals(
            AuthResultado.Exito,
            viewModel.cambiarPassword(DatabaseSeeder.CLAVE_DEMO_USUARIO, "NuevaClave9", "NuevaClave9")
        )
        viewModel.logout()
        assertEquals(AuthResultado.Exito, viewModel.login("12.345.678-5", "NuevaClave9"))
    }

    @Test
    fun testLogout_clearsSession() = runTest {
        viewModel.login("12.345.678-5", DatabaseSeeder.CLAVE_DEMO_USUARIO)
        assertTrue(viewModel.sessionState.value.isLoggedIn)

        viewModel.logout()

        val state = viewModel.sessionState.value
        assertNull(state.usuarioActual)
        assertNull(state.rolActual)
        assertFalse(state.isLoggedIn)
    }
}
