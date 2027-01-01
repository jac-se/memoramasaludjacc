package cisneros.memoramasaludjacc.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cisneros.memoramasaludjacc.model.CartaAlbum
import cisneros.memoramasaludjacc.model.album
import cisneros.memoramasaludjacc.util.ProgressStore
import kotlinx.coroutines.launch

private fun compartirCarta(context: Context, carta: CartaAlbum) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(
            Intent.EXTRA_TEXT,
            "${carta.emoji} ¡Conseguí la carta «${carta.nombre}»!\nConsejo: ${carta.consejo}\n" +
                "https://play.google.com/store/apps/details?id=cisneros.memoramasaludjacc"
        )
    }
    context.startActivity(Intent.createChooser(intent, "Compartir carta"))
}

@Composable
private fun CartaDialog(carta: CartaAlbum, titulo: String, onClose: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(titulo, fontSize = 24.sp) },
        text = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(carta.emoji, fontSize = 72.sp)
                Text(carta.nombre, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(carta.consejo, fontSize = 20.sp, textAlign = TextAlign.Center)
            }
        },
        confirmButton = {
            Button(onClick = onClose) { Text("Seguir", fontSize = 20.sp) }
        },
        dismissButton = {
            TextButton(onClick = { compartirCarta(context, carta) }) { Text("Compartir", fontSize = 20.sp) }
        }
    )
}

/** Devuelve la función que entrega una carta al ganar y muestra el aviso. */
@Composable
fun rememberPremio(): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var premioId by rememberSaveable { mutableStateOf<String?>(null) }

    album.firstOrNull { it.id == premioId }?.let {
        CartaDialog(it, "¡Nueva carta!") { premioId = null }
    }

    return remember {
        { scope.launch { premioId = ProgressStore.ganarCarta(context)?.id }; Unit }
    }
}

@Composable
fun AlbumScreen() {
    val context = LocalContext.current
    val obtenidas by remember { ProgressStore.albumFlow(context) }.collectAsState(initial = emptySet())
    var abierta by rememberSaveable { mutableStateOf<String?>(null) }

    album.firstOrNull { it.id == abierta }?.let {
        CartaDialog(it, "Tu carta") { abierta = null }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(140.dp),
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text(
                    "Tienes ${album.count { it.id in obtenidas }} de ${album.size} cartas",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Gana una partida para conseguir otra.", fontSize = 18.sp)
            }
        }
        items(album.sortedByDescending { it.id in obtenidas }, key = { it.id }) { carta ->
            val tiene = carta.id in obtenidas
            Card(
                onClick = { abierta = carta.id },
                enabled = tiene,
                modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(if (tiene) carta.emoji else "❓", fontSize = 48.sp)
                    Text(
                        if (tiene) carta.nombre else "Por descubrir",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
