package com.example.apppagoflex_grupo36.data.local

import com.example.apppagoflex_grupo36.data.local.dao.PagoFlexDao
import com.example.apppagoflex_grupo36.data.local.entity.CompromisoEntity
import com.example.apppagoflex_grupo36.data.local.entity.EmpresaClienteEntity
import com.example.apppagoflex_grupo36.data.local.entity.PagoEntity
import com.example.apppagoflex_grupo36.data.local.entity.RolEntity
import com.example.apppagoflex_grupo36.data.local.entity.UsuarioEntity
import com.example.apppagoflex_grupo36.utils.PasswordUtils

object DatabaseSeeder {

    /** Contraseñas de las cuentas de demostración (solo para la defensa/pruebas). */
    const val CLAVE_DEMO_USUARIO = "Usuario123"
    const val CLAVE_DEMO_AGENTE = "Agente123"
    const val CLAVE_DEMO_EJECUTIVO = "Ejecutivo123"
    const val CLAVE_DEMO_ADMIN = "Admin1234"

    val rolesInitial = listOf(
        RolEntity(idRol = 1, nombreRol = "R-01 Usuario Final"),
        RolEntity(idRol = 2, nombreRol = "R-02 Agente PagoFlex"),
        RolEntity(idRol = 3, nombreRol = "R-03 Ejecutivo Empresa Cliente"),
        RolEntity(idRol = 4, nombreRol = "R-04 Administrador")
    )

    val empresasInitial = listOf(
        EmpresaClienteEntity(idEmpresa = 1, rutEmpresa = "76.082.121-7", razonSocial = "Servicios Eléctricos S.A."),
        EmpresaClienteEntity(idEmpresa = 2, rutEmpresa = "77.123.456-9", razonSocial = "Aguas Sanitarias del Sur"),
        EmpresaClienteEntity(idEmpresa = 3, rutEmpresa = "78.987.654-1", razonSocial = "Telecomunicaciones PagoFlex")
    )

    private fun usuarioDemo(
        id: Long, rut: String, nombre: String, idRol: Int, idEmpresa: Long?,
        correo: String, clave: String, salt: String
    ) = UsuarioEntity(
        idUsuario = id,
        rutUsuario = rut,
        nombreUsuario = nombre,
        idRol = idRol,
        idEmpresa = idEmpresa,
        correo = correo,
        passwordHash = PasswordUtils.hashear(clave, salt),
        salt = salt
    )

    val usuariosInitial = listOf(
        usuarioDemo(1, "12.345.678-5", "Juan Pérez", 1, null, "juan.perez@email.com", CLAVE_DEMO_USUARIO, "demo-salt-01"),
        usuarioDemo(2, "11.111.111-1", "María González", 1, null, "maria.gonzalez@email.com", CLAVE_DEMO_USUARIO, "demo-salt-02"),
        usuarioDemo(3, "15.234.567-4", "Carlos Silva", 2, null, "carlos.agente@pagoflex.cl", CLAVE_DEMO_AGENTE, "demo-salt-03"),
        usuarioDemo(4, "16.789.012-1", "Ana Morales", 3, 1, "ana.morales@electricas.cl", CLAVE_DEMO_EJECUTIVO, "demo-salt-04"),
        usuarioDemo(5, "13.579.246-2", "Administrador PagoFlex", 4, null, "admin@pagoflex.cl", CLAVE_DEMO_ADMIN, "demo-salt-05")
    )

    val compromisosInitial = listOf(
        CompromisoEntity(idCompromiso = 1, idUsuario = 1, idEmpresa = 1, monto = 45000.0, fechaVencimiento = "2025-04-15", estado = CompromisoEntity.ESTADO_PENDIENTE),
        CompromisoEntity(idCompromiso = 2, idUsuario = 1, idEmpresa = 2, monto = 25000.0, fechaVencimiento = "2025-01-10", estado = CompromisoEntity.ESTADO_VENCIDO),
        CompromisoEntity(idCompromiso = 3, idUsuario = 1, idEmpresa = 3, monto = 18000.0, fechaVencimiento = "2024-12-01", estado = CompromisoEntity.ESTADO_PAGADO),
        CompromisoEntity(idCompromiso = 4, idUsuario = 2, idEmpresa = 1, monto = 60000.0, fechaVencimiento = "2025-05-01", estado = CompromisoEntity.ESTADO_PENDIENTE),
        CompromisoEntity(idCompromiso = 5, idUsuario = 2, idEmpresa = 2, monto = 32000.0, fechaVencimiento = "2024-11-15", estado = CompromisoEntity.ESTADO_PAGADO),
        CompromisoEntity(idCompromiso = 6, idUsuario = 1, idEmpresa = 1, monto = 50000.0, fechaVencimiento = "2024-10-10", estado = CompromisoEntity.ESTADO_ANULADO)
    )

    val pagosInitial = listOf(
        PagoEntity(idPago = 1, idCompromiso = 3, fechaPago = "2024-11-28", montoPagado = 18000.0, comprobante = "CMP-20241128-001"),
        PagoEntity(idPago = 2, idCompromiso = 5, fechaPago = "2024-11-10", montoPagado = 32000.0, comprobante = "CMP-20241110-002")
    )

    suspend fun seed(dao: PagoFlexDao) {
        dao.insertRoles(rolesInitial)
        dao.insertEmpresas(empresasInitial)
        dao.insertUsuarios(usuariosInitial)
        dao.insertCompromisos(compromisosInitial)
        dao.insertPagos(pagosInitial)
    }
}
