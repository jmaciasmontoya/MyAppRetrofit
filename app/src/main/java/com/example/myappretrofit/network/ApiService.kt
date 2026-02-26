package com.example.myappretrofit.network

import com.example.myappretrofit.model.Device
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Interfaz que define las operaciones de la API RESTful (CRUD) utilizando Retrofit.
 * Aquí están todas las definiciones de @GET, @POST, @PUT y @DELETE.
 *
 * NOTA: Cada función está marcada como "suspend". Esto significa que son 
 * "Coroutines" (Rutinas asíncronas de Kotlin), lo que permite que se ejecuten
 * en segundo plano sin congelar la pantalla (Main Thread) de la app.
 */
interface ApiService {

    /**
     * READ: (GET)
     * Obtiene una lista de elementos desde "https://api.restful-api.dev/objects"
     * En este caso la API devuelve muchísimos, pero podemos usarlos.
     */
    @GET("objects")
    suspend fun getAllDevices(): Response<List<Device>>

    /**
     * CREATE: (POST)
     * Envía un nuevo objeto Device a la API para guardarlo.
     * La API generará un 'id' automáticamente y devolverá el objeto creado con ese ID.
     */
    @POST("objects")
    suspend fun createDevice(@Body device: Device): Response<Device>

    /**
     * UPDATE: (PUT)
     * Actualiza un dispositivo existente pasando su ID en la URL (ej. /objects/ff8081...).
     * Requiere el ID en la URL y el objeto modificado en el cuerpo (@Body).
     */
    @PUT("objects/{id}")
    suspend fun updateDevice(
        @Path("id") id: String, 
        @Body device: Device
    ): Response<Device>

    /**
     * DELETE: (DELETE)
     * Elimina un dispositivo existente pasando su ID en la URL.
     * La API devuelve un mensaje detallando la eliminación.
     */
    @DELETE("objects/{id}")
    suspend fun deleteDevice(@Path("id") id: String): Response<Map<String, String>>
}
