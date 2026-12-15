package com.example.huellas

import android.app.Application
import androidx.room.Room

class HuellasApp : Application() {
    val db: HuellasDb by lazy {
        Room.databaseBuilder(applicationContext, HuellasDb::class.java, "huellas.db").build()
    }
}