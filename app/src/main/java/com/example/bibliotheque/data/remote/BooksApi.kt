package com.example.bibliotheque.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** API REST publique Google Books (aucune clé requise). */
interface BooksApi {
    @GET("volumes")
    suspend fun search(
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 24,
        @Query("printType") printType: String = "books"
    ): VolumesResponse

    @GET("volumes/{id}")
    suspend fun getVolume(@Path("id") id: String): VolumeDto
}

@Serializable
data class VolumesResponse(val items: List<VolumeDto> = emptyList())

@Serializable
data class VolumeDto(
    val id: String,
    val volumeInfo: VolumeInfoDto = VolumeInfoDto()
)

@Serializable
data class VolumeInfoDto(
    val title: String = "Sans titre",
    val authors: List<String> = emptyList(),
    val description: String? = null,
    val publishedDate: String? = null,
    val pageCount: Int? = null,
    val imageLinks: ImageLinksDto? = null
)

@Serializable
data class ImageLinksDto(val thumbnail: String? = null)
