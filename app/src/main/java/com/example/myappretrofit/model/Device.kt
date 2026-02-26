package com.example.myappretrofit.model

import com.google.gson.annotations.SerializedName

/**
 * Modelo de datos principal de la aplicación que interactúa con la API restful-api.dev.
 * 
 * La API recibe y envía JSON con el siguiente formato base:
 * {
 *   "id": "ff808181932badb601933a08c02f1a66",
 *   "name": "Apple MacBook Pro 16",
 *   "data": { ... }
 * }
 */
data class Device(
    // El ID es generado por la API cuando realizamos un POST.
    // Para creaciones nuevas desde la app, podemos enviar null.
    @SerializedName("id")
    val id: String? = null,

    // Nombre principal del dispositivo.
    @SerializedName("name")
    val name: String,

    // Objeto anidado "data" que contiene atributos extra.
    // En restful-api.dev este objeto es dinámico, aquí definimos algunas propiedades
    // de ejemplo para visualizar en la UI de Android.
    @SerializedName("data")
    val data: DeviceData? = null
)

/**
 * Representa el bloque "data" dentro del JSON de Device.
 */
data class DeviceData(
    @SerializedName("color")
    val color: String? = null,

    @SerializedName("capacity")
    val capacity: String? = null,

    @SerializedName("price")
    val price: Double? = null
)
