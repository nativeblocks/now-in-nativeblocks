package io.nativeblocks.nativeblocks.popcorn.di

import io.nativeblocks.nativeblocks.popcorn.Nativeblocks
import io.nativeblocks.nativeblocks.popcorn.action.GetInterestsAction
import io.nativeblocks.nativeblocks.popcorn.action.GetMostPopularTitlesAction
import io.nativeblocks.nativeblocks.popcorn.action.GetRecentReleasesAction
import io.nativeblocks.nativeblocks.popcorn.action.GetTitleDetailsAction
import io.nativeblocks.nativeblocks.popcorn.action.GetTitlesByInterestAction
import io.nativeblocks.nativeblocks.popcorn.action.GetTopRatedTitlesAction
import io.nativeblocks.nativeblocks.popcorn.network.RestApi
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module

val appModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = false
        }
    }

    single {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    single { RestApi(get(), get()) }

    factory { GetTopRatedTitlesAction(get(), get()) }
    factory { GetRecentReleasesAction(get(), get()) }
    factory { GetTitleDetailsAction(get(), get()) }
    factory { GetInterestsAction(get(), get()) }
    factory { GetTitlesByInterestAction(get(), get()) }
    factory { GetMostPopularTitlesAction(get(), get()) }

    single {
        Nativeblocks(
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
