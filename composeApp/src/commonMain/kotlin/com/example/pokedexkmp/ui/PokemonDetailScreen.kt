package com.example.pokedexkmp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.pokedexkmp.data.Pokemon
import com.example.pokedexkmp.data.PokeApiClient
import com.example.pokedexkmp.data.PokemonStat
import com.example.pokedexkmp.hardware.rememberCameraManager
import com.example.pokedexkmp.hardware.rememberImageStorageManager
import com.example.pokedexkmp.location.rememberLocationTracker
import kotlinx.coroutines.launch

@Composable
fun PokemonDetailScreen(
    pokemon: Pokemon?,
    onBackClick: () -> Unit,
    // Note a nova assinatura: agora passamos lat, lng e photoPath!
    onAddToTeam: (Pokemon, Double, Double, String) -> Unit,
    isPokemonInTeam: (Int) -> Boolean
) {
    var pokemonApi by remember { mutableStateOf<Pokemon?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isCapturing by remember { mutableStateOf(false) }
    val apiClient = remember { PokeApiClient() }
    val coroutineScope = rememberCoroutineScope()

    //  Inicializando Hardware
    val locationTracker = rememberLocationTracker()
    val storageManager = rememberImageStorageManager()

    val cameraManager = rememberCameraManager { imageBytes ->
        if (imageBytes != null && pokemon != null) {
            coroutineScope.launch {
                isCapturing = true
                //  Pega o GPS
                val location = locationTracker.getCurrentLocation()
                val lat = location?.first ?: 0.0
                val lng = location?.second ?: 0.0

                //  Salva a Imagem no disco
                val fileName = "pokemon_${pokemon.id}_${System.currentTimeMillis()}.jpg"
                val photoPath = storageManager.saveImage(imageBytes, fileName)

                //  Salva no Banco de Dados
                onAddToTeam(pokemon, lat, lng, photoPath)
                isCapturing = false
            }
        } else {
            isCapturing = false
        }
    }

    LaunchedEffect(pokemon?.id) {
        if (pokemon != null) {
            isLoading = true
            try {
                val apiData = apiClient.getPokemonDetails(pokemon.id)
                pokemonApi = Pokemon(
                    id = apiData.id,
                    name = apiData.name,
                    imageUrl = apiData.sprites.other?.officialArtwork?.frontDefault ?: pokemon.imageUrl,
                    types = apiData.types.map { it.type.name },
                    height = apiData.height,
                    weight = apiData.weight,
                    stats = apiData.stats.map { PokemonStat(it.stat.name, it.baseStat) },
                    description = "Dados extraídos em Tempo Real da PokeAPI!"
                )
            } catch (e: Exception) {
                pokemonApi = pokemon
            } finally {
                isLoading = false
            }
        }
    }

    val currentPokemon = pokemonApi ?: pokemon

    if (currentPokemon == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Pokémon não encontrado.") }
        return
    }

    if (isLoading || isCapturing) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color(0xFFE57373))
                Spacer(modifier = Modifier.height(16.dp))
                Text(if (isCapturing) "Registrando Captura e GPS..." else "Buscando na PokeAPI...")
            }
        }
        return
    }

    val mainColor = getPokemonTypeColor(currentPokemon.types.firstOrNull() ?: "normal")
    val isInTeam = isPokemonInTeam(currentPokemon.id)

    Column(modifier = Modifier.fillMaxSize().background(mainColor)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) { Text("⬅️", fontSize = 24.sp) }
            Text("POKÉDEX", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(start = 16.dp))
        }

        Box(modifier = Modifier.fillMaxWidth().height(250.dp), contentAlignment = Alignment.Center) {
            AsyncImage(model = currentPokemon.imageUrl, contentDescription = currentPokemon.name, modifier = Modifier.size(220.dp))
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(24.dp).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = currentPokemon.name.capitalizePokemonName(), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        if (!isInTeam) {
                            isCapturing = true
                            cameraManager.launchCamera() // ABRE A CÂMERA AQUI!
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isInTeam) Color.Gray else mainColor
                    ),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text(
                        text = if (isInTeam) "JÁ CAPTURADO" else "📸 CAPTURAR COM FOTO",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}