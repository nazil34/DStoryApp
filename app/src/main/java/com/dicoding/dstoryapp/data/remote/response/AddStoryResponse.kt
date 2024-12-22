package com.dicoding.dstoryapp.data.remote.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
class AddStoryResponse (

    @field:SerializedName("error")
    val error: Boolean,

    ) : Parcelable