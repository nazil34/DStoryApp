package com.dicoding.dstoryapp.ui.maps

import androidx.lifecycle.ViewModel
import com.dicoding.dstoryapp.utils.StoryRepository

class MapsViewModel (private val storyRepository: StoryRepository) : ViewModel() {
    fun getMaps(token: String) =  storyRepository.getMaps(token)
}
