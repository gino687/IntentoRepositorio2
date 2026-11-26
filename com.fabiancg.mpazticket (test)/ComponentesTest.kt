package com.fabiancg.mpazticket

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de las funciones puras de Componentes.kt: fecha, colorEstado y colorPrioridad.
 * (Los composables se prueban en androidTest/PantallasUiTest.kt, porque necesitan emulador.)
 * CÓMO VERIFICAR: en Componentes.kt cambie Estado.CANCELADO -> Color(0xFFC62828) por otro color:
 * colorDeCanceladoEsRojo debe fallar. Revierta el cambio.
 */
class ComponentesTest {
    @Test fun fechaNulaMuestraGuionLargo() {
        assertEquals("—", fecha(null))
    }

    @Test fun fechaUsaElFormatoDiaMesAnioHoraMinuto() {
        assertTrue(Regex("""\d{2}-\d{2}-\d{4} \[\d{2}:\d{2}\]""").matches(fecha(1_700_000_000_000L)))
    }

    @Test fun colorDeCanceladoEsRojo() {
        assertEquals(Color(0xFFC62828), colorEstado(Estado.CANCELADO))
    }

    @Test fun colorPrioridadUrgenteEsRosado() {
        assertEquals(Color(0xFFFFCDD2), colorPrioridad(Prioridad.URGENTE))
    }
}
