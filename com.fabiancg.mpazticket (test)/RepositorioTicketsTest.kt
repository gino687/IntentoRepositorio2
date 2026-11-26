package com.fabiancg.mpazticket

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pruebas de RepositorioTickets (sin emulador, con FakeTicketDao). Cada @Before parte con los datos de ejemplo:
 * usuarios 1 ana, 2 luis, 3 admin, 4 pedro, 5 tecnico; tickets 1 (pendiente), 2 (asignado a pedro), 3 (en proceso).
 * CÓMO VERIFICAR: en RepositorioTickets.crear cambie "MPAZ-%04d" por "MPAZ-%03d":
 * crearGeneraCodigoConFormatoMpaz debe fallar. Revierta el cambio.
 */
class RepositorioTicketsTest {
    @Before fun preparar() { repoLimpio() }

    // ---------- iniciar / iniciarCon
    @Test fun iniciarEnBaseVaciaCargaUsuariosYTicketsDeEjemplo() {
        assertEquals(5, RepositorioTickets.usuarios.size)
        assertEquals(3, RepositorioTickets.tickets.value.size)
    }

    @Test fun iniciarConBaseExistenteCargaLosDatosGuardados() {
        RepositorioTickets.reiniciarParaPruebas()
        val fake = FakeTicketDao().also { it.precargar() }
        RepositorioTickets.iniciarCon(fake)
        assertEquals(1, RepositorioTickets.usuarios.size)
        assertEquals("MPAZ-0007", RepositorioTickets.tickets.value.single().codigo)
    }

    @Test fun iniciarContinuaElContadorDesdeElMayorId() {
        RepositorioTickets.reiniciarParaPruebas()
        RepositorioTickets.iniciarCon(FakeTicketDao().also { it.precargar() })
        val nuevo = RepositorioTickets.crear(usuarioDe(1), "Titulo", "Desc", Categoria.OTRA, "Otra", "Patio", emptyList())
        assertEquals("MPAZ-0008", nuevo.codigo)
    }

    @Test fun reiniciarParaPruebasDejaTodoVacio() {
        RepositorioTickets.reiniciarParaPruebas()
        assertTrue(RepositorioTickets.tickets.value.isEmpty())
        assertTrue(RepositorioTickets.usuarios.isEmpty())
    }

    // ---------- usuario / autenticar
    @Test fun usuarioEncuentraPorId() {
        assertEquals("Ana Rojas", RepositorioTickets.usuario(1)?.nombre)
    }

    @Test fun usuarioConIdNuloDevuelveNulo() {
        assertNull(RepositorioTickets.usuario(null))
    }

    @Test fun autenticarConDatosCorrectosDevuelveElUsuario() {
        assertEquals(Rol.ADMINISTRADOR, RepositorioTickets.autenticar("admin", "1234")?.rol)
    }

    @Test fun autenticarIgnoraMayusculasYEspaciosDelUsuario() {
        assertNotNull(RepositorioTickets.autenticar("  ANA ", "1234"))
    }

    @Test fun autenticarConClaveIncorrectaDevuelveNulo() {
        assertNull(RepositorioTickets.autenticar("ana", "0000"))
    }

    // ---------- crear
    @Test fun crearGeneraCodigoConFormatoMpaz() {
        val t = RepositorioTickets.crear(usuarioDe(1), "Titulo", "Desc", Categoria.OTRA, "Otra", "Patio", emptyList())
        assertEquals("MPAZ-0004", t.codigo)
    }

    @Test fun crearDejaElTicketPendienteConHistorialInicial() {
        val t = RepositorioTickets.crear(usuarioDe(1), "Titulo", "Desc", Categoria.OTRA, "Otra", "Patio", emptyList())
        assertEquals(Estado.PENDIENTE, t.estado)
        assertEquals("Ticket creado", t.historial.single().titulo)
        assertEquals(4, RepositorioTickets.tickets.value.size)
    }

