package com.example.pokedexkmp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {

                            // BOX PARA SOBREPOR O PNG EM CIMA DA FOTO DA CÂMERA
                            Box {
                                // Foto do Local (Câmera)
                                AsyncImage(
                                    model = File(pokemon.photo_path),
                                    contentDescription = "Foto do local",
                                    modifier = Modifier
                                        .size(100.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.LightGray),
                                    contentScale = ContentScale.Crop
                                )

                                // PNG Oficial (PokeAPI) como um selo no canto inferior direito
                                AsyncImage(
                                    model = pokemon.imageUrl,
                                    contentDescription = "Selo Pokémon",
                                    modifier = Modifier
                                        .size(44.dp)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 8.dp, y = 8.dp) // Puxa um pouco pra fora da imagem
                                        .background(Color.White, CircleShape) // Fundo branco redondo
                                        .border(2.dp, Color(0xFFF5F5F5), CircleShape) // Borda
                                        .padding(4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    // Aqui chamamos a UIHelper que deixará o nome com a 1ª letra maiúscula
                                    text = pokemon.name.replaceFirstChar { it.uppercase() },
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                Text(text = " Local de Captura:", fontSize = 12.sp, color = Color.Gray)
                                Text(text = "Lat: ${"%.4f".format(pokemon.latitude)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Lng: ${"%.4f".format(pokemon.longitude)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = { onRemoveFromTeam(pokemon) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("Soltar Pokémon", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}