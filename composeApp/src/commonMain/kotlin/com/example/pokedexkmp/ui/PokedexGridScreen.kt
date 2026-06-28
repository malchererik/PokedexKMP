package com.example.pokedexkmp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.pokedexkmp.hardware.rememberCameraManager
import com.example.pokedexkmp.hardware.rememberImageStorageManager
import com.example.pokedexkmp.hardware.rememberPermissionManager
import com.example.pokedexkmp.location.rememberLocationTracker
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokedexGridScreen(
    pokemons: List<Pokemon>,
    onPokemonClick: (Int) -> Unit,
    // Assinatura atualizada para receber os dados do hardware
    onAddToTeam: (Pokemon, Double, Double, String) -> Unit,
    isPokemonInTeam: (Int) -> Boolean
) {
    var searchQuery by remember { mutableStateOf("") }

    // --- ESTADOS DA CÂMERA ---
    var isCapturing by remember { mutableStateOf(false) }
    var pokemonToCapture by remember { mutableStateOf<Pokemon?>(null) }
    var showPermissionDeniedDialog by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val locationTracker = rememberLocationTracker()
    val storageManager = rememberImageStorageManager()

    val cameraManager = rememberCameraManager { imageBytes ->
        if (imageBytes != null && pokemonToCapture != null) {
            coroutineScope.launch {
                isCapturing = true
                val location = locationTracker.getCurrentLocation()
                val lat = location?.first ?: 0.0
                val lng = location?.second ?: 0.0

                val fileName = "pokemon_captura_${pokemonToCapture!!.id}.jpg"
                val photoPath = storageManager.saveImage(imageBytes, fileName)

                onAddToTeam(pokemonToCapture!!, lat, lng, photoPath)
                isCapturing = false
                pokemonToCapture = null
            }
        } else {
            isCapturing = false
            pokemonToCapture = null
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

    val filteredPokemons = remember(searchQuery, pokemons) {
        pokemons.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.id.toString().contains(searchQuery)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "POKÉDEX",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
            )

            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSearch = { },
                active = false,
                onActiveChange = { },
                placeholder = { Text("Buscar por nome ou número...") },
                leadingIcon = { Text("🔍", fontSize = 18.sp, modifier = Modifier.padding(start = 12.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        Text(
                            text = "❌",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(end = 12.dp).clickable { searchQuery = "" }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = SearchBarDefaults.colors(containerColor = Color.White)
            ) { }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPokemons) { pokemon ->
                    PokemonGridItem(
                        pokemon = pokemon,
                        onClick = { onPokemonClick(pokemon.id) },
                        onAddClick = {
                            pokemonToCapture = pokemon
                            permissionManager.askPermissions()
                        },
                        isInTeam = isPokemonInTeam(pokemon.id)
                    )
                }
            }
        }

        // Overlay de carregamento enquanto a foto é processada
        if (isCapturing) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }
    }

    if (showPermissionDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDeniedDialog = false },
            title = { Text("Permissão Necessária") },
            text = { Text("Precisamos de acesso à Câmera e GPS para registrar a captura") },
            confirmButton = { Button(onClick = { showPermissionDeniedDialog = false }) { Text("Entendi") } }
        )
    }
}

@Composable
private fun PokemonGridItem(
    pokemon: Pokemon,
    onClick: () -> Unit,
    onAddClick: () -> Unit,
    isInTeam: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = pokemon.imageUrl,
                    contentDescription = pokemon.name,
                    modifier = Modifier.size(90.dp)
                )
            }

            Text(
                text = pokemon.name.capitalizePokemonName(),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )

            Text(
                text = pokemon.id.formatPokemonNumber(),
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Button(
                onClick = { if (!isInTeam) onAddClick() },
                modifier = Modifier.fillMaxWidth().height(36.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isInTeam) Color.Gray else Color(0xFFE57373) // Cor vermelha Pokedex
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = if (isInTeam) "CAPTURADO" else "📸 CAPTURAR",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}