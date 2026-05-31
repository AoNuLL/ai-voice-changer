package com.voicechanger.di

import android.content.Context
import androidx.room.Room
import com.voicechanger.data.local.SettingsDao
import com.voicechanger.data.local.VoiceChangerDatabase
import com.voicechanger.data.local.VoicePresetDao
import com.voicechanger.data.repository.VoiceChangerRepositoryImpl
import com.voicechanger.domain.repository.VoiceChangerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VoiceChangerDatabase {
        return Room.databaseBuilder(
            context,
            VoiceChangerDatabase::class.java,
            "voice_changer_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideVoicePresetDao(database: VoiceChangerDatabase): VoicePresetDao {
        return database.voicePresetDao()
    }

    @Provides
    @Singleton
    fun provideSettingsDao(database: VoiceChangerDatabase): SettingsDao {
        return database.settingsDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideVoiceChangerRepository(
        voicePresetDao: VoicePresetDao,
        settingsDao: SettingsDao
    ): VoiceChangerRepository {
        return VoiceChangerRepositoryImpl(voicePresetDao, settingsDao)
    }
}
