package com.dicoding.dstoryapp.ui.auth.register

import androidx.lifecycle.ViewModel
import com.dicoding.dstoryapp.utils.StoryRepository

class RegisterViewModel(private val storyRepository: StoryRepository) : ViewModel() {
    fun register(name: String, email: String, password: String) = storyRepository.signup(name, email, password)
}