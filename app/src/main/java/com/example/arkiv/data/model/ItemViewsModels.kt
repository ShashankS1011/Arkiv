package com.example.arkiv.data.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

/**
 * Response for Views API (https://archive.org/services/views/v1/archive/{identifier})
 */
@Keep
data class ItemViewsResponse(
    @SerializedName("views")
    val views: Long = 0,
    @SerializedName("downloads")
    val downloads: Long = 0
)
