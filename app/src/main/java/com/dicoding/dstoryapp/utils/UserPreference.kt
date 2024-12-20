package com.dicoding.dstoryapp.utils

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreference private constructor(private val dataStore: DataStore<androidx.datastore.preferences.core.Preferences>) {

    fun getToken(): Flow<String> {
        return dataStore.data.map { preference ->
            preference[TOKEN] ?: ""
        }
    }

    fun getSession(): Flow<Boolean> {
        return dataStore.data.map { preference ->
            preference[SESSION] ?: false
        }
    }

    suspend fun saveTokenSession(session: Boolean, token: String) {
        dataStore.edit { preference ->
            preference[TOKEN] = token
            preference[SESSION] = session
        }
    }

    suspend fun logout() {
        dataStore.edit { preference ->
            preference[SESSION] = false
            preference[TOKEN] = ""
        }
    }


    companion object {
        @Volatile
        private var INSTANCE: UserPreference? = null

        private val SESSION = booleanPreferencesKey("state")
        private val TOKEN = stringPreferencesKey("token")

        fun getInstance(dataStore: DataStore<androidx.datastore.preferences.core.Preferences>): UserPreference {
            return INSTANCE ?: synchronized(this) {
                val instance = UserPreference(dataStore)
                INSTANCE = instance
                instance
            }
        }
    }
}