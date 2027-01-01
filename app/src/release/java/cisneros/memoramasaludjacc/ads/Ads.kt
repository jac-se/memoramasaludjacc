package cisneros.memoramasaludjacc.ads

import android.app.Activity
import android.content.Context

/** La versión publicada todavía no lleva anuncios. Ver la implementación de prueba en src/debug. */
object Ads {
    fun init(context: Context) = Unit
    fun isReady() = false
    fun show(activity: Activity, onDone: () -> Unit) = onDone()
}
