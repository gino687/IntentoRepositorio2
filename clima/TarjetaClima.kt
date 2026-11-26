package com.fabiancg.mpazticket.clima

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Tarjeta que muestra los datos de la API externa (se ve arriba de la bandeja de tickets).
 * Cómo comprobarla: ver las instrucciones en ClimaApi.kt (cambiar BASE_URL, LATITUD o usar modo avión).
 */
@Composable
fun TarjetaClima(vm: ClimaViewModel = viewModel()) {
    val estado by vm.estado.collectAsState()
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Clima en la escuela (Open-Meteo)", style = MaterialTheme.typography.titleSmall)
            when (val e = estado) {
                EstadoClima.Cargando -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text("Consultando clima…")
                }
                is EstadoClima.Listo -> {
                    Text("Temperatura: ${e.datos.temperatura} °C")
                    Text("Lluvia: ${e.datos.precipitacion} mm · Viento: ${e.datos.viento} km/h")
                    if (e.datos.precipitacion > 0.0) {
                        Text("Hay lluvia: conviene revisar filtraciones y techumbre.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                is EstadoClima.Fallo -> Text(e.mensaje, color = MaterialTheme.colorScheme.error)
            }
            TextButton(onClick = vm::cargar) { Text("Actualizar clima") }
        }
    }
}
