package cisneros.memoramasaludjacc.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cisneros.memoramasaludjacc.data.ThemeRepository
import cisneros.memoramasaludjacc.model.CARTAS_TABLA
import cisneros.memoramasaludjacc.model.CartaLoteria
import cisneros.memoramasaludjacc.model.crearPartida
import kotlin.random.Random

/** Lotería de la salud: sin reloj; el jugador pide cada carta cuando quiere. */
@Composable
fun LoteriaScreen(adBreak: AdBreak, onWin: () -> Unit) {
    var semilla by rememberSaveable { mutableIntStateOf(Random.nextInt()) }
    var cantadas by rememberSaveable(semilla) { mutableIntStateOf(0) }
    var marcadas by rememberSaveable(semilla) { mutableStateOf(emptyList<Int>()) }
    var aviso by rememberSaveable(semilla) { mutableStateOf("") }

    val partida = remember(semilla) {
        crearPartida(ThemeRepository.levels.flatMap { it.pack.pairs }, semilla)
    }
    val gano = marcadas.size == CARTAS_TABLA

    val cantor: @Composable (Modifier) -> Unit = { modifier ->
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CartaCantada(partida.mazo.getOrNull(cantadas - 1), cantadas, partida.mazo.size, gano)

            Text(
                text = aviso,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )

            val quedanCartas = cantadas < partida.mazo.size
            Button(
                onClick = {
                    aviso = ""
                    if (gano) adBreak.gameOver { semilla = Random.nextInt() } else cantadas++
                },
                enabled = gano || quedanCartas,
                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
            ) {
                Text(
                    text = when {
                        gano -> "Jugar otra vez"
                        cantadas == 0 -> "Empezar"
                        quedanCartas -> "Siguiente carta"
                        else -> "Ya salieron todas"
                    },
                    fontSize = 22.sp
                )
            }
        }
    }

    val tabla: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            partida.tabla.withIndex().chunked(3).forEach { fila ->
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    fila.forEach { (indice, carta) ->
                        Casilla(
                            carta = carta,
                            marcada = indice in marcadas,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = {
                                if (indice in marcadas) return@Casilla
                                if (carta in partida.mazo.take(cantadas)) {
                                    marcadas = marcadas + indice
                                    if (marcadas.size == CARTAS_TABLA) onWin()
                                    aviso = ""
                                } else {
                                    aviso = "Esa carta todavía no ha salido"
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        Row(Modifier.fillMaxSize().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            cantor(Modifier.weight(0.4f))
            tabla(Modifier.weight(0.6f).fillMaxHeight())
        }
    } else {
        Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            cantor(Modifier.fillMaxWidth())
            tabla(Modifier.weight(1f).fillMaxWidth())
        }
    }
}

@Composable
private fun CartaCantada(carta: CartaLoteria?, numero: Int, total: Int, gano: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp).padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                gano -> {
                    Text("🎉", fontSize = 48.sp)
                    Text("¡Lotería!", fontSize = 32.sp, fontWeight = FontWeight.Bold)
                }
                carta == null -> Text(
                    "Toca «Empezar» y marca en tu tabla las cartas que vayan saliendo.",
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
                else -> {
                    Text("Carta $numero de $total", fontSize = 14.sp)
                    Text(carta.emoji, fontSize = 40.sp)
                    Text(carta.nombre, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text(carta.consejo, fontSize = 18.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun Casilla(carta: CartaLoteria, marcada: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (marcada) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(if (marcada) "✅" else carta.emoji, fontSize = 30.sp)
            Text(
                carta.nombre,
                fontSize = 16.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
