package cisneros.memoramasaludjacc.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cisneros.memoramasaludjacc.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/** Anuncios de AdMob. Nada se pide a Google Ads hasta que el consentimiento lo permite. */
object Ads {
    /** true cuando hay que ofrecer un botón para cambiar el consentimiento. */
    var privacyOptionsRequired by mutableStateOf(false)
        private set

    private var started = false
    private var initialized = false
    private var loading = false
    private var interstitial: InterstitialAd? = null

    fun init(activity: Activity) {
        val consent = UserMessagingPlatform.getConsentInformation(activity)
        consent.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    privacyOptionsRequired = consent.privacyOptionsRequirementStatus ==
                        ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                    startIfAllowed(activity)
                }
            },
            // sin conexión: se usa lo que la persona haya elegido antes
            { startIfAllowed(activity) }
        )
        startIfAllowed(activity)
    }

    /** Vuelve a intentar lo que haya fallado: el consentimiento o la carga del anuncio. */
    fun prepare(activity: Activity) {
        if (!started) init(activity) else load(activity.applicationContext)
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

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { }
    }

    private fun startIfAllowed(activity: Activity) {
        if (started || !UserMessagingPlatform.getConsentInformation(activity).canRequestAds()) return
        started = true
        // solo anuncios aptos para todo público
        MobileAds.setRequestConfiguration(
            MobileAds.getRequestConfiguration().toBuilder()
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                .build()
        )
        val app = activity.applicationContext
        MobileAds.initialize(app) {
            initialized = true
            load(app)
        }
    }

    private fun load(context: Context) {
        // load() debe llamarse en el hilo principal
        Handler(Looper.getMainLooper()).post {
            if (!initialized || loading || interstitial != null) return@post
            loading = true
            InterstitialAd.load(
                context,
                BuildConfig.ADMOB_INTERSTITIAL_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitial = ad
                        loading = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        loading = false
                    }
                }
            )
        }
    }
}
