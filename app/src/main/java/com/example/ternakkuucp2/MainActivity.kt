package com.example.ternakkuucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakkuucp2.uicontroller.route.NavigasiApp
import com.example.ternakkuucp2.uicontroller.theme.TernakkuUcp2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakkuUcp2Theme {
                NavigasiApp()
            }
        }
    }
}
