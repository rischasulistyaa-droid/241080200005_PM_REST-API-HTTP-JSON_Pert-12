package com.example.artikelkampus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.artikelkampus.ui.PostScreen
import com.example.artikelkampus.ui.theme.ArtikelKampusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ArtikelKampusTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PostScreen()
                }
            }
        }
    }
}
