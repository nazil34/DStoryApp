package com.dicoding.dstoryapp.ui.auth.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.dicoding.dstoryapp.utils.Repository
import com.dicoding.dstoryapp.utils.UserPreference
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: Repository, private val pref: UserPreference): ViewModel() {

    fun sendLoginForm(email: String, password: String) = repository.submitLoginForm(email, password)


    fun login(token: String) {
        viewModelScope.launch {
            pref.saveTokenSession(true, token)
        }
    }

    fun getSession(): LiveData<Boolean> {
        return pref.getSession().asLiveData()
    }
}