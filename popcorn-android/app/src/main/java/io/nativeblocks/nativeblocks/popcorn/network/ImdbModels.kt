package io.nativeblocks.nativeblocks.popcorn.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class TitleType(val value: String) {
    MOVIE("MOVIE"),
    TV_SERIES("TV_SERIES"),
    TV_MINI_SERIES("TV_MINI_SERIES"),
    TV_SPECIAL("TV_SPECIAL"),
    TV_MOVIE("TV_MOVIE"),
    SHORT("SHORT"),
    VIDEO("VIDEO"),
    VIDEO_GAME("VIDEO_GAME");

    companion object {
        fun all(): List<TitleType> = entries
    }
}

enum class SortBy(val value: String) {
    SORT_BY_USER_RATING("SORT_BY_USER_RATING"),
    SORT_BY_RELEASE_DATE("SORT_BY_RELEASE_DATE"),
    SORT_BY_POPULARITY("SORT_BY_POPULARITY")
}

enum class SortOrder(val value: String) {
    ASC("ASC"),
    DESC("DESC")
}

@Serializable
data class ListTitlesResponse(
    @SerialName("titles") val titles: List<Title> = emptyList(),
    @SerialName("nextPageToken") val nextPageToken: String? = null
)

@Serializable
data class Title(
    @SerialName("id") val id: String,
    @SerialName("primaryTitle") val primaryTitle: String? = null,
    @SerialName("originalTitle") val originalTitle: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("startYear") val startYear: Int? = null,
    @SerialName("endYear") val endYear: Int? = null,
    @SerialName("runtime") val runtime: Int? = null,
    @SerialName("genres") val genres: List<String> = emptyList(),
    @SerialName("rating") val rating: Rating? = null,
    @SerialName("primaryImage") val primaryImage: Image? = null,
    @SerialName("plot") val plot: String? = null
)

@Serializable
data class TitleDetail(
    @SerialName("id") val id: String,
    @SerialName("primaryTitle") val primaryTitle: String? = null,
    @SerialName("originalTitle") val originalTitle: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("startYear") val startYear: Int? = null,
    @SerialName("endYear") val endYear: Int? = null,
    @SerialName("runtime") val runtime: Int? = null,
    @SerialName("genres") val genres: List<String> = emptyList(),
    @SerialName("rating") val rating: Rating? = null,
    @SerialName("primaryImage") val primaryImage: Image? = null,
    @SerialName("plot") val plot: String? = null,
    @SerialName("directors") val directors: List<Person> = emptyList(),
    @SerialName("writers") val writers: List<Person> = emptyList(),
    @SerialName("stars") val stars: List<Person> = emptyList(),
    @SerialName("languages") val languages: List<String> = emptyList(),
    @SerialName("countries") val countries: List<String> = emptyList(),
    @SerialName("spokenLanguages") val spokenLanguages: List<String> = emptyList(),
    @SerialName("productionCountries") val productionCountries: List<String> = emptyList(),
    @SerialName("episodes") val episodes: EpisodesInfo? = null
)

@Serializable
data class Rating(
    @SerialName("aggregateRating") val aggregateRating: Double? = null,
    @SerialName("voteCount") val voteCount: Int? = null
)

@Serializable
data class Image(
    @SerialName("url") val url: String? = null,
    @SerialName("width") val width: Int? = null,
    @SerialName("height") val height: Int? = null,
    @SerialName("caption") val caption: String? = null
)

@Serializable
data class Person(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("image") val image: Image? = null,
    @SerialName("characters") val characters: List<String> = emptyList()
)

@Serializable
data class EpisodesInfo(
    @SerialName("seasons") val seasons: List<Season> = emptyList(),
    @SerialName("totalEpisodes") val totalEpisodes: Int? = null,
    @SerialName("totalSeasons") val totalSeasons: Int? = null
)

@Serializable
data class Season(
    @SerialName("seasonNumber") val seasonNumber: Int? = null,
    @SerialName("episodes") val episodes: List<Episode> = emptyList()
)

@Serializable
data class Episode(
    @SerialName("id") val id: String? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("episodeNumber") val episodeNumber: Int? = null,
    @SerialName("seasonNumber") val seasonNumber: Int? = null,
    @SerialName("releaseDate") val releaseDate: String? = null,
    @SerialName("plot") val plot: String? = null,
    @SerialName("rating") val rating: Rating? = null,
    @SerialName("runtime") val runtime: Int? = null,
    @SerialName("image") val image: Image? = null
)

@Serializable
data class ListInterestsResponse(
    @SerialName("categories") val categories: List<InterestCategory> = emptyList()
)

@Serializable
data class InterestCategory(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("interests") val interests: List<Interest> = emptyList()
)

@Serializable
data class Interest(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("image") val image: Image? = null
)
