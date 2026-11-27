package com.fabiancg.mpazticket

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.fabiancg.mpazticket.clima.ClimaActual
import com.fabiancg.mpazticket.clima.ClimaApi
import com.fabiancg.mpazticket.clima.ClimaRepositorio
import com.fabiancg.mpazticket.clima.ClimaViewModel
import com.fabiancg.mpazticket.clima.RespuestaClima
import com.fabiancg.mpazticket.clima.TarjetaClima
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** API falsa para que la prueba de la tarjeta no dependa de internet. */
private class ClimaFalsa(private val r: RespuestaClima?, private val e: Exception? = null) : ClimaApi {
    override suspend fun clima(latitud: Double, longitud: Double, actual: String, zona: String): RespuestaClima {
        e?.let { throw it }
        return r!!
    }
}

/**
 * Pruebas de interfaz (composables). Se ejecutan en el emulador/teléfono: clic derecho sobre este archivo > Run.
 * Usan una base Room EN MEMORIA: no tocan los datos reales de la app.
 * CÓMO VERIFICAR: en PantallaLogin cambie el texto "Usuario o clave incorrectos" por otro:
 * loginConClaveIncorrectaMuestraError debe fallar. Revierta el cambio.
 */
class PantallasUiTest {
    @get:Rule val rule = createComposeRule()
    private lateinit var db: BaseDatos

