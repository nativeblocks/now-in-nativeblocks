package io.nativeblocks.nativeblocks.popcorn.network

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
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

@Immutable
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
    @SerialName("runtimeSeconds") val runtimeSeconds: Int? = null,
    @SerialName("genres") val genres: List<String> = emptyList(),
    @SerialName("rating") val rating: Rating? = null,
    @SerialName("metacritic") val metacritic: Metacritic? = null,
    @SerialName("primaryImage") val primaryImage: Image? = null,
    @SerialName("plot") val plot: String? = null,
    @SerialName("directors") val directors: List<Person> = emptyList(),
    @SerialName("writers") val writers: List<Person> = emptyList(),
    @SerialName("stars") val stars: List<Person> = emptyList(),
    @SerialName("languages") val languages: List<String> = emptyList(),
    @SerialName("countries") val countries: List<String> = emptyList(),
    @SerialName("spokenLanguages") val spokenLanguages: List<SpokenLanguage> = emptyList(),
    @SerialName("productionCountries") val productionCountries: List<ProductionCountry> = emptyList(),
    @SerialName("originCountries") val originCountries: List<OriginCountry> = emptyList(),
    @SerialName("interests") val interests: List<Interest> = emptyList(),
    @SerialName("episodes") val episodes: EpisodesInfo? = null
) {
    // Helper to get runtime in minutes
    val runtimeMinutes: Int?
        get() = runtime ?: runtimeSeconds?.let { it / 60 }
}

@Immutable
@Serializable
data class Rating(
    @SerialName("aggregateRating") val aggregateRating: Double? = null,
    @SerialName("voteCount") val voteCount: Int? = null
)

@Immutable
@Serializable
data class Image(
    @SerialName("url") val url: String? = null,
    @SerialName("width") val width: Int? = null,
    @SerialName("height") val height: Int? = null,
    @SerialName("caption") val caption: String? = null
)

@Immutable
@Serializable
data class Person(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("displayName") val displayName: String? = null,
    @SerialName("image") val image: Image? = null,
    @SerialName("primaryImage") val primaryImage: Image? = null,
    @SerialName("characters") val characters: List<String> = emptyList(),
    @SerialName("alternativeNames") val alternativeNames: List<String> = emptyList(),
    @SerialName("primaryProfessions") val primaryProfessions: List<String> = emptyList()
) {
    // Helper to get the best available name
    val effectiveName: String?
        get() = displayName ?: name

    // Helper to get the best available image
    val effectiveImage: Image?
        get() = primaryImage ?: image
}

@Immutable
@Serializable
data class EpisodesInfo(
    @SerialName("seasons") val seasons: List<Season> = emptyList(),
    @SerialName("totalEpisodes") val totalEpisodes: Int? = null,
    @SerialName("totalSeasons") val totalSeasons: Int? = null
)

@Immutable
@Serializable
data class Season(
    @SerialName("seasonNumber") val seasonNumber: Int? = null,
    @SerialName("episodes") val episodes: List<Episode> = emptyList()
)

@Immutable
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

@Immutable
@Serializable
data class Metacritic(
    @SerialName("score") val score: Int? = null,
    @SerialName("reviewCount") val reviewCount: Int? = null
)

@Immutable
@Serializable
data class SpokenLanguage(
    @SerialName("code") val code: String? = null,
    @SerialName("name") val name: String? = null
)

@Immutable
@Serializable
data class ProductionCountry(
    @SerialName("code") val code: String? = null,
    @SerialName("name") val name: String? = null
)

@Immutable
@Serializable
data class OriginCountry(
    @SerialName("code") val code: String? = null,
    @SerialName("name") val name: String? = null
)

@Immutable
@Serializable
data class Interest(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("isSubgenre") val isSubgenre: Boolean? = null
)

@Immutable
@Serializable
data class BatchGetTitlesResponse(
    @SerialName("titles") val titles: List<Title> = emptyList()
)

enum class MovieCategory {
    TopRated,
    RecentRelease,
    MostPopular
}

data class CuratedMovie(
    val category: MovieCategory,
    val title: String,
    val imdbId: String
)

object CuratedMovies {
    val movies = listOf(
        // --- Top Rated (All-Time Classics) ---
        CuratedMovie(MovieCategory.TopRated, "The Shawshank Redemption", "tt0111161"),
        CuratedMovie(MovieCategory.TopRated, "The Godfather", "tt0068646"),
        CuratedMovie(MovieCategory.TopRated, "The Dark Knight", "tt0468569"),
        CuratedMovie(MovieCategory.TopRated, "Schindler's List", "tt0108052"),
        CuratedMovie(MovieCategory.TopRated, "12 Angry Men", "tt0050083"),
        CuratedMovie(MovieCategory.TopRated, "Pulp Fiction", "tt0110912"),
        CuratedMovie(MovieCategory.TopRated, "Inception", "tt1375666"),
        CuratedMovie(MovieCategory.TopRated, "Fight Club", "tt0137523"),
        CuratedMovie(MovieCategory.TopRated, "Forrest Gump", "tt0109830"),
        CuratedMovie(MovieCategory.TopRated, "The Matrix", "tt0133093"),

        // --- Recent Release (2025 - Early 2026) ---
        CuratedMovie(MovieCategory.RecentRelease, "How to Train Your Dragon", "tt26743210"),
        CuratedMovie(MovieCategory.RecentRelease, "28 Years Later: The Bone Temple", "tt32141377"),
        CuratedMovie(MovieCategory.RecentRelease, "Flow", "tt4772188"),
        CuratedMovie(MovieCategory.RecentRelease, "Nosferatu", "tt5040012"),
        CuratedMovie(MovieCategory.RecentRelease, "Mickey 17", "tt12299608"),
        CuratedMovie(MovieCategory.RecentRelease, "Gladiator II", "tt9218128"),
        CuratedMovie(MovieCategory.RecentRelease, "Dune: Part Two", "tt15239678"),

        // --- Most Popular (Trending & Anticipated) ---
        CuratedMovie(MovieCategory.MostPopular, "The Odyssey", "tt33764258"),
        CuratedMovie(MovieCategory.MostPopular, "Avengers: Doomsday", "tt21357150"),
        CuratedMovie(MovieCategory.MostPopular, "Project Hail Mary", "tt12042730"),
        CuratedMovie(MovieCategory.MostPopular, "Spider-Man: Brand New Day", "tt22084616"),
        CuratedMovie(MovieCategory.MostPopular, "Michael", "tt1560220"),
        CuratedMovie(MovieCategory.MostPopular, "Avatar: Fire and Ash", "tt1757678"),
        CuratedMovie(MovieCategory.MostPopular, "Superman", "tt1560640"),
        CuratedMovie(MovieCategory.MostPopular, "The Wild Robot", "tt29623480"),
        CuratedMovie(MovieCategory.MostPopular, "Interstellar", "tt0816692"),
        CuratedMovie(MovieCategory.MostPopular, "Get Out", "tt5052448")
    )

    fun getByCategory(category: MovieCategory): List<CuratedMovie> =
        movies.filter { it.category == category }

    fun getAllUniqueImdbIds(): List<String> =
        movies.map { it.imdbId }.distinct()
}