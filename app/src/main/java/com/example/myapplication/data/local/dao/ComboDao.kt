package com.example.myapplication.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myapplication.data.local.entity.ComboEntity

@Dao
interface ComboDao {

    @Query("SELECT * FROM Combo ORDER BY MaCombo ASC")
    suspend fun getAllCombos(): List<ComboEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCombo(combo: ComboEntity): Long

    @Update
    suspend fun updateCombo(combo: ComboEntity): Int

    @Query("DELETE FROM Combo WHERE MaCombo = :id")
    suspend fun deleteComboById(id: String): Int
}
