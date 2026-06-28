package com.example.pokedexkmp.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.pokedexkmp.database.TeamPokemonEntity

@Composable
actual fun TeamScreen(
    team: List<TeamPokemonEntity>,
    onRemoveFromTeam: (TeamPokemonEntity) -> Unit
) {
    Text("Tela do iOS pronta.")
}