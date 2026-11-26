package com.fabiancg.mpazticket.clima

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface ResultadoClima {
    data class Exito(
        val temperatura: Double, val precipitacion: Double, val viento: Double, val hora: String
    ) : ResultadoClima

    data class Error(val mensaje: String) : ResultadoClima
}

/** Llama a la API y convierte la respuesta (o el error) en un resultado simple para la interfaz. */
class ClimaRepositorio(private val api: ClimaApi = crearClimaApi()) {

    suspend fun obtener(): ResultadoClima = try {
        val c = api.clima(ClimaConfig.LATITUD, ClimaConfig.LONGITUD, ClimaConfig.CAMPOS_ACTUALES, ClimaConfig.ZONA_HORARIA).current
        if (c?.temperatura == null) ResultadoClima.Error("El servicio de clima no entregó datos.")
        else ResultadoClima.Exito(c.temperatura, c.precipitacion ?: 0.0, c.viento ?: 0.0, c.time.orEmpty())
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        ResultadoClima.Error("Sin conexión con el servicio de clima. Revise su internet.")
    } catch (e: HttpException) {
        ResultadoClima.Error("El servicio de clima respondió con error (${e.code()}).")
    } catch (e: Exception) {
        ResultadoClima.Error("No se pudo leer la respuesta del servicio de clima.")
    }
}
