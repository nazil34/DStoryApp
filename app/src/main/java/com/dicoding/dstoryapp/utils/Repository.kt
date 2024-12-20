package com.dicoding.dstoryapp.utils

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.data.local.StoryDao
import com.dicoding.dstoryapp.data.local.StoryEntity
import com.dicoding.dstoryapp.data.remote.response.LoginResponse
import com.dicoding.dstoryapp.data.remote.response.RegisterResponse
import com.dicoding.dstoryapp.data.remote.response.StoryResponse
import com.dicoding.dstoryapp.data.remote.retrofit.ApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Repository private constructor(
    private val apiService: ApiService,
    private val storyDao: StoryDao
) {
    private val loginResult = MediatorLiveData<Result<LoginResponse>>()
    private val registerResult = MediatorLiveData<Result<RegisterResponse>>()
    private val postResult = MediatorLiveData<Result<RegisterResponse>>()
    private val listStoryResult = MediatorLiveData<Result<List<StoryEntity>>>()


    fun submitRegisterForm(
        name: String,
        email: String,
        password: String
    ): LiveData<Result<RegisterResponse>> {
        registerResult.value = Result.Loading
        val client = apiService.register(name, email, password)

        client.enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    registerResult.value = Result.Success(response.body()!!)
                } else {
                    val errorResponse = response.errorBody()?.string()
                    val message = try {
                        JSONObject(errorResponse ?: "{}").getString("message")
                    } catch (e: Exception) {
                        "Terjadi kesalahan. Coba lagi nanti."
                    }
                    registerResult.value = Result.Error(message)
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                registerResult.value = Result.Error(t.message ?: "Tidak dapat terhubung ke server.")
            }
        })
        return registerResult
    }



    fun submitLoginForm(
        email: String,
        password: String
    ): LiveData<Result<LoginResponse>> {
        loginResult.value = Result.Loading
        val client = apiService.login(email, password)
        client.enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    loginResult.value = Result.Success(response.body()!!)
                } else {
                    val errorResponse = response.errorBody()?.string()
                    val message = try {
                        JSONObject(errorResponse ?: "{}").getString("message")
                    } catch (e: Exception) {
                        "Unknown error"
                    }
                    loginResult.value = Result.Error(message)
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                loginResult.value = Result.Error(t.message.toString())
            }
        })
        return loginResult
    }


    fun getListStory(
        token: String
    ): LiveData<Result<List<StoryEntity>>> {
        listStoryResult.value = Result.Loading
        val client = apiService.getListStory(token)
        client.enqueue(object : Callback<StoryResponse> {
            override fun onResponse(call: Call<StoryResponse>, response: Response<StoryResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val listStory = response.body()?.listStory?.map { itemStory ->
                        StoryEntity(
                            itemStory?.id ?: "",
                            itemStory?.name ?: "",
                            itemStory?.photoUrl ?: "",
                            dateFormater(itemStory?.createdAt!!),
                            itemStory.description ?: ""
                        )
                    }
                    CoroutineScope(Dispatchers.IO).launch {
                        storyDao.deleteAll()
                        storyDao.insert(listStory ?: emptyList())
                        val data = storyDao.getAllLocalData()
                        withContext(Dispatchers.Main) {
                            listStoryResult.value = Result.Success(data)
                        }
                    }
                } else {
                    listStoryResult.value = Result.Error("Failed to fetch stories")
                }
            }

            override fun onFailure(call: Call<StoryResponse>, t: Throwable) {
                CoroutineScope(Dispatchers.IO).launch {
                    val data = storyDao.getAllLocalData()
                    withContext(Dispatchers.Main) {
                        if (data.isEmpty()) {
                            listStoryResult.value = Result.Error(t.message.toString())
                        } else {
                            listStoryResult.value = Result.Success(data)
                        }
                    }
                }
            }
        })
        return listStoryResult
    }


    fun uploadStory(
        token: String,
        imageMultipart: MultipartBody.Part,
        description: RequestBody
    ): LiveData<Result<RegisterResponse>> {
        postResult.value = Result.Loading
        val client = apiService.uploadStory(token, imageMultipart, description)
        client.enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    postResult.value = Result.Success(response.body()!!)
                } else {
                    postResult.value = Result.Error("Failed to upload story")
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                postResult.value = Result.Error(t.message.toString())
            }
        })
        return postResult
    }

    companion object {
        @Volatile
        private var INSTANCE: Repository? = null
        fun getInstance(apiService: ApiService, storyDao: StoryDao): Repository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Repository(apiService, storyDao)
            }.also { INSTANCE = it }
    }
}
