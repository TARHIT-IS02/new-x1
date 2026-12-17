package com.spatial.photostudio

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.spatial.photostudio.navigation.AppNavHost
import com.spatial.photostudio.ui.theme.SpatialPhotoTheme
import com.spatial.photostudio.ui.theme.StudioColors

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestHighRefreshRate()

        setContent {
            SpatialPhotoTheme {
                Surface(
                    color = StudioColors.Background,
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                ) {
                    AppNavHost()
                }
            }
        }
    }

    /**
     * Requests the highest available display refresh rate (e.g., 120Hz) for ultra-smooth GPU editing.
     */
    private fun requestHighRefreshRate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val modes = display?.supportedModes ?: return
            val highest = modes.maxByOrNull { it.refreshRate } ?: return
            val params = window.attributes
            params.preferredDisplayModeId = highest.modeId
            window.attributes = params
        } else {
            val params = window.attributes
            params.preferredRefreshRate = 120f
            window.attributes = params
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)
    }
}
