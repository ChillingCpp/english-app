package com.englishapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.englishapp.di.AppContainer
import com.englishapp.ui.AppNav
import com.englishapp.ui.theme.EnglishAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // The dictionary copy is keyed on versionCode, so the container needs it before any screen.
        val versionCode = packageManager.getPackageInfo(packageName, 0).longVersionCode
        val container = AppContainer.install(this, versionCode)

        setContent {
            EnglishAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNav(
                        container = container,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
