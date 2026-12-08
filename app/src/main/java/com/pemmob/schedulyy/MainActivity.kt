package com.pemmob.schedulyy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.pemmob.schedulyy.ui.navigation.MainScaffold
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Memanggil siklus hidup Activity bawaan OS Android
        super.onCreate(savedInstanceState)

        // Mengaktifkan tampilan Edge-to-Edge: Konten Compose akan dirender penuh menembus status bar dan navigation bar sistem
        enableEdgeToEdge()

        setContent {
            // Membungkus aplikasi dengan tema kustom SchedulyyTheme (menentukan warna, font, dan bentuk komponen)
            SchedulyyTheme(darkTheme = false) {
                // Memanggil MainScaffold: Mengelola NavHost (Bottom Navigation, Top Bar, dan perpindahan antar layar)
                MainScaffold()
            }
        }
    }
}

