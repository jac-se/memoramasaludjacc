package cisneros.memoramasaludjacc.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import cisneros.memoramasaludjacc.data.ThemeRepository
import cisneros.memoramasaludjacc.model.MAHJONG_COLUMNAS
import cisneros.memoramasaludjacc.model.MAHJONG_FILAS
import cisneros.memoramasaludjacc.model.crearMahjong
import cisneros.memoramasaludjacc.model.estaLibre
import kotlin.random.Random

/** Mahjong de la salud: se quitan de dos en dos las fichas iguales que estén libres. Sin reloj. */
@Composable
fun MahjongScreen(adBreak: AdBreak, onWin: () -> Unit) {
    var semilla by rememberSaveable { mutableIntStateOf(Random.nextInt()) }
    var quitadas by rememberSaveable(semilla) { mutableStateOf(emptyList<Int>()) }
    var elegida by rememberSaveable(semilla) { mutableStateOf<Int?>(null) }

    val fichas = remember(semilla) {
        crearMahjong(ThemeRepository.levels.flatMap { it.pack.pairs }, semilla)
    }
    val ocupadas = fichas.filterIndexed { i, _ -> i !in quitadas }.map { it.posicion }.toSet()
    val gano = quitadas.size == fichas.size

    fun tocar(indice: Int) {
        val otra = elegida
        when {
            otra == indice -> elegida = null
            otra != null && fichas[otra].emoji == fichas[indice].emoji -> {
                quitadas = quitadas + otra + indice
                elegida = null
                if (quitadas.size == fichas.size) onWin()
            }
            else -> elegida = indice
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = when {
                gano -> "🎉 ¡Limpiaste el tablero!"
                else -> elegida?.let { "Busca otra: ${fichas[it].nombre}" } ?: "Toca dos fichas iguales"
            },
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        BoxWithConstraints(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val desfase = 6.dp
            val ancho = min((maxWidth - desfase) / MAHJONG_COLUMNAS, (maxHeight - desfase) / MAHJONG_FILAS / 1.25f)
            val alto = ancho * 1.25f

            Box(Modifier.size(ancho * MAHJONG_COLUMNAS + desfase, alto * MAHJONG_FILAS + desfase)) {
                // primero el piso, para que las fichas de encima se dibujen arriba
                fichas.indices.sortedBy { fichas[it].posicion.nivel }.forEach { indice ->
                    if (indice in quitadas) return@forEach
                    val ficha = fichas[indice]
                    val (fila, columna, nivel) = ficha.posicion
                    val libre = estaLibre(ficha.posicion, ocupadas)
                    val colores = MaterialTheme.colorScheme

                    Card(
                        onClick = { tocar(indice) },
                        enabled = libre,
                        modifier = Modifier
                            .offset(
                                x = ancho * columna + if (nivel == 0) desfase else 0.dp,
                                y = alto * fila + if (nivel == 0) desfase else 0.dp
                            )
                            .size(ancho - 2.dp, alto - 2.dp)
                            .semantics { contentDescription = ficha.nombre },
                        colors = CardDefaults.cardColors(
                            containerColor = if (indice == elegida) colores.tertiaryContainer else colores.surface,
                            disabledContainerColor = colores.surfaceVariant
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (nivel == 0) 2.dp else 8.dp),
                        border = BorderStroke(
                            if (indice == elegida) 4.dp else 1.dp,
                            if (indice == elegida) colores.tertiary else colores.outline
                        )
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(ficha.emoji, fontSize = 36.sp)
                        }
                    }
                }
            }
        }

        if (gano) {
            Button(
                onClick = { adBreak.gameOver { semilla = Random.nextInt() } },
                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
            ) {
                Text("Jugar otra vez", fontSize = 22.sp)
            }
        }
    }
}
