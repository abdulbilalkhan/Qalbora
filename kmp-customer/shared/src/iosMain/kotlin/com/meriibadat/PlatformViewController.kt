package com.meriibadat

import androidx.compose.ui.window.ComposeUIViewController
import com.meriibadat.ui.MeriIbadatApp
import com.meriibadat.auth.QalboraSupabaseClient
import io.github.jan.supabase.auth.handleDeeplinks
import platform.Foundation.NSURL
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController {
    MeriIbadatApp()
}


/** Call this from the consuming iOS application's onOpenURL / scene URL handler. */
fun HandleQalboraAuthURL(url: NSURL) {
    QalboraSupabaseClient.instance.handleDeeplinks(url)
}
