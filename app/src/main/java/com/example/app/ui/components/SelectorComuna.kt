package com.example.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorComuna(ciudad: String, onCiudad: (String) -> Unit) {
    val recursos = LocalContext.current.resources
    val catalogo = remember(recursos) {
        // División Política Administrativa de SUBDERE publicada por IDE MOP.
        recursos.openRawResource(R.raw.comunas_chile).bufferedReader().useLines { lineas ->
            lineas.map { it.substringBefore('|') to it.substringAfter('|') }
                .groupBy({ it.first }, { it.second })
        }
    }
    var region by remember { mutableStateOf(catalogo.entries.firstOrNull { ciudad in it.value }?.key.orEmpty()) }
    MenuUbicacion("Región", region, "Ej. Metropolitana de Santiago", catalogo.keys.toList()) {
        if (it != region) {
            region = it
            onCiudad("")
        }
    }
    MenuUbicacion("Ciudad o comuna", ciudad, "Ej. Santiago", catalogo[region].orEmpty(), onCiudad)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MenuUbicacion(etiqueta: String, valor: String, ejemplo: String, opciones: List<String>,
                          alSeleccionar: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it && opciones.isNotEmpty() }) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            enabled = opciones.isNotEmpty(),
            label = { Text(etiqueta) },
            placeholder = { Text(ejemplo) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(abierto) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
            singleLine = true
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(text = { Text(opcion) }, onClick = {
                    alSeleccionar(opcion)
                    abierto = false
                })
            }
        }
    }
}
