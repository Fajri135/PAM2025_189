package com.example.kirana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.kirana.ui.navigation.KiranaNavGraph
import com.example.kirana.ui.theme.KIRANATheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint // <--- SANGAT PENTING: Jangan dihapus!
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Menggunakan tema warna bumi yang sudah kita atur
            KIRANATheme {
                // Memanggil sistem navigasi utama
                KiranaNavGraph()
            }
        }
    }
}