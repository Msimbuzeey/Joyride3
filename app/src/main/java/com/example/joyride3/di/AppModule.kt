package com.example.joyride3.di

import com.example.joyride3.data.ServerSocketHandler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSocketHandler(): ServerSocketHandler {
        return ServerSocketHandler()
    }
}