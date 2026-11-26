package com.fabiancg.mpazticket

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de Modelos.kt (enums, Ticket y Catalogo). Se ejecutan en src/test, sin emulador.
 * CÓMO VERIFICAR: cambie temporalmente en Modelos.kt la etiqueta EN_PROCESO("En proceso") por "En curso":
 * la prueba etiquetaDeEstadoEnProceso debe fallar. Revierta el cambio.
 */
class ModelosTest {
    @Test fun etiquetaDeEstadoEnProceso() {
        assertEquals("En proceso", Estado.EN_PROCESO.etiqueta)
    }

    @Test fun etiquetaDeRolAdministradorIncluyeTI() {
        assertEquals("Administrador (TI)", Rol.ADMINISTRADOR.etiqueta)
    }

    @Test fun ticketNuevoPartePendienteYSinDefinir() {
        val t = Ticket(1, "MPAZ-0001", "T", "D", Categoria.OTRA, "Otra", "Patio", emptyList(), 1, 0L)
        assertEquals(Estado.PENDIENTE, t.estado)
        assertEquals(Prioridad.SIN_DEFINIR, t.prioridad)
        assertNull(t.asignadoA)
    }

    @Test fun catalogoTieneSubcategoriasParaCadaCategoria() {
        Categoria.entries.forEach { assertTrue(Catalogo.subcategorias.getValue(it).isNotEmpty()) }
    }

    @Test fun catalogoIncluyeLaBiblioteca() {
        assertTrue("Biblioteca" in Catalogo.ubicaciones)
    }
}
