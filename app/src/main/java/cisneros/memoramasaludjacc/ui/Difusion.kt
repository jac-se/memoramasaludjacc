package cisneros.memoramasaludjacc.ui

import android.content.Context
import android.content.Intent
import com.google.android.play.core.review.ReviewManagerFactory
import cisneros.memoramasaludjacc.playgames.findActivity

private const val ENLACE = "https://play.google.com/store/apps/details?id=cisneros.memoramasaludjacc"

/** Abre el menú de compartir con el enlace de la app en Google Play. */
fun recomendarApp(context: Context) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "Te recomiendo JACC Memorama Salud, un juego de memoria con consejos de salud:\n$ENLACE")
    }
    context.startActivity(Intent.createChooser(intent, "Recomendar app"))
}

/** Pide la reseña de Google Play. Google decide si muestra la ventana. */
fun pedirResena(context: Context) {
    val prefs = context.getSharedPreferences("resena", Context.MODE_PRIVATE)
    if (prefs.getBoolean("pedida", false)) return
    val activity = context.findActivity() ?: return
    val manager = ReviewManagerFactory.create(activity)
    manager.requestReviewFlow().addOnCompleteListener { solicitud ->
        if (solicitud.isSuccessful) {
            manager.launchReviewFlow(activity, solicitud.result)
                .addOnCompleteListener { prefs.edit().putBoolean("pedida", true).apply() }
        }
    }
}
