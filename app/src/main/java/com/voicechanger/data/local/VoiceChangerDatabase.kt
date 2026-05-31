package com.voicechanger.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [VoicePresetEntity::class, SettingsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class VoiceChangerDatabase : RoomDatabase() {
    abstract fun voicePresetDao(): VoicePresetDao
    abstract fun settingsDao(): SettingsDao
}
