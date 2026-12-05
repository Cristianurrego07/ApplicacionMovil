package com.example.app.data.remote

import com.example.app.model.ClienteParaCompromiso

import com.example.app.model.Servicio
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UsuariosApi {
    @POST("api/usuarios/agentes") suspend fun registrarAgente(@Body req: RegistroUsuarioRequest): UsuarioDto
    @GET("api/usuarios/sesion") suspend fun sesion(): Map<String, Any>
    @POST("api/usuarios/login") suspend fun login(@Body req: LoginRequest): retrofit2.Response<UsuarioDto>
    @POST("api/usuarios") suspend fun registrar(@Body req: RegistroUsuarioRequest): UsuarioDto
    @GET("api/usuarios") suspend fun listar(): List<UsuarioDto>
    @GET("api/usuarios/clientes-para-compromiso") suspend fun clientesParaCompromiso(): List<ClienteParaCompromiso>
    @GET("api/usuarios/buscar") suspend fun buscar(@Query("texto") texto: String): List<UsuarioDto>
    @GET("api/usuarios/rol/{rolId}") suspend fun listarPorRol(@Path("rolId") rolId: Long): List<UsuarioDto>
    @GET("api/usuarios/{id}") suspend fun obtener(@Path("id") id: Long): UsuarioDto
    @PUT("api/usuarios/{id}") suspend fun actualizar(@Path("id") id: Long, @Body req: ActualizarUsuarioRequest): UsuarioDto
    @PUT("api/usuarios/{id}/avatar") suspend fun actualizarAvatar(@Path("id") id: Long, @Body req: AvatarRequest): UsuarioDto
    @PUT("api/usuarios/{id}/contrasena") suspend fun cambiarContrasena(@Path("id") id: Long, @Body req: CambiarContrasenaRequest): MensajeDto
    @DELETE("api/usuarios/{id}") suspend fun eliminar(@Path("id") id: Long)

    @GET("api/roles") suspend fun roles(): List<RolDto>

    @POST("api/usuarios/recuperar/solicitar") suspend fun solicitarCodigo(@Body req: SolicitarCodigoRequest): SolicitudCodigoDto
    @POST("api/usuarios/recuperar/verificar") suspend fun verificarCodigo(@Body req: VerificarCodigoRequest): MensajeDto
    @POST("api/usuarios/recuperar/restablecer") suspend fun restablecer(@Body req: RestablecerContrasenaRequest): MensajeDto
}

interface CobranzaApi {
    @GET("api/cobranza/ejecutivos/{id}/compromisos")
    suspend fun compromisosEjecutivo(@Path("id") id: Long): List<CompromisoDto>

    @GET("api/cobranza/ejecutivos/{id}/montos-pagados")
    suspend fun montosPagadosEjecutivo(@Path("id") id: Long): Map<String, Int>

    @POST("api/cobranza/ejecutivos/{id}/compromisos")
    suspend fun registrarCompromisoEjecutivo(
        @Path("id") id: Long, @Body solicitud: RegistroCompromisoEjecutivoRequest
    ): List<CompromisoDto>

    @PATCH("api/cobranza/ejecutivos/{id}/compromisos/{folio}/cuota")
    suspend fun editarCuotaEjecutivo(@Path("id") id: Long, @Path("folio") folio: String,
        @Body solicitud: EditarCuotaEjecutivoRequest): CompromisoDto

    @PATCH("api/cobranza/ejecutivos/{id}/compromisos/{folio}/anulacion")
    suspend fun anularCompromisoEjecutivo(@Path("id") id: Long, @Path("folio") folio: String,
        @Body solicitud: AnularCompromisoEjecutivoRequest): CompromisoDto

    @GET("api/cobranza/servicios")
    suspend fun servicios(@Query("usuarioId") usuarioId: Long): List<Servicio>

    @POST("api/cobranza/servicios")
    suspend fun asociarServicio(@Body solicitud: AsociarServicioRequest): Servicio

    @POST("api/cobranza/compromisos/{folio}/cuotas")
    suspend fun crearCuotas(@Path("folio") folio: String, @Body solicitud: PlanCuotasRequest): List<CompromisoDto>

