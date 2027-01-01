package cisneros.memoramasaludjacc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import cisneros.memoramasaludjacc.ads.Ads
import com.google.android.gms.games.PlayGamesSdk

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PlayGamesSdk.initialize(this)
        Ads.init(this)
        setContent { App() }
    }
}
