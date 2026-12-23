package com.meriibadat

import androidx.compose.ui.window.ComposeUIViewController
import com.meriibadat.ui.MeriIbadatApp
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController {
    MeriIbadatApp()
}
