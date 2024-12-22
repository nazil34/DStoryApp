package com.dicoding.dstoryapp.ui.auth.login

import androidx.lifecycle.ViewModel
import com.dicoding.dstoryapp.utils.StoryRepository

class LoginViewModel (private val storyRepository: StoryRepository) : ViewModel() {
    fun login(email: String, password: String) = storyRepository.login(email, password)
}