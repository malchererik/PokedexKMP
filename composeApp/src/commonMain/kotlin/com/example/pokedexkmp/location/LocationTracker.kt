package com.example.pokedexkmp.location

import androidx.compose.runtime.Composable

// Define a estrutura do nosso rastreador para todas as plataformas
expect class LocationTracker {
    suspend fun getCurrentLocation(): Pair<Double, Double>?
}

// Uma função para facilitar a injeção desse rastreador nas telas do Compose
@Composable
expect fun rememberLocationTracker(): LocationTracker