package com.dicoding.dstoryapp.data.remote.retrofit


import com.dicoding.dstoryapp.data.remote.response.LoginResponse
import com.dicoding.dstoryapp.data.remote.response.RegisterResponse
import com.dicoding.dstoryapp.data.remote.response.StoryResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {
    @FormUrlEncoded
    @POST("register")
    fun register(
       @Field("name") name: String,
       @Field("email") email: String,
       @Field("password") password: String,
    ): retrofit2.Call<RegisterResponse>

    @FormUrlEncoded
    @POST("login")
    fun login(
        @Field("email") email: String,
        @Field("password") password: String,
    ): retrofit2.Call<LoginResponse>

    @GET("stories")
    fun getListStory(
        @Header("Authorization") authorization: String
    ): retrofit2.Call<StoryResponse>

    @Multipart
    @POST("stories")
    fun uploadStory(
        @Header("Authorization") authorization: String,
        @Part file: MultipartBody.Part,
        @Part("description") description: RequestBody
    ): retrofit2.Call<RegisterResponse>
}