package com.example.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.app.data.remote.Resultado
import com.example.app.model.AdjuntoTicket
import com.example.app.model.ConversacionTicket
import com.example.app.model.MensajeTicket
import com.example.app.ui.components.SelectorAdjunto
import com.example.app.ui.theme.AppThemePreview
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversacionReporteScreen(
    folio: String,
    esAgente: Boolean,
    cargar: suspend (String) -> Resultado<ConversacionTicket>,
    enviar: suspend (String, String, AdjuntoTicket?) -> Resultado<Unit>,
    descargar: suspend (String, Long) -> Resultado<ByteArray>,
    onVolver: () -> Unit
) {
    var hilo by remember(folio) { mutableStateOf<ConversacionTicket?>(null) }
    var error by remember(folio) { mutableStateOf<String?>(null) }
    var texto by rememberSaveable(folio) { mutableStateOf("") }
    var adjunto by remember(folio) { mutableStateOf<AdjuntoTicket?>(null) }
    var archivoPendiente by remember(folio) { mutableStateOf<MensajeTicket?>(null) }
    var ocupado by remember(folio) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val resolver = LocalContext.current.contentResolver

    suspend fun actualizar() {
        when (val resultado = cargar(folio)) {
            is Resultado.Ok -> { hilo = resultado.dato; error = null }
            is Resultado.Error -> error = resultado.mensaje
        }
    }

    LaunchedEffect(folio) { actualizar() }
    val guardar = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val mensaje = archivoPendiente
        archivoPendiente = null
        if (uri != null && mensaje != null) scope.launch {
            when (val resultado = descargar(folio, mensaje.id)) {
                is Resultado.Error -> error = resultado.mensaje
                is Resultado.Ok -> try {
                    withContext(Dispatchers.IO) {
                        val salida = resolver.openOutputStream(uri) ?: throw IOException()
                        salida.use { it.write(resultado.dato) }
                    }
                    error = null
                } catch (_: IOException) {
                    error = "No se pudo guardar el documento"
                } catch (_: SecurityException) {
                    error = "No se pudo guardar el documento"
                }
            }
        }
    }

    ContenidoConversacionReporte(
        folio = folio,
        esAgente = esAgente,
        hilo = hilo,
        error = error,
        texto = texto,
        adjunto = adjunto,
        ocupado = ocupado,
        onVolver = onVolver,
        onActualizar = { scope.launch { actualizar() } },
        onTexto = { texto = it.take(2000) },
        onGuardar = { mensaje, nombre ->
            archivoPendiente = mensaje
            guardar.launch(nombre)
        },
        selectorAdjunto = {
            SelectorAdjunto(adjunto, ocupado, { adjunto = it }, { error = it })
        },
        onEnviar = {
            ocupado = true
            scope.launch {
                try {
                    when (val resultado = enviar(folio, texto.trim(), adjunto)) {
                        is Resultado.Error -> error = resultado.mensaje
                        is Resultado.Ok -> {
                            texto = ""
                            adjunto = null
                            actualizar()
                        }
                    }
                } finally {
                    ocupado = false
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContenidoConversacionReporte(
    folio: String,
    esAgente: Boolean,
    hilo: ConversacionTicket?,
    error: String?,
    texto: String,
    adjunto: AdjuntoTicket?,
    ocupado: Boolean,
    onVolver: () -> Unit,
    onActualizar: () -> Unit,
    onTexto: (String) -> Unit,
    onGuardar: (MensajeTicket, String) -> Unit,
    selectorAdjunto: (@Composable () -> Unit)? = null,
    onEnviar: () -> Unit
) {
    Scaffold(topBar = {
        TopAppBar(title = { Text("Reporte $folio") }, navigationIcon = {
            TextButton(onClick = onVolver) { Text("Volver") }
        }, actions = {
            TextButton(enabled = !ocupado, onClick = { onActualizar() }) { Text("Actualizar") }
        })
    }) { espacio ->
        Column(
            Modifier.fillMaxSize().padding(espacio).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            val conversacion = hilo
            if (conversacion == null) {
                if (error == null) {
                    CircularProgressIndicator()
                } else {
                    OutlinedButton(onClick = onActualizar) { Text("Reintentar") }
                }
            } else {
                Text(conversacion.estado, style = MaterialTheme.typography.titleMedium)
                conversacion.comentario?.let { Text("Cliente · $it") }
                if (conversacion.mensajes.isEmpty() && conversacion.comentario == null) {
                    Text("Todavía no hay mensajes.")
                }
                conversacion.mensajes.forEach { mensaje ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                if (mensaje.autor == "AGENTE") "Agente" else "Cliente",
                                style = MaterialTheme.typography.titleSmall
                            )
                            mensaje.texto?.let { Text(it) }
                            mensaje.nombreArchivo?.let { nombre ->
                                TextButton(onClick = { onGuardar(mensaje, nombre) }) { Text("Guardar $nombre") }
                            }
                        }
                    }
                }
                conversacion.respuesta?.let { Text("Resolución · $it") }
                if (conversacion.estado != "Resuelto") {
                    OutlinedTextField(
                        value = texto,
                        onValueChange = onTexto,
                        enabled = !ocupado,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (esAgente) "Mensaje para el cliente" else "Tu respuesta") },
                        placeholder = { Text(if (esAgente) "Ej. Adjunta el comprobante con la fecha del pago"
                            else "Ej. Pagué el 4 de abril") }
                    )
                    selectorAdjunto?.invoke()
                    Button(
                        enabled = !ocupado && (texto.isNotBlank() || adjunto != null),
                        onClick = onEnviar
                    ) { Text(if (esAgente) "Enviar mensaje" else "Enviar respuesta") }
                }
            }
        }
    }
}

@Preview(name = "Conversación de reporte", showBackground = true, showSystemUi = true)
@Composable
private fun ConversacionReportePreview() {
    AppThemePreview {
        ContenidoConversacionReporte(
            folio = "PF-101",
            esAgente = false,
            hilo = ConversacionTicket(
                estado = "En proceso",
                comentario = null,
                respuesta = null,
                mensajes = listOf(
                    MensajeTicket(1, "AGENTE", "¿Puedes enviar el comprobante del pago?", null),
                    MensajeTicket(2, "CLIENTE", "Adjunto el comprobante.", "comprobante.pdf")
                )
            ),
            error = null,
            texto = "",
            adjunto = null,
            ocupado = false,
            onVolver = {},
            onActualizar = {},
            onTexto = {},
            onGuardar = { _, _ -> },
            onEnviar = {}
        )
    }
}