    @POST("api/cobranza/compromisos/{folio}/cuotas/aplazamiento")
    suspend fun aplazarCuota(@Path("folio") folio: String, @Body solicitud: AplazamientoRequest): List<CompromisoDto>

    @GET("api/cobranza/agente/compromisos") suspend fun compromisosAgente(): List<CompromisoDto>

    @GET("api/cobranza/compromisos")
    suspend fun compromisos(@Query("usuarioId") usuarioId: Long? = null, @Query("estado") estado: String? = null): List<CompromisoDto>

    @GET("api/cobranza/compromisos/{folio}") suspend fun compromiso(@Path("folio") folio: String): CompromisoDto
    @DELETE("api/cobranza/compromisos/{folio}") suspend fun eliminar(@Path("folio") folio: String)
    @POST("api/cobranza/compromisos/{folio}/pago") suspend fun pagar(@Path("folio") folio: String, @Body req: PagoRequest): ComprobanteDto
    @PATCH("api/cobranza/compromisos/{folio}/revision") suspend fun marcarEnRevision(@Path("folio") folio: String): CompromisoDto

    @GET("api/cobranza/comprobantes") suspend fun comprobantes(@Query("usuarioId") usuarioId: Long): List<ComprobanteDto>
    @GET("api/cobranza/comprobantes/folio/{folio}") suspend fun comprobantePorFolio(@Path("folio") folio: String): ComprobanteDto
}

interface HabitoApi {
    @GET("api/habito/avisos") suspend fun avisos(@Query("usuarioId") usuarioId: Long): List<AvisoDto>
    @GET("api/habito/recomendaciones") suspend fun recomendaciones(@Query("usuarioId") usuarioId: Long): List<RecomendacionDto>
    @GET("api/habito/reconocimientos") suspend fun reconocimientos(@Query("usuarioId") usuarioId: Long): List<ReconocimientoDto>
    @GET("api/habito/reconocimientos/catalogo") suspend fun catalogo(@Query("usuarioId") usuarioId: Long): List<CatalogoReconocimientoDto>
    @GET("api/habito/preferencias/{usuarioId}") suspend fun preferencias(@Path("usuarioId") usuarioId: Long): PreferenciaDto
    @PUT("api/habito/preferencias/{usuarioId}") suspend fun guardarPreferencias(@Path("usuarioId") usuarioId: Long, @Body req: PreferenciaRequest): PreferenciaDto
    @POST("api/habito/pagos") suspend fun registrarPago(@Body req: PagoHabitoRequest): RegistroPagoDto
    @GET("api/habito/pagos") suspend fun pagos(@Query("usuarioId") usuarioId: Long): List<PagoHabitoDto>
    @GET("api/habito/estadisticas/{usuarioId}") suspend fun estadisticas(@Path("usuarioId") usuarioId: Long): EstadisticaDto
}

interface ReportesApi {
    @POST("api/reportes/tickets") suspend fun registrar(@Body req: AperturaTicket): ReporteDto
    @GET("api/reportes/{folio}/mensajes")
    suspend fun conversacion(@Path("folio") folio: String): com.example.app.model.ConversacionTicket
    @POST("api/reportes/{folio}/mensajes")
    suspend fun enviar(@Path("folio") folio: String, @Body mensaje: EntradaTicket)
    @GET("api/reportes/{folio}/mensajes/{id}/adjunto")
    suspend fun adjunto(@Path("folio") folio: String, @Path("id") id: Long): okhttp3.ResponseBody
    @GET("api/reportes")
    suspend fun listar(@Query("usuarioId") usuarioId: Long? = null, @Query("estado") estado: String? = null): List<ReporteDto>
    @GET("api/reportes/resumen") suspend fun resumen(): ResumenReportesDto
    @GET("api/reportes/motivos") suspend fun motivos(): List<String>
    @GET("api/reportes/{folio}") suspend fun obtener(@Path("folio") folio: String): ReporteDto
    @PATCH("api/reportes/{folio}/tomar") suspend fun tomar(@Path("folio") folio: String): ReporteDto
    @PATCH("api/reportes/{folio}/resolver") suspend fun resolver(@Path("folio") folio: String, @Body req: ResolucionReporteRequest): ReporteDto
}
