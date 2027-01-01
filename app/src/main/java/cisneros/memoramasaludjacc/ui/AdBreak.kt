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
private var partidasSinAnuncio = 0

/** Pausa entre partidas: avisa antes del anuncio para evitar toques por error. */
class AdBreak(private val preparar: () -> Unit) {
    internal var pendiente by mutableStateOf<(() -> Unit)?>(null)

    /** Llamar en el momento de ganar, sin importar cómo se salga después. */
    fun gameWon() {
        partidasSinAnuncio++
        // vuelve a pedir el anuncio si antes no cargó
        preparar()
    }

    /** Llamar al cambiar de partida o salir; [despues] continúa la navegación. */
    fun pause(despues: () -> Unit) {
        if (partidasSinAnuncio >= PARTIDAS_POR_ANUNCIO && Ads.isReady()) {
            partidasSinAnuncio = 0
            pendiente = despues
        } else {
            despues()
        }
    }
}

@Composable
fun rememberAdBreak(): AdBreak {
    val activity = LocalContext.current.findActivity()
    val adBreak = remember(activity) { AdBreak { activity?.let(Ads::prepare) } }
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
