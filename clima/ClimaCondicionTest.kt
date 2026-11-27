package com.fabiancg.mpazticket.clima

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pruebas de condicionDe (decide el color de la tarjeta).
 * CÓMO VERIFICAR: en ClimaRepositorio.condicionDe cambie "nubosidad >= 50.0" por "nubosidad >= 90.0":
 * conMuchaNubosidadEsNublado debe fallar. Revierta el cambio.
 */
class ClimaCondicionTest {
    @Test fun conPrecipitacionEsLluvioso() {
        assertEquals(CondicionClima.LLUVIOSO, condicionDe(0.2, 10.0))
    }

    @Test fun lluviaTienePrioridadSobreLaNubosidad() {
        assertEquals(CondicionClima.LLUVIOSO, condicionDe(1.0, 100.0))
    }

    @Test fun conMuchaNubosidadEsNublado() {
        assertEquals(CondicionClima.NUBLADO, condicionDe(0.0, 50.0))
    }

    @Test fun sinLluviaYConPocaNubosidadEsSoleado() {
        assertEquals(CondicionClima.SOLEADO, condicionDe(0.0, 20.0))
    }

    @Test fun elExitoCalculaSuCondicion() {
        assertEquals(CondicionClima.NUBLADO, ResultadoClima.Exito(18.0, 0.0, 5.0, "", 80.0).condicion)
    }
}
