package com.example.huellas

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mascotas")
data class Mascota(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val especie: String,
    val nacimiento: Long
)