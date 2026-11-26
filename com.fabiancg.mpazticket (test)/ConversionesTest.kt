package com.fabiancg.mpazticket

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de BaseDatos.kt: conversiones modelo <-> tabla y TicketDao.guardarCompleto (con FakeTicketDao).
 * CÓMO VERIFICAR: en BaseDatos.kt cambie SEPARADOR = "\n" por ";": ticketAEntidadUneFotosConSaltosDeLinea
 * debe fallar. Revierta el cambio.
 */
class ConversionesTest {
    @Test fun usuarioAEntidadGuardaElNombreDelRol() {
        val e = usuarioEjemplo().aEntidad()
        assertEquals("SOLICITANTE", e.rol)
        assertEquals("ana", e.usuario)
    }

    @Test fun entidadDeUsuarioVuelveAModelo() {
        val u = usuarioEjemplo()
        assertEquals(u, u.aEntidad().aModelo())
    }

    @Test fun ticketAEntidadUneFotosConSaltosDeLinea() {
        assertEquals("/a.jpg\n/b.jpg", ticketEjemplo().aEntidad().fotos)
    }

    @Test fun ticketAEntidadGuardaEnumsComoTexto() {
        val e = ticketEjemplo().aEntidad()
        assertEquals("TECNOLOGIA", e.categoria)
        assertEquals("PENDIENTE", e.estado)
        assertEquals("SIN_DEFINIR", e.prioridad)
    }

    @Test fun comentariosEntidadAsignaTicketIdYRol() {
        val c = ticketEjemplo().comentariosEntidad().single()
        assertEquals(7, c.ticketId)
        assertEquals("SOLICITANTE", c.rol)
        assertEquals("Hola", c.texto)
    }

    @Test fun eventosEntidadCopiaElHistorial() {
        val e = ticketEjemplo().eventosEntidad().single()
        assertEquals(7, e.ticketId)
        assertEquals("Ticket creado", e.titulo)
        assertEquals(1500L, e.fecha)
    }

    @Test fun entidadDeTicketVuelveAModeloConComentariosYEventos() {
        val t = ticketEjemplo()
        assertEquals(t, t.aEntidad().aModelo(t.comentariosEntidad(), t.eventosEntidad()))
    }

    @Test fun entidadSinFotosVuelveConListaVacia() {
        val t = ticketEjemplo().copy(fotos = emptyList())
        val modelo = t.aEntidad().aModelo(emptyList(), emptyList())
        assertTrue(modelo.fotos.isEmpty())
    }

    @Test fun guardarCompletoGuardaTicketComentariosYEventos() = runBlocking {
        val fake = FakeTicketDao()
        val t = ticketEjemplo()
        fake.guardarCompleto(t.aEntidad(), t.comentariosEntidad(), t.eventosEntidad())
        assertEquals(1, fake.ticketsGuardados.size)
        assertEquals(1, fake.comentariosGuardados.size)
        assertEquals(1, fake.eventosGuardados.size)
    }

    @Test fun guardarCompletoReemplazaLosComentariosAnteriores() = runBlocking {
        val fake = FakeTicketDao()
        val t = ticketEjemplo()
        fake.guardarCompleto(t.aEntidad(), t.comentariosEntidad(), t.eventosEntidad())
        val sinComentarios = t.copy(comentarios = emptyList())
        fake.guardarCompleto(sinComentarios.aEntidad(), sinComentarios.comentariosEntidad(), sinComentarios.eventosEntidad())
        assertEquals(0, fake.comentariosGuardados.size)
        assertEquals(1, fake.eventosGuardados.size)
    }
}
