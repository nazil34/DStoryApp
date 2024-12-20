package com.dicoding.dstoryapp.utils

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.data.local.StoryEntity
import kotlinx.coroutines.launch

class StoryViewModel(private val repository: Repository,
                     private val pref: UserPreference
): ViewModel() {

    private val _session = MutableLiveData<Boolean>()
    val session: LiveData<Boolean> = _session

    private val _toastMessage = MutableLiveData<String>()
    val toastMessage: LiveData<String> = _toastMessage

    init {
        getSession()
    }

    private fun getListStory(token: String): LiveData<Result<List<StoryEntity>>> =
        repository.getListStory(token)

    private fun getToken(): LiveData<String> {
        return pref.getToken().asLiveData()
    }

    private fun getSession() {
        viewModelScope.launch {
            pref.getSession().collect {
                _session.value = it
            }
        }
    }

    fun getListStoryByToken(): LiveData<Result<List<StoryEntity>>> =
        getToken().switchMap { token ->
            getListStory("Bearer $token")
        }

    fun logout() {
        viewModelScope.launch {
            pref.logout()
        }
        _toastMessage.postValue("Anda berhasil Logout")
    }
}