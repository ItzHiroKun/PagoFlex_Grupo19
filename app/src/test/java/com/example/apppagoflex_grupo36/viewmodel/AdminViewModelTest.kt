package com.example.apppagoflex_grupo36.viewmodel

import com.example.apppagoflex_grupo36.data.local.DatabaseSeeder
import com.example.apppagoflex_grupo36.utils.Roles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeDao: FakePagoFlexDao
    private lateinit var viewModel: AdminViewModel

    private val admin = DatabaseSeeder.usuariosInitial.first { it.idRol == Roles.ADMINISTRADOR }
    private val juan = DatabaseSeeder.usuariosInitial[0]

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeDao = FakePagoFlexDao()
        viewModel = AdminViewModel(fakeDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cambiarRol_aAgente_actualizaElUsuario() = runTest {
        viewModel.cambiarRol(juan, Roles.AGENTE, admin.idUsuario)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(Roles.AGENTE, fakeDao.getUsuarioById(juan.idUsuario)?.idRol)
    }

    @Test
    fun cambiarRol_aEjecutivo_asignaEmpresa() = runTest {
        viewModel.cambiarRol(juan, Roles.EJECUTIVO, admin.idUsuario)
        testDispatcher.scheduler.advanceUntilIdle()

        val actualizado = fakeDao.getUsuarioById(juan.idUsuario)
        assertEquals(Roles.EJECUTIVO, actualizado?.idRol)
        assertNotNull(actualizado?.idEmpresa)
    }

    @Test
    fun cambiarRol_propiaCuenta_noPermitido() = runTest {
        viewModel.cambiarRol(admin, Roles.USUARIO_FINAL, admin.idUsuario)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(Roles.ADMINISTRADOR, fakeDao.getUsuarioById(admin.idUsuario)?.idRol)
    }

    @Test
    fun eliminarUsuario_otraCuenta_loElimina() = runTest {
        viewModel.eliminarUsuario(juan, admin.idUsuario)
        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(fakeDao.getUsuarioById(juan.idUsuario))
    }

    @Test
    fun eliminarUsuario_propiaCuenta_noPermitido() = runTest {
        viewModel.eliminarUsuario(admin, admin.idUsuario)
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(fakeDao.getUsuarioById(admin.idUsuario))
    }

    @Test
    fun eliminarUsuario_ultimoAdministrador_noPermitido() = runTest {
        // Quien ejecuta la acción es otro id, pero sigue siendo el único admin.
        viewModel.eliminarUsuario(admin, idAdminActual = 999L)
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(fakeDao.getUsuarioById(admin.idUsuario))
    }
}
