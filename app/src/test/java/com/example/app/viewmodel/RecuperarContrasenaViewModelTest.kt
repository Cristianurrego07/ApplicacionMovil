package com.example.app.viewmodel

import org.junit.Test

class RecuperarContrasenaViewModelTest {
    @Test
    fun visibilidadDeClaveYConfirmacionEsIndependiente() {
        val formulario = RecuperarContrasenaViewModel()
        formulario.onAlternarVisibilidad()
        org.junit.Assert.assertTrue(formulario.uiState.value.contrasenaVisible)
        org.junit.Assert.assertFalse(formulario.uiState.value.confirmacionVisible)

        formulario.onAlternarVisibilidadConfirmacion()
        formulario.onAlternarVisibilidad()
        org.junit.Assert.assertFalse(formulario.uiState.value.contrasenaVisible)
        org.junit.Assert.assertTrue(formulario.uiState.value.confirmacionVisible)
    }
}
