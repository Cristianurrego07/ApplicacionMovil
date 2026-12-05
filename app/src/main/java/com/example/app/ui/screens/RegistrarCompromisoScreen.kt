package com.example.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app.R
import com.example.app.data.remote.Resultado
import com.example.app.model.ClienteParaCompromiso
import com.example.app.validacion.Validaciones
import com.example.app.ui.components.BotonPrincipal
import com.example.app.ui.components.CampoTexto
import com.example.app.viewmodel.CompromisoEjecutivoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarCompromisoScreen(
    cargarClientes: suspend () -> Resultado<List<ClienteParaCompromiso>>,
    onVolver: () -> Unit,
    onGuardar: suspend (String, String, Int, String, String) -> Boolean,
    vm: CompromisoEjecutivoViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    var guardando by remember { mutableStateOf(false) }
    var selectorAbierto by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar compromiso") },
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onVolver),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { espacio ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacio)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { selectorAbierto = true },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(vm.clienteSeleccionado?.nombre ?: "Seleccionar cliente")
            }
            CampoTexto(
                valor = vm.rut,
                etiqueta = "RUT del cliente",
                ejemplo = "Ej. 12.345.678-5",
                alCambiar = vm::cambiarRut,
                error = vm.errorRut
            )
            CampoTexto(
                valor = vm.concepto,
                etiqueta = "Concepto",
                ejemplo = "Ej. Matrícula",
                alCambiar = {
                    vm.concepto = it
                    vm.errorConcepto = null
                    vm.errorGeneral = null
                },
                error = vm.errorConcepto
            )
            CampoTexto(
                valor = vm.monto,
                etiqueta = "Monto total",
                ejemplo = "Ej. 150000",
                alCambiar = {
                    vm.monto = it
                    vm.errorMonto = null
                },
                error = vm.errorMonto
            )
            CampoTexto(
                valor = vm.vencimiento,
                etiqueta = "Primer vencimiento (DD/MM/AAAA)",
                ejemplo = "Ej. 15/03/2027",
                alCambiar = {
                    vm.vencimiento = it
                    vm.errorFecha = null
                },
                error = vm.errorFecha
            )
            CampoTexto(
                valor = vm.totalCuotas,
                etiqueta = "Cantidad de cuotas (opcional)",
                ejemplo = "Ej. 3",
                alCambiar = {
                    vm.totalCuotas = it
                    vm.errorTotalCuotas = null
                },
                error = vm.errorTotalCuotas
            )
            vm.errorGeneral?.let { mensaje ->
                Text(mensaje)
            }
            BotonPrincipal(
                texto = if (guardando) "Guardando…" else "Registrar compromiso",
                enabled = !guardando,
                onClick = {
                    guardando = true
                    scope.launch {
                        try {
                            if (vm.guardar(onGuardar)) onVolver()
                        } finally {
                            guardando = false
                        }
                    }
                }
            )
        }
    }
    if (selectorAbierto) {
        SelectorClienteCompromiso(
            cargarClientes = cargarClientes,
            onSeleccionar = {
                vm.seleccionarCliente(it)
                selectorAbierto = false
            },
            onCerrar = { selectorAbierto = false }
        )
    }
}

@Composable
private fun SelectorClienteCompromiso(
    cargarClientes: suspend () -> Resultado<List<ClienteParaCompromiso>>,
    onSeleccionar: (ClienteParaCompromiso) -> Unit,
    onCerrar: () -> Unit
) {
    var busqueda by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf<Resultado<List<ClienteParaCompromiso>>?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { resultado = cargarClientes() }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Seleccionar cliente") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(
                    valor = busqueda,
                    etiqueta = "Nombre o RUT",
                    ejemplo = "Ej. Pedro o 12.345.678-5",
                    alCambiar = { busqueda = it }
                )
                when (val carga = resultado) {
                    null -> CircularProgressIndicator()
                    is Resultado.Error -> {
                        Text(carga.mensaje, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = {
                            resultado = null
                            scope.launch { resultado = cargarClientes() }
                        }) { Text("Reintentar") }
                    }
                    is Resultado.Ok -> {
                        val texto = busqueda.trim()
                        val rut = Validaciones.normalizarRut(texto)
                        val clientes = carga.dato.filter {
                            it.nombre.contains(texto, ignoreCase = true) ||
                                (rut.isNotBlank() && Validaciones.normalizarRut(it.rut).contains(rut))
                        }
                        if (clientes.isEmpty()) {
                            Text(if (texto.isEmpty()) "Todavía no hay clientes registrados."
                                else "No hay clientes que coincidan con la búsqueda.")
                        } else {
                            LazyColumn(Modifier.heightIn(max = 300.dp)) {
                                items(clientes, key = { it.rut }) { cliente ->
                                    ListItem(
                                        headlineContent = { Text(cliente.nombre) },
                                        supportingContent = { Text(cliente.rut) },
                                        modifier = Modifier.clickable { onSeleccionar(cliente) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun RegistrarCompromisoPreview() {
    com.example.app.ui.theme.AppThemePreview {
        RegistrarCompromisoScreen(
            cargarClientes = { Resultado.Ok(listOf(ClienteParaCompromiso("12.345.678-5", "Pedro Pérez"))) },
            onVolver = {},
            onGuardar = { _, _, _, _, _ -> false },
            vm = CompromisoEjecutivoViewModel()
        )
    }
}
