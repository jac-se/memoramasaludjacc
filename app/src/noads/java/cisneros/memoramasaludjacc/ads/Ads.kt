package cisneros.memoramasaludjacc.ads

import android.app.Activity

/** Versión sin anuncios: se usa en release mientras no haya identificadores de AdMob. */
object Ads {
    val privacyOptionsRequired = false
    fun init(activity: Activity) = Unit
    fun prepare(activity: Activity) = Unit
    fun isReady() = false
    fun show(activity: Activity, onDone: () -> Unit) = onDone()
    fun showPrivacyOptions(activity: Activity) = Unit
}
