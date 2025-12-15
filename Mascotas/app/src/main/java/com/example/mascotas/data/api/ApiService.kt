package com.example.mascotas.data.api

import com.example.mascotas.data.api.models.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/clientlogin")
    suspend fun loginDueno(@Body solicitud: SolicitudLogin): Response<RespuestaLoginDueno>

    @POST("auth/clientregister")
    suspend fun registroDueno(@Body solicitud: SolicitudRegistroDueno): Response<RespuestaExito>

    @POST("auth/walkerlogin")
    suspend fun loginPaseador(@Body solicitud: SolicitudLogin): Response<RespuestaLoginPaseador>

    @POST("auth/walkerregister")
    suspend fun registroPaseador(@Body solicitud: SolicitudRegistroPaseador): Response<RespuestaExito>

    @GET("me")
    suspend fun obtenerUsuarioActual(): Response<UsuarioActual>


    @GET("pets")
    suspend fun obtenerMascotas(): Response<List<Mascota>>

    @POST("pets")
    suspend fun crearMascota(@Body solicitud: SolicitudMascota): Response<Mascota>

    @PUT("pets/{id}")
    suspend fun actualizarMascota(
        @Path("id") id: Int,
        @Body solicitud: SolicitudMascota
    ): Response<Mascota>

    @DELETE("pets/{id}")
    suspend fun eliminarMascota(@Path("id") id: Int): Response<RespuestaExito>

    @Multipart
    @POST("pets/{id}/photo")
    suspend fun subirFotoMascota(
        @Path("id") id: Int,
        @Part photo: MultipartBody.Part
    ): Response<Mascota>


    @POST("walkers/nearby")
    suspend fun obtenerPaseadoresCercanos(
        @Body ubicacion: SolicitudUbicacion
    ): Response<List<Paseador>>

    @GET("walkers/{id}")
    suspend fun obtenerPaseador(@Path("id") id: Int): Response<Paseador>

    @POST("walkers/availability")
    suspend fun actualizarDisponibilidad(
        @Body disponibilidad: SolicitudDisponibilidad
    ): Response<RespuestaExito>

    @POST("walkers/location")
    suspend fun enviarUbicacionPaseador(
        @Body ubicacion: SolicitudUbicacion
    ): Response<RespuestaExito>

    @Multipart
    @POST("walkers/photo")
    suspend fun subirFotoPaseador(
        @Part photo: MultipartBody.Part
    ): Response<UsuarioActual>


    @GET("walks")
    suspend fun obtenerPaseos(): Response<List<Paseo>>

    @GET("walks/pending")
    suspend fun obtenerPaseosPendientes(): Response<List<Paseo>>

    @GET("walks/accepted")
    suspend fun obtenerPaseosAceptados(): Response<List<Paseo>>

    @GET("walks/{id}")
    suspend fun obtenerPaseo(@Path("id") id: Int): Response<Paseo>

    @POST("walks")
    suspend fun crearPaseo(@Body solicitud: SolicitudPaseo): Response<Paseo>

    @POST("walks/{id}/accept")
    suspend fun aceptarPaseo(@Path("id") id: Int): Response<Paseo>

    @POST("walks/{id}/reject")
    suspend fun rechazarPaseo(@Path("id") id: Int): Response<Paseo>

    @POST("walks/{id}/start")
    suspend fun iniciarPaseo(@Path("id") id: Int): Response<Paseo>

    @POST("walks/{id}/end")
    suspend fun finalizarPaseo(@Path("id") id: Int): Response<Paseo>

    @Multipart
    @POST("walks/{id}/photo")
    suspend fun subirFotoPaseo(
        @Path("id") id: Int,
        @Part photo: MultipartBody.Part
    ): Response<FotoPaseo>

    @GET("walks/{id}/photos")
    suspend fun obtenerFotosPaseo(@Path("id") id: Int): Response<List<FotoPaseo>>

    @POST("walks/{id}/review")
    suspend fun crearReview(
        @Path("id") id: Int,
        @Body solicitud: SolicitudReview
    ): Response<Review>


    @GET("reviews")
    suspend fun obtenerReviews(): Response<List<Review>>

    @GET("reviews/{id}")
    suspend fun obtenerReview(@Path("id") id: Int): Response<Review>


    @GET("addresses")
    suspend fun obtenerDirecciones(): Response<List<Direccion>>

    @POST("addresses")
    suspend fun crearDireccion(@Body solicitud: SolicitudDireccion): Response<Direccion>

    @DELETE("addresses/{id}")
    suspend fun eliminarDireccion(@Path("id") id: Int): Response<RespuestaExito>

    @Multipart
    @POST("owners/photo")
    suspend fun subirFotoDueno(
        @Part photo: MultipartBody.Part
    ): Response<UsuarioActual>
}