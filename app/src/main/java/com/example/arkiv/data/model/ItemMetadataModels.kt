package com.example.arkiv.data.model

import androidx.annotation.Keep
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/**
 * Item Metadata API response wrapper (https://archive.org/metadata/{identifier})
 */
@Keep
data class ItemMetadataResponse(
    @SerializedName("created")
    val created: Long? = null,
    @SerializedName("d1")
    val serverPrimary: String? = null,
    @SerializedName("d2")
    val serverSecondary: String? = null,
    @SerializedName("dir")
    val dir: String? = null,
    @SerializedName("files")
    val files: List<FileMetadata> = emptyList(),
    @SerializedName("files_count")
    val filesCount: Int = 0,
    @SerializedName("item_size")
    val itemSize: Long = 0,
    @SerializedName("metadata")
    val metadata: ItemMetadata? = null,
    @SerializedName("server")
    val server: String? = null,
    @SerializedName("uniq")
    val uniq: Long? = null
)

/**
 * Metadata fields inside item metadata response
 */
@Keep
data class ItemMetadata(
    @SerializedName("identifier")
    val identifier: String? = null,
    @SerializedName("title")
    val rawTitle: JsonElement? = null,
    @SerializedName("creator")
    val rawCreator: JsonElement? = null,
    @SerializedName("mediatype")
    val mediatype: String? = null,
    @SerializedName("description")
    val rawDescription: JsonElement? = null,
    @SerializedName("date")
    val date: String? = null,
    @SerializedName("year")
    val year: String? = null,
    @SerializedName("licenseurl")
    val licenseUrl: String? = null,
    @SerializedName("publicdate")
    val publicDate: String? = null,
    @SerializedName("uploader")
    val uploader: String? = null,
    @SerializedName("collection")
    val rawCollection: JsonElement? = null
) {
    val title: String
        get() = parseJsonElementAsString(rawTitle) ?: identifier ?: "Untitled Item"

    val creator: String?
        get() = parseJsonElementAsString(rawCreator)

    val description: String?
        get() = parseJsonElementAsString(rawDescription)

    private fun parseJsonElementAsString(element: JsonElement?): String? {
        if (element == null || element.isJsonNull) return null
        return if (element.isJsonArray) {
            val array = element.asJsonArray
            if (array.size() > 0) array.map { it.asString }.joinToString(", ") else null
        } else if (element.isJsonPrimitive) {
            element.asString
        } else {
            element.toString()
        }
    }
}

/**
 * Metadata for individual files stored within an Internet Archive item.
 */
@Keep
data class FileMetadata(
    @SerializedName("name")
    val name: String = "",
    @SerializedName("source")
    val source: String? = null,
    @SerializedName("format")
    val format: String? = null,
    @SerializedName("size")
    val size: String? = null,
    @SerializedName("md5")
    val md5: String? = null,
    @SerializedName("crc32")
    val crc32: String? = null,
    @SerializedName("sha1")
    val sha1: String? = null,
    @SerializedName("title")
    val title: String? = null,
    @SerializedName("album")
    val album: String? = null,
    @SerializedName("artist")
    val artist: String? = null,
    @SerializedName("track")
    val track: String? = null,
    @SerializedName("height")
    val height: String? = null,
    @SerializedName("width")
    val width: String? = null
) {
    /**
     * Constructs direct download URL for this file:
     * https://archive.org/download/{identifier}/{filename}
     */
    fun getDownloadUrl(identifier: String): String {
        return "https://archive.org/download/$identifier/$name"
    }

    /**
     * Readable file size formatted with units (KB, MB, GB)
     */
    val formattedSize: String
        get() {
            val bytes = size?.toLongOrNull() ?: return "Unknown size"
            return when {
                bytes >= 1_073_741_824 -> String.format(java.util.Locale.US, "%.2f GB", bytes / 1_073_741_824.0)
                bytes >= 1_048_576 -> String.format(java.util.Locale.US, "%.2f MB", bytes / 1_048_576.0)
                bytes >= 1024 -> String.format(java.util.Locale.US, "%.2f KB", bytes / 1024.0)
                else -> "$bytes B"
            }
        }
}
