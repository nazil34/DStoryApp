package com.dicoding.dstoryapp.ui.auth.register

import androidx.lifecycle.ViewModel
import com.dicoding.dstoryapp.utils.Repository

class RegisterViewModel(private val repository: Repository) : ViewModel() {
    fun sendRegisterForm(name: String, email: String, password: String) =
        repository.submitRegisterForm(name, email, password)
}