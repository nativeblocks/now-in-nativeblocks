package io.nativeblocks.nativeblocks.popcorn.di

import io.nativeblocks.nativeblocks.popcorn.Nativeblocks
import io.nativeblocks.nativeblocks.popcorn.action.GetMostPopularTitlesAction
import io.nativeblocks.nativeblocks.popcorn.action.GetRecentReleasesAction
import io.nativeblocks.nativeblocks.popcorn.action.GetTitleDetailsAction
import io.nativeblocks.nativeblocks.popcorn.action.GetTopRatedTitlesAction
import io.nativeblocks.nativeblocks.popcorn.action.GoBackAction
import io.nativeblocks.nativeblocks.popcorn.action.NavigateToDetailAction
import io.nativeblocks.nativeblocks.popcorn.action.ParseTitleDetailAction
import io.nativeblocks.nativeblocks.popcorn.cache.CacheManager
import io.nativeblocks.nativeblocks.popcorn.network.CacheInterceptor
import io.nativeblocks.nativeblocks.popcorn.network.OfflineCacheInterceptor
import io.nativeblocks.nativeblocks.popcorn.network.RestApi
import io.nativeblocks.nativeblocks.popcorn.repository.MovieRepository
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import java.io.File

private const val CACHE_SIZE = 10L * 1024L * 1024L // 10 MB
private const val CACHE_MAX_AGE_MINUTES = 10

val appModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = false
        }
    }

    single {
        val context = androidContext()
        val cacheDir = File(context.cacheDir, "http_cache")
        val cache = Cache(cacheDir, CACHE_SIZE)

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        OkHttpClient.Builder()
            .cache(cache)
            .addInterceptor(OfflineCacheInterceptor(context))
            .addInterceptor(loggingInterceptor)
            .addNetworkInterceptor(CacheInterceptor(CACHE_MAX_AGE_MINUTES))
            .build()
    }

    single { RestApi(get(), get()) }

    single { CacheManager(androidContext()) }

    single { MovieRepository(get(), get(), get()) }

    factory { GetTopRatedTitlesAction(get(), get()) }
    factory { GetRecentReleasesAction(get(), get()) }
    factory { GetTitleDetailsAction(get(), get()) }
    factory { GetMostPopularTitlesAction(get(), get()) }
    factory { GoBackAction() }
    factory { NavigateToDetailAction() }
    factory { ParseTitleDetailAction(get()) }

    single {
        Nativeblocks(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get()
        )
    }
}
