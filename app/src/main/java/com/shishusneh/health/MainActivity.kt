package com.shishusneh.health

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.shishusneh.health.ui.MainScreen
import com.shishusneh.health.ui.theme.ShishuSnehTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShishuSnehTheme {
                MainScreen()
            }
        }
    }
}
