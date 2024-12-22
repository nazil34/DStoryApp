package com.dicoding.dstoryapp.ui.addStory

import androidx.lifecycle.ViewModel
import com.dicoding.dstoryapp.utils.StoryRepository
import okhttp3.MultipartBody
import okhttp3.RequestBody

class AddStoryViewModel (private val storyRepository: StoryRepository) : ViewModel() {
    fun addNewStory(token: String, image: MultipartBody.Part, description: RequestBody)
            = storyRepository.addNewStory(token, image, description)
}