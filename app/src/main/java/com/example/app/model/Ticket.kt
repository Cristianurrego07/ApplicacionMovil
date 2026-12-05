package com.example.app.model

data class AdjuntoTicket(val nombre: String, val contenido: String)

data class MensajeTicket(val id: Long, val autor: String, val texto: String?, val nombreArchivo: String?)

data class ConversacionTicket(
    val estado: String,
    val comentario: String?,
    val respuesta: String?,
    val mensajes: List<MensajeTicket>
)
