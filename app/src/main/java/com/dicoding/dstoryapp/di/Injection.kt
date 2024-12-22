package com.dicoding.dstoryapp.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.preferencesDataStore
import com.dicoding.dstoryapp.data.local.StoryDatabase
import com.dicoding.dstoryapp.data.remote.retrofit.ApiConfig
import com.dicoding.dstoryapp.utils.StoryRepository


private val Context.dataStore: DataStore<androidx.datastore.preferences.core.Preferences> by preferencesDataStore(name = "userPreference")

object Injection {
    fun provideRepository(context: Context): StoryRepository {
        val apiService = ApiConfig.getApiService()
        val database = StoryDatabase.getInstance(context)
        return StoryRepository.getInstance(apiService, database)
    }
}
