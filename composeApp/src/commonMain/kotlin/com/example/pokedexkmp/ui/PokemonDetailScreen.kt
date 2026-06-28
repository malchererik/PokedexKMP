package com.example.pokedexkmp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.pokedexkmp.hardware.rememberPermissionManager
import com.example.pokedexkmp.location.rememberLocationTracker
import kotlinx.coroutines.launch

@Composable
fun PokemonDetailScreen(
    pokemon: Pokemon?,
    onBackClick: () -> Unit,
    onAddToTeam: (Pokemon, Double, Double, String) -> Unit,
    isPokemonInTeam: (Int) -> Boolean
) {
    var pokemonApi by remember { mutableStateOf<Pokemon?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isCapturing by remember { mutableStateOf(false) }
    var showPermissionDeniedDialog by remember { mutableStateOf(false) }

    val apiClient = remember { PokeApiClient() }
    val coroutineScope = rememberCoroutineScope()

    // 1. A correção: Definimos quem é o Pokémon atual ANTES de abrir a câmara
    val currentPokemon = pokemonApi ?: pokemon

    // --- SETUP DO HARDWARE E PERMISSÕES ---
    val locationTracker = rememberLocationTracker()
    val storageManager = rememberImageStorageManager()

    val cameraManager = rememberCameraManager { imageBytes ->
        if (imageBytes != null && currentPokemon != null) {
            coroutineScope.launch {
                isCapturing = true

                val location = locationTracker.getCurrentLocation()
                val lat = location?.first ?: 0.0
                val lng = location?.second ?: 0.0

                val fileName = "pokemon_captura_${currentPokemon.id}.jpg"
                val photoPath = storageManager.saveImage(imageBytes, fileName)

                onAddToTeam(currentPokemon, lat, lng, photoPath)
                isCapturing = false
            }
        } else {
            isCapturing = false
        }
    }

    val permissionManager = rememberPermissionManager(
        onPermissionGranted = {
            isCapturing = true
            cameraManager.launchCamera()
        },
        onPermissionDenied = {
            showPermissionDeniedDialog = true
        }
    )

    // --- CARREGAMENTO DA API ---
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

    if (currentPokemon == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Pokémon não encontrado.") }
        return
    }

    if (isLoading || isCapturing) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color(0xFFE57373))
                Spacer(modifier = Modifier.height(16.dp))
                Text(if (isCapturing) "A registar Captura e GPS..." else "A pesquisar na PokeAPI...")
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    Text(text = currentPokemon.id.formatPokemonNumber(), fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text(text = "H: ${currentPokemon.height / 10.0} m", color = Color.Gray)
                    Text(text = "W: ${currentPokemon.weight / 10.0} kg", color = Color.Gray)
                }

                Text(text = currentPokemon.name.capitalizePokemonName(), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 12.dp)) {
                    currentPokemon.types.forEach { type ->
                        Box(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(getPokemonTypeColor(type)).padding(horizontal = 16.dp, vertical = 6.dp)) {
                            Text(text = translateType(type), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth().background(Color(0xFFF5F5F5), RoundedCornerShape(16.dp)).padding(16.dp)) {
                    Text("Status Base", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 8.dp))
                    currentPokemon.stats.forEach { stat ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(text = translateStat(stat.name), modifier = Modifier.weight(0.25f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(text = stat.value.toString(), modifier = Modifier.weight(0.15f), fontSize = 14.sp, textAlign = TextAlign.End)
                            Spacer(modifier = Modifier.width(8.dp))
                            LinearProgressIndicator(
                                progress = { stat.value / 150f },
                                modifier = Modifier.weight(0.6f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = getStatColor(stat.name), trackColor = Color(0xFFE0E0E0),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(text = currentPokemon.description, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = Color.DarkGray)

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (!isInTeam) {
                            permissionManager.askPermissions()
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

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showPermissionDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDeniedDialog = false },
            title = { Text("Permissão Necessária") },
            text = { Text("Para capturar o Pokémon na Pokédex, precisamos de acesso à sua Câmera e GPS para registar o local exato da captura") },
            confirmButton = {
                Button(onClick = { showPermissionDeniedDialog = false }) { Text("Entendi") }
            }
        )
    }
}