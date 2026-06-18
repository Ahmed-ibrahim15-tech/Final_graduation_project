package com.example.openfin.di

import com.example.openfin.BuildConfig
import com.example.openfin.core.network.AuthInterceptor
import com.example.openfin.core.network.TokenAuthenticator
import com.example.openfin.core.network.api.AccountApi
import com.example.openfin.core.network.api.AssistantApi
import com.example.openfin.core.network.api.AuthApi
import com.example.openfin.core.network.api.BudgetApi
import com.example.openfin.core.network.api.CategoryApi
import com.example.openfin.core.network.api.GoalApi
import com.example.openfin.core.network.api.RefreshApi
import com.example.openfin.core.network.api.SystemApi
import com.example.openfin.core.network.api.TransactionApi
import com.example.openfin.core.network.api.UserApi
import com.example.openfin.core.network.groq.GroqApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Client/Retrofit used only for token refresh — no [TokenAuthenticator], so refresh can't recurse. */
private val AUTH_CLIENT = named("authClient")
private val AUTH_RETROFIT = named("authRetrofit")

/** Standalone client/Retrofit for Groq Cloud (different host + bearer key, no backend auth). */
private val GROQ_CLIENT = named("groqClient")
private val GROQ_RETROFIT = named("groqRetrofit")

private fun buildRetrofit(json: Json, client: OkHttpClient): Retrofit =
    Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

val networkModule = module {

    single {
        Json {
            ignoreUnknownKeys = true   // backend leaks __v / extra fields (e.g. password)
            isLenient = true
            encodeDefaults = true
            explicitNulls = false
        }
    }

    single {
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }
    }

    // --- refresh pipeline (no auth interceptor, no authenticator) ---
    single(AUTH_CLIENT) {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .build()
    }
    single(AUTH_RETROFIT) { buildRetrofit(get(), get(AUTH_CLIENT)) }
    single { get<Retrofit>(AUTH_RETROFIT).create(RefreshApi::class.java) }

    single { AuthInterceptor(get()) }
    single { TokenAuthenticator(get(), get()) }

    // --- main pipeline (access token + 401 refresh) ---
    single {
        OkHttpClient.Builder()
            .addInterceptor(get<AuthInterceptor>())
            .addInterceptor(get<HttpLoggingInterceptor>())
            .authenticator(get<TokenAuthenticator>())
            .build()
    }
    single { buildRetrofit(get(), get<OkHttpClient>()) }

    // --- Groq pipeline (own host + Bearer key) ---
    single(GROQ_CLIENT) {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer ${BuildConfig.GROQ_API_KEY}")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(get<HttpLoggingInterceptor>())
            .build()
    }
    single(GROQ_RETROFIT) {
        Retrofit.Builder()
            .baseUrl(BuildConfig.GROQ_BASE_URL)
            .client(get(GROQ_CLIENT))
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
    }
    single { get<Retrofit>(GROQ_RETROFIT).create(GroqApi::class.java) }

    // --- API services (on the main client) ---
    single { get<Retrofit>().create(SystemApi::class.java) }
    single { get<Retrofit>().create(AuthApi::class.java) }
    single { get<Retrofit>().create(UserApi::class.java) }
    single { get<Retrofit>().create(CategoryApi::class.java) }
    single { get<Retrofit>().create(AccountApi::class.java) }
    single { get<Retrofit>().create(TransactionApi::class.java) }
    single { get<Retrofit>().create(BudgetApi::class.java) }
    single { get<Retrofit>().create(GoalApi::class.java) }
    single { get<Retrofit>().create(AssistantApi::class.java) }
}
