package cisneros.memoramasaludjacc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cisneros.memoramasaludjacc.data.ThemeRepository
import cisneros.memoramasaludjacc.model.LADO_SOPA
import cisneros.memoramasaludjacc.model.crearSopa
import kotlin.random.Random

/** Sopa de letras: se toca la primera letra de una palabra y luego la última. Sin reloj. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SopaScreen(adBreak: AdBreak, onWin: () -> Unit) {
    var semilla by rememberSaveable { mutableIntStateOf(Random.nextInt()) }
    var halladas by rememberSaveable(semilla) { mutableStateOf(emptyList<String>()) }
    var inicio by rememberSaveable(semilla) { mutableStateOf<Int?>(null) }

    val sopa = remember(semilla) {
        crearSopa(ThemeRepository.levels.flatMap { it.pack.pairs }, semilla)
    }
    val marcadas = sopa.palabras.filter { it.texto in halladas }.flatMap { it.celdas }.toSet()
    val gano = halladas.size == sopa.palabras.size

    fun tocar(celda: Int) {
        val primera = inicio
        if (primera == null) {
            inicio = celda
            return
        }
        val palabra = sopa.palabras.firstOrNull {
            it.celdas.first() == primera && it.celdas.last() == celda
        }
        if (palabra != null && palabra.texto !in halladas) {
            halladas = halladas + palabra.texto
            if (halladas.size == sopa.palabras.size) onWin()
        }
        inicio = null
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (gano) "🎉 ¡Las encontraste todas!" else "Toca la primera y la última letra de cada palabra",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Column(
            modifier = Modifier.widthIn(max = 480.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            repeat(LADO_SOPA) { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(LADO_SOPA) { columna ->
                        val celda = fila * LADO_SOPA + columna
                        val colores = MaterialTheme.colorScheme
                        val (fondo, letra) = when {
                            celda == inicio -> colores.tertiary to colores.onTertiary
                            celda in marcadas -> colores.primary to colores.onPrimary
                            else -> colores.surfaceVariant to colores.onSurface
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(fondo)
                                .clickable { tocar(celda) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                sopa.letras[celda].toString(),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = letra
                            )
                        }
                    }
                }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sopa.palabras.forEach {
                val hallada = it.texto in halladas
                Text(
                    text = if (hallada) "✅ ${it.texto}" else it.texto,
                    fontSize = 22.sp,
                    textDecoration = if (hallada) TextDecoration.LineThrough else null
                )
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
