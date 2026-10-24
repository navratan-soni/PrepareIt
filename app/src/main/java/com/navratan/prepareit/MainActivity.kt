package com.navratan.prepareit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.navratan.prepareit.ui.PrepareItApp
import com.navratan.prepareit.ui.theme.PrepareItTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrepareItTheme {
                PrepareItApp(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
