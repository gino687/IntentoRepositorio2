package com.fabiancg.mpazticket

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pruebas de TicketViewModel (una por función). Usan el repositorio con FakeTicketDao.
 * CÓMO VERIFICAR: en TicketViewModel.visibles cambie "it.solicitanteId == actual.id" por "true":
 * visiblesSolicitanteSoloVeSusTickets debe fallar (la usuaria vería los 3 tickets). Revierta el cambio.
 */
class TicketViewModelTest {
    private lateinit var vm: TicketViewModel

    @Before fun preparar() {
        repoLimpio()
        vm = TicketViewModel()
    }

    @Test fun loginCorrectoDevuelveVerdaderoYGuardaElUsuario() {
        assertTrue(vm.login("admin", "1234"))
        assertNotNull(vm.usuario.value)
    }

    @Test fun loginIncorrectoDevuelveFalsoYNoGuardaUsuario() {
        assertFalse(vm.login("admin", "mala"))
        assertNull(vm.usuario.value)
    }

    @Test fun logoutBorraElUsuarioActual() {
        vm.login("ana", "1234")
        vm.logout()
        assertNull(vm.usuario.value)
    }

    @Test fun visiblesAdministradorVeTodosLosTickets() {
        vm.login("admin", "1234")
        assertEquals(3, vm.visibles(vm.tickets.value).size)
    }

    @Test fun visiblesSolicitanteSoloVeSusTickets() {
        vm.login("ana", "1234")
        assertEquals(listOf(1, 3), vm.visibles(vm.tickets.value).map { it.id })
    }

    @Test fun visiblesResponsableSoloVeLosAsignados() {
        vm.login("pedro", "1234")
        assertEquals(listOf(2, 3), vm.visibles(vm.tickets.value).map { it.id })
    }

    @Test fun visiblesSinSesionDevuelveListaVacia() {
        assertTrue(vm.visibles(vm.tickets.value).isEmpty())
    }

    @Test fun crearDevuelveElCodigoDelNuevoTicket() {
        vm.login("ana", "1234")
        assertEquals("MPAZ-0004", vm.crear("Titulo", "Desc", Categoria.OTRA, "Otra", "Patio", emptyList()))
    }

    @Test fun priorizarActualizaLaPrioridadDelTicket() {
        vm.login("admin", "1234")
        vm.priorizar(1, Categoria.TECNOLOGIA, Prioridad.ALTA)
        assertEquals(Prioridad.ALTA, ticketDe(1).prioridad)
    }

    @Test fun asignarDejaAlResponsableEnElTicket() {
        vm.login("admin", "1234")
        vm.asignar(1, usuarioDe(5))
        assertEquals(5, ticketDe(1).asignadoA)
    }

    @Test fun cambiarEstadoActualizaElEstadoDelTicket() {
        vm.login("pedro", "1234")
        vm.cambiarEstado(3, Estado.SOLUCIONADO)
        assertEquals(Estado.SOLUCIONADO, ticketDe(3).estado)
    }

    @Test fun comentarAgregaUnComentarioDelUsuarioActual() {
        vm.login("ana", "1234")
        vm.comentar(1, "Hola")
        assertEquals("Hola", ticketDe(1).comentarios.single().texto)
    }

    @Test fun registrarAvanceGuardaLasAcciones() {
        vm.login("pedro", "1234")
        vm.registrarAvance(2, "Reparé las patas", "")
        assertEquals("Reparé las patas", ticketDe(2).acciones)
    }

    @Test fun agregarEvidenciaGuardaLaRutaDeLaFoto() {
        vm.login("pedro", "1234")
        vm.agregarEvidencia(2, "/foto.jpg")
        assertEquals(listOf("/foto.jpg"), ticketDe(2).evidencia)
    }
}
