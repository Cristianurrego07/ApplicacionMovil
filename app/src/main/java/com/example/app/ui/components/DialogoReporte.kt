package com.example.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.example.app.model.AdjuntoTicket
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.model.Compromiso
import com.example.app.viewmodel.ReporteFormularioViewModel

@Composable
fun DialogoReporte(
    compromiso: Compromiso,
    onEnviar: suspend (String, String, AdjuntoTicket?) -> Boolean,
    onCerrar: () -> Unit,
    onExito: () -> Unit
) {
    var motivoSeleccionado by rememberSaveable(compromiso.folio) { mutableStateOf("Ya pagué por otro medio") }
    var comentario by rememberSaveable(compromiso.folio) { mutableStateOf("") }
    var adjunto by remember { mutableStateOf<AdjuntoTicket?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val formulario: ReporteFormularioViewModel = viewModel(key = "reporte_${compromiso.folio}")
    val estado by formulario.uiState.collectAsStateWithLifecycle()

    AlertDialog(
        onDismissRequest = { if (!ocupado) onCerrar() },
        title = { Text("¿Qué problema tienes?") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("${compromiso.empresa} · ${compromiso.concepto}")
                val motivos = listOf(
                    "Ya pagué por otro medio",
                    "No reconozco este cobro",
                    "El monto no corresponde",
                    "Otro"
                )
                motivos.forEach { opcion ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = motivoSeleccionado == opcion,
                            onClick = {
                                motivoSeleccionado = opcion
                                formulario.limpiarError()
                            }
                        )
                        Text(opcion)
                    }
                }
                CampoTexto(
                    valor = comentario,
                    etiqueta = if (motivoSeleccionado == "Otro") "Describe el problema" else "Información adicional (opcional)",
                    alCambiar = {
                        comentario = it.take(if (motivoSeleccionado == "Otro") 500 else 2000)
                        formulario.limpiarError()
                    },
                    error = estado.error,
                    ejemplo = "Ej. El comprobante muestra el pago del 4 de abril"
                )
                SelectorAdjunto(adjunto, ocupado, { adjunto = it }, formulario::mostrarError)
            }
        },
        confirmButton = {
            TextButton(enabled = !ocupado, onClick = {
                if (formulario.crearMotivo(motivoSeleccionado, comentario) != null) {
                    ocupado = true
                    scope.launch {
                        try {
                            val texto = comentario.trim().take(if (motivoSeleccionado == "Otro") 500 else 2000)
                            if (onEnviar(motivoSeleccionado, texto, adjunto)) {
                                formulario.limpiarError()
                                onExito()
                            } else {
                                formulario.mostrarError("No se pudo enviar el reporte. Inténtalo nuevamente.")
                            }
                        } finally {
                            ocupado = false
                        }
                    }
                }
            }) { Text(if (ocupado) "Enviando…" else "Enviar reporte") }
        },
        dismissButton = {
            TextButton(enabled = !ocupado, onClick = {
                formulario.limpiarError()
                onCerrar()
            }) { Text("Cancelar") }
        }
    )
}
