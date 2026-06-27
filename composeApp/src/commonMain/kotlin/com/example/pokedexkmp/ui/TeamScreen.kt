package com.example.pokedexkmp.ui

import androidx.compose.runtime.Composable
import com.example.pokedexkmp.database.TeamPokemonEntity

@Composable
expect fun TeamScreen(
    team: List<TeamPokemonEntity>,
    onRemoveFromTeam: (TeamPokemonEntity) -> Unit
)