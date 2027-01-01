package cisneros.memoramasaludjacc.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import cisneros.memoramasaludjacc.ads.Ads
import cisneros.memoramasaludjacc.playgames.findActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val POLITICA_PRIVACIDAD =
    "https://www.termsfeed.com/live/771d5e1b-fe2f-43e2-a85a-7e50e2a31b40"

@Composable
fun GameMenuScreen(onMemorama: () -> Unit, onLoteria: () -> Unit, onSopa: () -> Unit, onMahjong: () -> Unit, onAlbum: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("¿A qué quieres jugar?", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        GameOption("🧠", "Memorama", "Encuentra las parejas", onMemorama)
        GameOption("🎲", "Lotería de la salud", "Marca las cartas que salgan", onLoteria)
        GameOption("🔤", "Sopa de letras", "Busca palabras de salud", onSopa)
        GameOption("🀄", "Mahjong de la salud", "Junta las fichas iguales", onMahjong)
        GameOption("🃏", "Mi álbum", "Tus cartas coleccionadas", onAlbum)
        val uriHandler = LocalUriHandler.current
        TextButton(onClick = { runCatching { uriHandler.openUri(POLITICA_PRIVACIDAD) } }) {
            Text("Política de privacidad", fontSize = 18.sp)
        }
        if (Ads.privacyOptionsRequired) {
            val activity = LocalContext.current.findActivity()
            TextButton(onClick = { activity?.let(Ads::showPrivacyOptions) }) {
                Text("Opciones de privacidad de anuncios", fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun GameOption(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 48.sp)
            Column {
                Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
