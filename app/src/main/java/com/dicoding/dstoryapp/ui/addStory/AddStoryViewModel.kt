package com.dicoding.dstoryapp.ui.addStory

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.data.remote.response.RegisterResponse
import com.dicoding.dstoryapp.utils.Repository
import com.dicoding.dstoryapp.utils.UserPreference
import okhttp3.MultipartBody
import okhttp3.RequestBody

class AddStoryViewModel (private val repository: Repository, private val preference: UserPreference): ViewModel() {

    private fun addStory(
        token: String,
        imageMultipart: MultipartBody.Part,
        description: RequestBody
    ): LiveData<Result<RegisterResponse>> {
        return repository.uploadStory(token, imageMultipart, description)
    }

    private fun getToken(): LiveData<String> {
        return preference.getToken().asLiveData()
    }

    fun addStoryByToken(
        imageMultipart: MultipartBody.Part,
        description: RequestBody
    ): LiveData<Result<RegisterResponse>> {
        return getToken().switchMap { token ->
            val validToken = token.takeIf { it.isNotBlank() } ?: throw IllegalArgumentException("Token tidak valid")
            addStory("Bearer $validToken", imageMultipart, description)
        }
    }
}