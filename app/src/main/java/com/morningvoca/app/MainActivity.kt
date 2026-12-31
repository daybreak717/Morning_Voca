package com.morningvoca.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.morningvoca.app.ui.MorningVocaNavHost
import com.morningvoca.app.ui.OnboardingScreen
import com.morningvoca.app.ui.theme.MorningVocaTheme

class MainActivity : ComponentActivity() {
    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            val viewModel = remember { AppViewModel(applicationContext) }
            val context = LocalContext.current
            var showOnboarding by remember { mutableStateOf(PermissionUtils.needsOnboarding(context)) }

            MorningVocaTheme {
                androidx.compose.material3.Surface(
                    modifier = Modifier
                        .fillMaxSize(),
                ) {
                    if (showOnboarding) {
                        OnboardingScreen(onFinish = { showOnboarding = false })
                    } else {
                        MorningVocaNavHost(viewModel)
                    }
                }
            }
        }
    }
}
