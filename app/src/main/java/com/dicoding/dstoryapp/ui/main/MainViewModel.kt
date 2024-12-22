package com.dicoding.dstoryapp.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.dicoding.dstoryapp.data.remote.response.ListStory
import com.dicoding.dstoryapp.utils.StoryRepository

class MainViewModel (private val storyRepository: StoryRepository): ViewModel() {
    fun getStory(token: String) : LiveData<PagingData<ListStory>>
            = storyRepository.getAllStory(token).cachedIn(viewModelScope)
}