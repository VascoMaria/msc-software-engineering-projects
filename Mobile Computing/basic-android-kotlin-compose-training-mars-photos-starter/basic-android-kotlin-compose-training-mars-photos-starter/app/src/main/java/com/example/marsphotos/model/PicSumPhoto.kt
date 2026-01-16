
package com.example.marsphotos.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * This data class defines a Mars photo which includes an ID, and the image URL.
 */
@Serializable
data class PicSumPhoto(
    val id: String,
    val author : String,
    val width: Int,
    val height : Int,
    val url : String,

    @SerialName(value = "download_url")
    var imgSrc: String
)