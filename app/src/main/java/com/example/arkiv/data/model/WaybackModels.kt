package com.example.arkiv.data.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

/**
 * Response for Wayback Machine Availability API (https://archive.org/wayback/available)
 */
@Keep
data class WaybackResponse(
    @SerializedName("url")
    val url: String? = null,
    @SerializedName("archived_snapshots")
    val archivedSnapshots: ArchivedSnapshots? = null
)

@Keep
data class ArchivedSnapshots(
    @SerializedName("closest")
    val closest: Snapshot? = null
)

@Keep
data class Snapshot(
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("available")
    val available: Boolean = false,
    @SerializedName("url")
    val url: String? = null,
    @SerializedName("timestamp")
    val timestamp: String? = null
)
