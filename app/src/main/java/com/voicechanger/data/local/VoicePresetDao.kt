package com.voicechanger.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VoicePresetDao {
    @Query("SELECT * FROM voice_presets ORDER BY isBuiltIn DESC, name ASC")
    fun getAllPresets(): Flow<List<VoicePresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: VoicePresetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPresets(presets: List<VoicePresetEntity>)

    @Query("DELETE FROM voice_presets WHERE id = :id AND isBuiltIn = 0")
    suspend fun deletePreset(id: String)

    @Query("SELECT * FROM voice_presets WHERE id = :id")
    suspend fun getPresetById(id: String): VoicePresetEntity?
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE `key` = :key")
    suspend fun getSetting(key: String): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSetting(setting: SettingsEntity)

    @Query("SELECT * FROM settings")
    fun getAllSettings(): Flow<List<SettingsEntity>>
}
