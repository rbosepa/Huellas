package com.example.huellas

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Mascota::class, Evento::class], version = 2, exportSchema = false)
abstract class HuellasDb : RoomDatabase() {
    abstract fun mascotaDao(): MascotaDao
    abstract fun eventoDao(): EventoDao
}