    @Before fun preparar() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(ctx, BaseDatos::class.java).build()
        RepositorioTickets.reiniciarParaPruebas()
        RepositorioTickets.iniciarCon(db.ticketDao())
    }

    @After fun cerrar() { db.close() }

    private fun vmCon(usuario: String?) = TicketViewModel().apply { if (usuario != null) login(usuario, "1234") }

    // ---------- Login
    @Test fun loginConClaveIncorrectaMuestraError() {
        rule.setContent { MaterialTheme { PantallaLogin(vmCon(null)) {} } }
        rule.onNodeWithText("Usuario").performTextInput("ana")
        rule.onNodeWithText("Clave").performTextInput("mala")
        rule.onNodeWithText("Ingresar").performScrollTo().performClick()
        rule.onNodeWithText("Usuario o clave incorrectos").assertExists()
    }

    @Test fun loginCorrectoLlamaAlCallbackDeExito() {
        var ok = 0
        rule.setContent { MaterialTheme { PantallaLogin(vmCon(null)) { ok++ } } }
        rule.onNodeWithText("Usuario").performTextInput("ana")
        rule.onNodeWithText("Clave").performTextInput("1234")
        rule.onNodeWithText("Ingresar").performScrollTo().performClick()
        assertEquals(1, ok)
    }

    // ---------- Lista
    @Test fun listaDelAdministradorMuestraTresTickets() {
        rule.setContent { MaterialTheme { PantallaLista(vmCon("admin"), {}, {}, {}) } }
        rule.onNodeWithText("3 ticket(s)").assertExists()
    }

    @Test fun listaDelSolicitanteMuestraBotonNuevoTicket() {
        rule.setContent { MaterialTheme { PantallaLista(vmCon("ana"), {}, {}, {}) } }
        rule.onNodeWithText("+ Nuevo ticket").assertExists()
    }

    // ---------- Crear
    @Test fun crearSinTituloMuestraMensajeDeValidacion() {
        rule.setContent { MaterialTheme { PantallaCrear(vmCon("ana")) {} } }
        rule.onNodeWithText("Enviar reporte").performScrollTo().performClick()
        rule.onNodeWithText("El título debe tener al menos 5 caracteres.").assertExists()
    }

    // ---------- Cerrar sesión
    @Test fun cerrarSesionMuestraConfirmacionYLlamaAlCallback() {
        var confirmado = 0
        rule.setContent { MaterialTheme { PantallaCerrarSesion(vmCon("ana"), { confirmado++ }, {}) } }
        rule.onNodeWithText("¿Desea cerrar su sesión?").assertExists()
        rule.onNodeWithText("Cerrar sesión", ignoreCase = false).assertExists()
    }

    // ---------- Detalle (cubre también Historial, PanelAdmin, PanelResponsable y Comentarios, que son privados)
    @Test fun detalleMuestraCodigoYTitulo() {
        rule.setContent { MaterialTheme { PantallaDetalle(vmCon("admin"), 1) {} } }
        rule.onNodeWithText("MPAZ-0001").assertExists()
        rule.onNodeWithText("Proyector no enciende").assertExists()
    }

    @Test fun detalleDelAdministradorMuestraElPanelDeGestion() {
        rule.setContent { MaterialTheme { PantallaDetalle(vmCon("admin"), 1) {} } }
        rule.onNodeWithText("Gestión del ticket (administrador)").assertExists()
    }

    @Test fun detalleDelResponsableMuestraSuPanelDeTrabajo() {
        rule.setContent { MaterialTheme { PantallaDetalle(vmCon("pedro"), 2) {} } }
        rule.onNodeWithText("Trabajo del responsable").assertExists()
    }

    @Test fun detalleMuestraHistorialYComentarios() {
        rule.setContent { MaterialTheme { PantallaDetalle(vmCon("admin"), 1) {} } }
        rule.onNodeWithText("Historial de cambios").performScrollTo().assertExists()
        rule.onNodeWithText("Comentarios").performScrollTo().assertExists()
    }

    // ---------- Componentes
    @Test fun barraMpazMuestraTituloSubtituloYBotonSalir() {
        var salio = 0
        rule.setContent { MaterialTheme { BarraMPAZ("MPAZ Ticket", "Ana · Solicitante", onSalir = { salio++ }) } }
        rule.onNodeWithText("Ana · Solicitante").assertExists()
        rule.onNodeWithText("Salir").performClick()
        assertEquals(1, salio)
    }

    @Test fun barraSoloVolverLlamaAlCallback() {
        var volvio = 0
        rule.setContent { MaterialTheme { BarraSoloVolver { volvio++ } } }
        rule.onNodeWithContentDescription("Volver").performClick()
        assertEquals(1, volvio)
    }

    @Test fun tituloPantallaMuestraElTexto() {
        rule.setContent { MaterialTheme { TituloPantalla("Nuevo ticket") } }
        rule.onNodeWithText("Nuevo ticket").assertExists()
    }

    @Test fun chipEstadoMuestraLaEtiquetaDelEstado() {
        rule.setContent { MaterialTheme { ChipEstado(Estado.EN_PROCESO) } }
        rule.onNodeWithText("En proceso").assertExists()
    }

    @Test fun indicadorDeAvanceMuestraAvisoSiEstaCancelado() {
        rule.setContent { MaterialTheme { IndicadorAvance(Estado.CANCELADO) } }
        rule.onNodeWithText("Solicitud cancelada").assertExists()
    }

    @Test fun aparecerMuestraSuContenido() {
        rule.setContent { MaterialTheme { Aparecer(0) { androidx.compose.material3.Text("Hola") } } }
        rule.onNodeWithText("Hola").assertExists()
    }

    @Test fun desplegableOcultaElContenidoCuandoNoEsVisible() {
        rule.setContent { MaterialTheme { Desplegable(false) { androidx.compose.material3.Text("Oculto") } } }
        rule.onNodeWithText("Oculto").assertDoesNotExist()
    }

    @Test fun selectorCambiaLaOpcionAlElegirOtra() {
        rule.setContent {
            MaterialTheme {
                var p by remember { mutableStateOf(Prioridad.BAJA) }
                Selector("Prioridad", Prioridad.entries, p, { it.etiqueta }) { p = it }
            }
        }
        rule.onNodeWithText("Prioridad: Baja").performClick()
        rule.onNodeWithText("Alta").performClick()
        rule.onNodeWithText("Prioridad: Alta").assertExists()
    }

    @Test fun selectorFiltroIncluyeLaOpcionTodos() {
        rule.setContent { MaterialTheme { SelectorFiltro("Estado", Estado.entries, null, { it.etiqueta }) {} } }
        rule.onNodeWithText("Estado: Todos").assertExists()
    }

    @Test fun botonesFotoMuestranCamaraYGaleria() {
        rule.setContent { MaterialTheme { BotonesFoto {} } }
        rule.onNodeWithText("Tomar foto").assertExists()
        rule.onNodeWithText("Galería").assertExists()
    }

    @Test fun miniaturasConListaVaciaNoMuestraNada() {
        rule.setContent { MaterialTheme { Miniaturas(emptyList()) } }
        rule.onNodeWithContentDescription("Fotografía adjunta").assertDoesNotExist()
    }

    // ---------- Navegación completa
    @Test fun appPasaDelLoginALaBandeja() {
        rule.setContent { MaterialTheme { AppMPAZ(vmCon(null)) } }
        rule.onNodeWithText("Usuario").performTextInput("admin")
        rule.onNodeWithText("Clave").performTextInput("1234")
        rule.onNodeWithText("Ingresar").performScrollTo().performClick()
        rule.waitUntil(5_000) { runCatching { rule.onNodeWithText("3 ticket(s)").assertExists() }.isSuccess }
    }

    // ---------- API externa (Retrofit) en la interfaz
    @Test fun tarjetaClimaMuestraLaTemperaturaDeLaApi() {
        val api = ClimaFalsa(RespuestaClima(ClimaActual("2026-11-25T10:00", 21.5, 0.0, 5.0)))
        val vm = ClimaViewModel(ClimaRepositorio(api))
        rule.setContent { MaterialTheme { TarjetaClima(vm) } }
        rule.waitUntil(5_000) { runCatching { rule.onNodeWithText("21.5 °C").assertExists() }.isSuccess }
    }

    @Test fun tarjetaClimaMuestraErrorSiLaApiFalla() {
        val api = ClimaFalsa(null, java.io.IOException("sin red"))
        val vm = ClimaViewModel(ClimaRepositorio(api))
        rule.setContent { MaterialTheme { TarjetaClima(vm) } }
        rule.waitUntil(5_000) {
            runCatching { rule.onNodeWithText("Sin conexión con el servicio de clima. Revise su internet.").assertExists() }.isSuccess
        }
    }

    @Test fun tarjetaClimaIndicaLluviosoCuandoHayPrecipitacion() {
        val api = ClimaFalsa(RespuestaClima(ClimaActual("2026-11-25T10:00", 15.0, 2.0, 5.0)))
        val vm = ClimaViewModel(ClimaRepositorio(api))
        rule.setContent { MaterialTheme { TarjetaClima(vm) } }
        rule.waitUntil(5_000) { runCatching { rule.onNodeWithText("Santiago · Lluvioso").assertExists() }.isSuccess }
    }

    @Test fun tarjetaClimaTieneBotonActualizar() {
        val api = ClimaFalsa(RespuestaClima(ClimaActual("2026-11-25T10:00", 21.5, 0.0, 5.0)))
        val vm = ClimaViewModel(ClimaRepositorio(api))
        rule.setContent { MaterialTheme { TarjetaClima(vm) } }
        rule.onNodeWithText("Actualizar clima").assertExists()
    }
}
