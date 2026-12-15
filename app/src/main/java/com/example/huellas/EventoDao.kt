package com.example.huellas

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EventoDao {

    @Query("SELECT * FROM eventos WHERE mascotaId = :mascotaId ORDER BY fecha")
    fun observarDeMascota(mascotaId: Long): Flow<List<Evento>>

    @Query("SELECT * FROM eventos")
    fun observarTodos(): Flow<List<Evento>>

    @Insert
    suspend fun insertar(evento: Evento): Long

    @Delete
    suspend fun borrar(evento: Evento): Int
}