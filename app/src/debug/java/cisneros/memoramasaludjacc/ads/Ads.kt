package cisneros.memoramasaludjacc.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * Anuncios de PRUEBA, solo en la versión debug (la de release no incluye anuncios).
 * Los identificadores son los de prueba que publica Google.
 */
object Ads {
    private const val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    private var interstitial: InterstitialAd? = null

    fun init(context: Context) {
        val app = context.applicationContext
        MobileAds.initialize(app) { load(app) }
    }

    fun isReady() = interstitial != null

    fun show(activity: Activity, onDone: () -> Unit) {
        val ad = interstitial ?: return onDone()
        interstitial = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = finish()
            override fun onAdFailedToShowFullScreenContent(error: AdError) = finish()
            private fun finish() {
                load(activity.applicationContext)
                onDone()
            }
        }
        ad.show(activity)
    }

    private fun load(context: Context) {
        // load() debe llamarse en el hilo principal
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            InterstitialAd.load(
                context,
                TEST_INTERSTITIAL,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad }
                    override fun onAdFailedToLoad(error: LoadAdError) { interstitial = null }
                }
            )
        }
    }
}
