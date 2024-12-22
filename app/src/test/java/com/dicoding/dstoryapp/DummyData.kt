package com.dicoding.storyappdicoding_submission1

import com.dicoding.dstoryapp.data.remote.response.ListStory
import com.dicoding.dstoryapp.data.remote.response.LoginResult
import com.dicoding.dstoryapp.data.remote.response.StoryResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

object DummyData {
    fun generateDummyLoginResult(): LoginResult {
        return LoginResult(
            "nazila",
            "user-SGBmw1ttabu1sLWl",
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiJ1c2VyLVNHQm13MXR0YWJ1MXNMV2wiLCJpYXQiOjE3MzQ4NzIyMjZ9.LZckxvZsRw7dcH7bUm3l3kddnSrkkMaQbCnu61MjOPk",
            true,
        )
    }

    fun generateDummyName(): String{
        return "nazila"
    }

    fun generateDummyEmail(): String{
        return "imkaninazila@gmail.com"
    }

    fun generateDummyPassword(): String{
        return "12345678"
    }

    fun generateDummyToken(): String{
        return "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiJ1c2VyLVNHQm13MXR0YWJ1MXNMV2wiLCJpYXQiOjE3MzQ4NzIyMjZ9.LZckxvZsRw7dcH7bUm3l3kddnSrkkMaQbCnu61MjOPk"
    }

    fun listStoryItem(): List<ListStory>{
        val items: MutableList<ListStory> = arrayListOf()
        for (i in 0..100) {
            val list = ListStory(
                "$i",
                "name: $i",
                "description: $i",
                "https://dicoding-web-img.sgp1.cdn.digitaloceanspaces.com/original/commons/feature-1-kurikulum-global-3.png",
                -6.178043,
                106.684249
            )
            items.add(list)
        }
        return items
    }

    fun generateDummyStory(): StoryResponse {
        return StoryResponse(false,"Success", null, listStoryItem())
    }

    fun generateDummyImages(): MultipartBody.Part {
        return MultipartBody.Part.createFormData("twitter", "https://story-api.dicoding.dev/images/stories/photos-1665640858424_MIPUfQux.png")
    }

    fun generateDummyDescription(): RequestBody {
        return "desc".toRequestBody("text/plain".toMediaType())
    }

    fun generateDummyRegister(): StoryResponse {
        return StoryResponse(false,"success", null, null)
    }

    fun generateDummyAddNewStory(): StoryResponse {
        return StoryResponse(false, "success", null, null)
    }

}
