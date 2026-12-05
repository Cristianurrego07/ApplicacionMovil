package com.example.app.ui.components

import android.provider.OpenableColumns
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.app.model.AdjuntoTicket
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SelectorAdjunto(adjunto: AdjuntoTicket?, ocupado: Boolean, onSeleccionar: (AdjuntoTicket?) -> Unit,
                    onError: (String) -> Unit) {
    val resolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            try {
                val documento = withContext(Dispatchers.IO) {
                    val nombre = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                        ?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "Documento"
                    val limite = 5 * 1024 * 1024
                    val archivo = resolver.openInputStream(uri)?.use { entrada ->
                        val salida = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        while (true) {
                            val cantidad = entrada.read(buffer)
                            if (cantidad < 0) break
                            if (salida.size() + cantidad > limite) throw IOException("El documento supera los 5 MB")
                            salida.write(buffer, 0, cantidad)
                        }
                        salida.toByteArray()
                    }
                    if (archivo == null || archivo.isEmpty()) throw IOException("El documento está vacío")
                    AdjuntoTicket(nombre.take(180), Base64.encodeToString(archivo, Base64.NO_WRAP))
                }
                onSeleccionar(documento)
            } catch (error: IOException) {
                onError(error.message ?: "No se pudo leer el documento")
            } catch (_: SecurityException) {
                onError("No se pudo acceder al documento")
            }
        }
    }
    TextButton(enabled = !ocupado, onClick = { selector.launch(arrayOf("*/*")) }) {
        Text(if (adjunto == null) "Adjuntar documento (hasta 5 MB)" else "Cambiar documento")
    }
    if (adjunto == null) {
        Text(
            "En Archivos, usa Atrás de Android para volver sin adjuntar.",
            style = MaterialTheme.typography.bodySmall
        )
    } else {
        Text(adjunto.nombre)
        TextButton(enabled = !ocupado, onClick = { onSeleccionar(null) }) { Text("Quitar documento") }
    }
}
