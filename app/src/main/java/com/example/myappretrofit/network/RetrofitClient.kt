package com.example.myappretrofit.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton de configuración para Retrofit.
 * Se encarga de instanciar y proveer el servicio "ApiService".
 */
object RetrofitClient {

    // La URL base obligatoria para todas las peticiones a la API
    private const val BASE_URL = "https://api.restful-api.dev/"

    /**
     * Crea un Interceptor para mostrar en la consola (Logcat) de Android Studio
     * todo lo que entra y sale por red (Cuerpo de peticiones, URL, respuestas).
     * Esto es fundamental para depurar posibles errores en el CRUD.
     */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // Configuramos para que imprima todo el cuerpo del JSON (BODY)
        level = HttpLoggingInterceptor.Level.BODY
    }

    /**
     * Agregamos el Interceptor a un cliente de OkHttp (el motor que usa Retrofit por debajo).
     */
    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    /**
     * Instancia final de Retrofit correctamente configurada.
     */
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // Agregamos Gson para que Retrofit sepa cómo convertir de JSON a Clase Data
            .addConverterFactory(GsonConverterFactory.create()) 
            // Le pasamos el cliente con nuestro Interceptor de Logs
            .client(client) 
            .build()
    }

    /**
     * Exponemos el servicio `ApiService` para que el Repositorio de la app pueda usarlo.
     */
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
