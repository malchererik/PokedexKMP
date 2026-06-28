package com.example.pokedexkmp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.pokedexkmp.data.Pokemon
import com.example.pokedexkmp.database.AppDatabase
import com.example.pokedexkmp.database.TeamPokemonEntity
import com.example.pokedexkmp.navigation.PokedexRoute
import com.example.pokedexkmp.navigation.PokemonDetailRoute
import com.example.pokedexkmp.navigation.TeamRoute
import com.example.pokedexkmp.presentation.PokedexUiState
import com.example.pokedexkmp.presentation.PokedexViewModel
import com.example.pokedexkmp.repository.PokemonRepositoryImpl
import com.example.pokedexkmp.ui.PokedexGridScreen
import com.example.pokedexkmp.ui.PokemonDetailScreen
import com.example.pokedexkmp.ui.TeamScreen
import kotlinx.coroutines.launch

@Composable
fun App(database: AppDatabase) {
    MaterialTheme {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        val pokemonRepository = remember { PokemonRepositoryImpl(database) }
        val coroutineScope = rememberCoroutineScope()

        // Agora o time é lido e salvo DE VERDADE no Banco de Dados SQLite (Room)
        val myTeamEntities by database.pokemonDao().getTeam().collectAsState(initial = emptyList())

        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.hasRoute<PokedexRoute>() } == true,
                        onClick = {
                            navController.navigate(PokedexRoute) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = { Text("Pokédex") },
                        icon = { Text("📋") }
                    )

                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.hasRoute<TeamRoute>() } == true,
                        onClick = {
                            navController.navigate(TeamRoute) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = { Text("Meu Time") },
                        icon = { Text("🎒") }
                    )
                }
            }
        ) { innerPadding ->
            Surface(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                NavHost(navController = navController, startDestination = PokedexRoute) {

                    composable<PokedexRoute> {
                        val viewModel = viewModel { PokedexViewModel(pokemonRepository) }
                        val uiState by viewModel.uiState.collectAsState()

                        when (val state = uiState) {
                            is PokedexUiState.Loading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }
                            is PokedexUiState.Success -> {
                                PokedexGridScreen(
                                    pokemons = state.pokemons,
                                    onPokemonClick = { pokemonId ->
                                        navController.navigate(PokemonDetailRoute(pokemonId))
                                    },
                                    onAddToTeam = { p, lat, lng, photoPath ->
                                        if (myTeamEntities.size < 6 && !myTeamEntities.any { it.id == p.id }) {
                                            coroutineScope.launch {
                                                // Salvando a entidade completa vinda direto do Grid!
                                                database.pokemonDao().addToTeam(
                                                    TeamPokemonEntity(
                                                        id = p.id,
                                                        name = p.name,
                                                        imageUrl = p.imageUrl,
                                                        captureLocation = "Localização Geográfica",
                                                        latitude = lat,
                                                        longitude = lng,
                                                        photo_path = photoPath
                                                    )
                                                )
                                            }
                                        }
                                    },
                                    isPokemonInTeam = { pokemonId ->
                                        myTeamEntities.any { it.id == pokemonId }
                                    }
                                )
                            }
                            is PokedexUiState.Error -> {
                                Text("Erro: ${state.message}")
                            }
                        }
                    }

                    composable<PokemonDetailRoute> { backStackEntry ->
                        val route = backStackEntry.toRoute<PokemonDetailRoute>()
                        val dummyPokemon = Pokemon(route.pokemonId, "Carregando...", "", emptyList(), 0, 0, emptyList(), "")

                        PokemonDetailScreen(
                            pokemon = dummyPokemon,
                            onBackClick = { navController.popBackStack() },
                            onAddToTeam = { p, lat, lng, photoPath ->
                                if (myTeamEntities.size < 6 && !myTeamEntities.any { it.id == p.id }) {
                                    coroutineScope.launch {
                                        // Salvando a entidade completa vinda da Tela de Detalhes!
                                        database.pokemonDao().addToTeam(
                                            TeamPokemonEntity(
                                                id = p.id,
                                                name = p.name,
                                                imageUrl = p.imageUrl,
                                                captureLocation = "Localização Geográfica",
                                                latitude = lat,
                                                longitude = lng,
                                                photo_path = photoPath
                                            )
                                        )
                                    }
                                    navController.popBackStack() // Volta pro menu após capturar
                                }
                            },
                            isPokemonInTeam = { pokemonId ->
                                myTeamEntities.any { it.id == pokemonId }
                            }
                        )
                    }

                    composable<TeamRoute> {
                        TeamScreen(
                            team = myTeamEntities, // Passando as entidades do banco com GPS e Foto
                            onRemoveFromTeam = { pokemon ->
                                coroutineScope.launch {
                                    database.pokemonDao().removeFromTeam(pokemon.id)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}