package ru.mks14.devlook.data.di

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import ru.mks14.devlook.data.network.AuthInterceptor
import ru.mks14.devlook.data.network.GithubApi
import ru.mks14.devlook.data.network.GithubAuth
import ru.mks14.devlook.data.network.GithubErrorMapper
import ru.mks14.devlook.data.network.TokenProvider
import kotlin.time.Duration.Companion.seconds

private const val GITHUB_BASE_URL = "https://api.github.com/"

val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }

    single { GithubErrorMapper(get()) }


    single<OkHttpClient> {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(get<TokenProvider>()))
            .connectTimeout(30.seconds)
            .readTimeout(30.seconds)
            .writeTimeout(30.seconds)
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(GITHUB_BASE_URL)
            .addConverterFactory(
                get<Json>().asConverterFactory("application/json".toMediaType())
            )
            .build().create<GithubAuth>()
    }

    single {
        Retrofit.Builder()
            .baseUrl(GITHUB_BASE_URL)
            .client(get<OkHttpClient>())
            .addConverterFactory(
                get<Json>().asConverterFactory("application/json".toMediaType())
            )
            .build().create<GithubApi>()
    }
}