    @Test fun crearGuardaElTicketEnLaBaseDeDatos() {
        val fake = repoLimpio()
        val t = RepositorioTickets.crear(usuarioDe(1), "Titulo", "Desc", Categoria.OTRA, "Otra", "Patio", emptyList())
        assertTrue(esperarHasta { fake.ticketsGuardados.any { it.id == t.id } })
    }

    // ---------- priorizar
    @Test fun priorizarDefinePrioridadYPasaDePendienteARevisado() {
        RepositorioTickets.priorizar(1, usuarioDe(3), Categoria.TECNOLOGIA, Prioridad.URGENTE)
        assertEquals(Prioridad.URGENTE, ticketDe(1).prioridad)
        assertEquals(Estado.REVISADO, ticketDe(1).estado)
    }

    @Test fun priorizarConOtraCategoriaUsaSuPrimeraSubcategoria() {
        RepositorioTickets.priorizar(1, usuarioDe(3), Categoria.MOBILIARIO, Prioridad.BAJA)
        assertEquals("Sillas", ticketDe(1).subcategoria)
    }

    // ---------- asignar
    @Test fun asignarPonceResponsableYEstadoAsignado() {
        RepositorioTickets.asignar(1, usuarioDe(3), usuarioDe(4))
        assertEquals(4, ticketDe(1).asignadoA)
        assertEquals(Estado.ASIGNADO, ticketDe(1).estado)
        assertNotNull(ticketDe(1).fechaAsignacion)
    }

    @Test fun reasignarRegistraElCambioEnElHistorial() {
        RepositorioTickets.asignar(2, usuarioDe(3), usuarioDe(5))
        assertTrue(ticketDe(2).historial.last().detalle.contains("Reasignado de Pedro Díaz a Marta Vega"))
    }

    // ---------- cambiarEstado
    @Test fun cambiarEstadoASolucionadoRegistraFechaDeSolucion() {
        RepositorioTickets.cambiarEstado(3, usuarioDe(4), Estado.SOLUCIONADO)
        assertNotNull(ticketDe(3).fechaSolucion)
    }

    @Test fun cambiarEstadoACerradoRegistraFechaDeCierre() {
        RepositorioTickets.cambiarEstado(3, usuarioDe(3), Estado.CERRADO)
        assertNotNull(ticketDe(3).fechaCierre)
    }

    @Test fun cambiarEstadoExplicaDeQueEstadoAQueEstado() {
        RepositorioTickets.cambiarEstado(3, usuarioDe(4), Estado.SOLUCIONADO)
        assertTrue(ticketDe(3).historial.last().detalle.startsWith("De «En proceso» a «Solucionado»"))
    }

    // ---------- comentar
    @Test fun comentarAgregaElComentarioConSuAutor() {
        RepositorioTickets.comentar(1, usuarioDe(1), "Hola")
        assertEquals("Ana Rojas", ticketDe(1).comentarios.single().autor)
    }

    @Test fun comentarNoAgregaEventosAlHistorial() {
        RepositorioTickets.comentar(1, usuarioDe(1), "Hola")
        assertEquals(1, ticketDe(1).historial.size)
    }

    // ---------- registrarAvance
    @Test fun registrarAvanceGuardaAccionesYMateriales() {
        RepositorioTickets.registrarAvance(3, usuarioDe(4), "Cambié la llave", "Sellante")
        assertEquals("Cambié la llave", ticketDe(3).acciones)
        assertEquals("Sellante", ticketDe(3).materiales)
    }

    @Test fun registrarAvanceSinMaterialesLoIndicaEnElHistorial() {
        RepositorioTickets.registrarAvance(3, usuarioDe(4), "Cambié la llave", "")
        assertTrue(ticketDe(3).historial.last().detalle.contains("ninguna"))
    }

    // ---------- agregarEvidencia
    @Test fun agregarEvidenciaAnadeLaRutaDeLaFoto() {
        RepositorioTickets.agregarEvidencia(3, usuarioDe(4), "/ruta.jpg")
        assertEquals(listOf("/ruta.jpg"), ticketDe(3).evidencia)
        assertFalse(ticketDe(3).historial.isEmpty())
    }
}
