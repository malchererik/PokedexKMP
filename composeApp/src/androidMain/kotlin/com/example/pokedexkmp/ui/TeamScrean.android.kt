package com.example.pokedexkmp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.pokedexkmp.database.TeamPokemonEntity
import java.io.File

@Composable
actual fun TeamScreen(
    team: List<TeamPokemonEntity>,
    onRemoveFromTeam: (TeamPokemonEntity) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(16.dp)
    ) {
        Text(
            text = "MEU TIME",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (team.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("A sua mochila está vazia!", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(team) { pokemon ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp), // MD3 Cantos arredondados
                        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {

                            // AQUI EXIBIMOS A FOTO TIRADA PELA CÂMERA E SALVA NO ARMAZENAMENTO!
                            AsyncImage(
                                model = File(pokemon.photo_path), // Coil lê arquivos locais nativamente
                                contentDescription = "Foto do local",
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.LightGray),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pokemon.name.uppercase(),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                // EXIBINDO O GPS!
                                Text(text = "📍 Local de Captura:", fontSize = 12.sp, color = Color.Gray)
                                Text(text = "Lat: ${"%.4f".format(pokemon.latitude)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Lng: ${"%.4f".format(pokemon.longitude)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = { onRemoveFromTeam(pokemon) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Soltar Pokémon", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}