package com.example.myappretrofit.repository

import com.example.myappretrofit.model.Device
import com.example.myappretrofit.network.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * El Repositorio es una capa de abstracción sobre las fuentes de datos (en este caso Retrofit).
 * Su responsabilidad no es la lógica de negocio, sino obtener o enviar datos de forma ordenada
 * hacia y desde la API, y manejar las posibles Excepciones o errores de red.
 */
class DeviceRepository(private val apiService: ApiService) {

    /**
     * Operación CREATE.
     * @return Result<Device> : Result es una clase estándar de Kotlin que permite
     * devolver o un "Success" o un "Failure" si ocurre una excepción.
     */
    suspend fun createDevice(device: Device): Result<Device> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createDevice(device)
            if (response.isSuccessful) {
                // Si la petición fue de 200 OK y trae body
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Error: Respuesta vacía o nula del servidor."))
            } else {
                Result.failure(Exception("Error al crear dispositivo: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Operación READ.
     * Obtenemos la lista. Para propósitos educativos, solo traemos los primeros 100 
     * debido al alto volumen de la API pública.
     */
    suspend fun getDevices(): Result<List<Device>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAllDevices()
            if (response.isSuccessful) {
                response.body()?.let {
                    // Tomamos solamente 50 para no saturar la UI al listar (es una API compartida pública)
                    Result.success(it.take(50))
                } ?: Result.failure(Exception("Error: Respuesta vacía."))
            } else {
                Result.failure(Exception("Error al obtener lista g de dispositivos: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Operación UPDATE.
     */
    suspend fun updateDevice(id: String, device: Device): Result<Device> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateDevice(id, device)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Error: Respuesta vacía durante actualización."))
            } else {
                Result.failure(Exception("Error al actualizar dispositivo: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Operación DELETE.
     */
    suspend fun deleteDevice(id: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteDevice(id)
            if (response.isSuccessful) {
                // Si eliminó correctamente, enviamos Success(true)
                Result.success(true)
            } else {
                Result.failure(Exception("Error al eliminar dispositivo: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
