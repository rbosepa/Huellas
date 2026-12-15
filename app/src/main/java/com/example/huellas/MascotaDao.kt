package com.example.huellas

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MascotaDao {

    @Query("SELECT * FROM mascotas ORDER BY nombre")
    fun observar(): Flow<List<Mascota>>

    @Insert
    suspend fun insertar(mascota: Mascota): Long

    @Delete
    suspend fun borrar(mascota: Mascota): Int

    @Query("SELECT * FROM mascotas WHERE id = :id")
    fun observarPorId(id: Long): Flow<Mascota?>
}