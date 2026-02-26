package com.example.myappretrofit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.myappretrofit.ui.MainScreen
import com.example.myappretrofit.viewmodel.DeviceViewModel

/**
 * MainActivity: El punto de entrada a nuestra aplicación de Android.
 */
class MainActivity : ComponentActivity() {

    // Inicializamos nuestro ViewModel especial
    private val deviceViewModel: DeviceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // setContent es de Jetpack Compose y reemplaza a los viejos setContentView(R.layout.activity_main)
        setContent {
            // MaterialTheme permite envolver nuestra UI con colores y tipografías predeterminados.
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Llamamos a nuestra pantalla principal pasando el ViewModel
                    MainScreen(viewModel = deviceViewModel)
                }
            }
        }
    }
}
