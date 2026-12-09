package com.example.ternakkuucp2

import android.app.Application
import com.example.ternakkuucp2.repository.ContainerApp

class TernakKuApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ContainerApp.init(this)
    }
}
