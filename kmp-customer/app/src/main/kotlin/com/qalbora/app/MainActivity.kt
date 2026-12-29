package com.qalbora.app

import android.os.Build
import android.os.Bundle
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.meriibadat.ui.MeriIbadatApp
import com.meriibadat.auth.QalboraSupabaseClient
import io.github.jan.supabase.auth.handleDeeplinks
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {
    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        QalboraSupabaseClient.instance.handleDeeplinks(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        QalboraSupabaseClient.instance.handleDeeplinks(intent)
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            QalboraPushTokenRegistrar.register(applicationContext, token)
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.TRANSPARENT
        window.decorView.setBackgroundColor(AndroidColor.rgb(250, 248, 242))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        setContent { MeriIbadatApp() }
    }
}
