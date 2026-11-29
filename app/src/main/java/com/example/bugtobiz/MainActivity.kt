package com.example.bugtobiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bugtobiz.ui.navigation.BugToBizNavHost
import com.example.bugtobiz.ui.theme.BugToBizTheme

/** Única Activity do app. Todas as telas são destinos do Navigation 3. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BugToBizTheme {
                BugToBizNavHost()
            }
        }
    }
}
