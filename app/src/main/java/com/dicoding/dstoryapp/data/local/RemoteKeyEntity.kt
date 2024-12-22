package com.dicoding.dstoryapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "remote_keys")
class RemoteKeyEntity (
    @PrimaryKey val id: String,
    val prevKey: Int?,
    val nextKey: Int?
)