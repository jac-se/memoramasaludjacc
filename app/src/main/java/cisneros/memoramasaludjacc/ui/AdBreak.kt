package cisneros.memoramasaludjacc.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import cisneros.memoramasaludjacc.ads.Ads
import cisneros.memoramasaludjacc.playgames.findActivity

private const val PARTIDAS_POR_ANUNCIO = 2
private var partidasTerminadas = 0

/** Pausa entre partidas: avisa antes del anuncio para evitar toques por error. */
class AdBreak {
    internal var pendiente by mutableStateOf<(() -> Unit)?>(null)

    /** Llamar al salir de una partida terminada; [despues] continúa la navegación. */
    fun gameOver(despues: () -> Unit) {
        partidasTerminadas++
        if (partidasTerminadas % PARTIDAS_POR_ANUNCIO == 0 && Ads.isReady()) {
            pendiente = despues
        } else {
            despues()
        }
    }
}

@Composable
fun rememberAdBreak(): AdBreak {
    val adBreak = remember { AdBreak() }
    val activity = LocalContext.current.findActivity()
    adBreak.pendiente?.let { despues ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Viene un anuncio corto", fontSize = 22.sp) },
            text = { Text("Ciérralo cuando quieras para seguir jugando.", fontSize = 18.sp) },
            confirmButton = {
                Button(onClick = {
                    adBreak.pendiente = null
                    if (activity != null) Ads.show(activity, despues) else despues()
                }) { Text("Siguiente", fontSize = 20.sp) }
            }
        )
    }
    return adBreak
}
