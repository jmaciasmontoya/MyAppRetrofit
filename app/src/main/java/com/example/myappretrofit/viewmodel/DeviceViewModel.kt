package com.example.myappretrofit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myappretrofit.model.Device
import com.example.myappretrofit.network.RetrofitClient
import com.example.myappretrofit.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Sealed Class (Clase Sellada) para manejar los distintos estados de la interfaz en Compose.
 * Esto representa los posibles escenarios que nuestra vista (Screen) necesita pintar.
 */
sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val items: List<Device>) : UiState()
    data class Error(val message: String) : UiState()
}

/**
 * El ViewModel es responsable de preparar los datos para la UI. Permite que la vista
 * sobreviva a cambios de configuración (como girar la pantalla).
 * Comunica interactividad de usuario hacia el Repositorio (Capa de datos).
 */
class DeviceViewModel : ViewModel() {

    // Instanciamos el repositorio que creará sus peticiones llamando al retrofit configurado.
    private val repository = DeviceRepository(RetrofitClient.apiService)

    // Un StateFlow funciona muy parecido a LiveData, pero adaptado modernamente a Coroutines.
    // _uiState es privado para que solo el ViewModel lo modifique.
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    // uiState es público pero de solo lectura para la vista de Jetpack Compose.
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // Variable temporal para recordar las tarjetas descargadas para simulacion inmediata tras POST
    private val currentDevicesList = mutableListOf<Device>()

    init {
        // Al iniciar el ViewModel cargamos la lista por defecto
        fetchDevices()
    }

    /**
     * READ: Ejecuta la obtención de dispositivos con corutinas.
     */
    fun fetchDevices() {
        // viewModelScope es un bloque de corutinas atado al lifecycle del ViewModel.
        // Cuando el ViewModel se elimina, todas las corutinas de su Scope se cancelan.
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val result = repository.getDevices()
            result.onSuccess { devices ->
                currentDevicesList.clear()
                currentDevicesList.addAll(devices)
                _uiState.value = UiState.Success(currentDevicesList.toList())
            }.onFailure { exception ->
                _uiState.value = UiState.Error(exception.message ?: "Error desconocido")
            }
        }
    }

    /**
     * CREATE / POST
     */
    fun createDevice(newDevice: Device) {
        viewModelScope.launch {
            val previousState = _uiState.value
            _uiState.value = UiState.Loading
            val result = repository.createDevice(newDevice)
            
            result.onSuccess { createdDevice ->
                // Lo agregamos a nuestra lista local y disparamos Nuevo éxito
                currentDevicesList.add(0, createdDevice)
                _uiState.value = UiState.Success(currentDevicesList.toList())
            }.onFailure { exception ->
                _uiState.value = UiState.Error(exception.message ?: "Error al intentar crear")
                // Se restaura lista en caso de error para que haya feedback al usuario
                if(previousState is UiState.Success) {
                    _uiState.value = previousState 
                }
            }
        }
    }

    /**
     * UPDATE / PUT
     */
    fun updateDevice(deviceId: String, updatedDevice: Device) {
        viewModelScope.launch {
            val previousState = _uiState.value
            _uiState.value = UiState.Loading
            
            val result = repository.updateDevice(deviceId, updatedDevice)
            result.onSuccess { 
                // Buscamos el objeto y lo reemplazamos por el actualizado localmente.
                val index = currentDevicesList.indexOfFirst { it.id == deviceId }
                if (index != -1) {
                    currentDevicesList[index] = updatedDevice
                }
                _uiState.value = UiState.Success(currentDevicesList.toList())
            }.onFailure { exception ->
                _uiState.value = UiState.Error(exception.message ?: "Error al actualizar")
                if(previousState is UiState.Success) { _uiState.value = previousState }
            }
        }
    }

    /**
     * DELETE / DELETE
     */
    fun deleteDevice(deviceId: String) {
        viewModelScope.launch {
            val previousState = _uiState.value
            _uiState.value = UiState.Loading
            
            val result = repository.deleteDevice(deviceId)
            result.onSuccess {
                // Removemos el objeto usando local cache memory para dar respuesta rápida.
                currentDevicesList.removeAll { it.id == deviceId }
                _uiState.value = UiState.Success(currentDevicesList.toList())
            }.onFailure { exception ->
                _uiState.value = UiState.Error(exception.message ?: "Error al eliminar")
                if(previousState is UiState.Success) { _uiState.value = previousState }
            }
        }
    }

}
