package com.example.upscmate.di

import com.example.upscmate.util.FirebaseAppCheckInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp // Corrected import
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

/**
 * Qualifier for Firebase-specific OkHttp client
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class FirebaseOkHttpClient

/**
 * Module for network-related dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Provides a Firebase-specific OkHttp client with custom timeout settings
     * and retry logic for API requests
     */
    @FirebaseOkHttpClient
    @Provides
    @Singleton
    fun provideFirebaseOkHttpClient(
        appCheckInterceptor: FirebaseAppCheckInterceptor
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(15L, TimeUnit.SECONDS)
            .readTimeout(20L, TimeUnit.SECONDS)
            .writeTimeout(20L, TimeUnit.SECONDS)
            // Add app check token to Firebase requests
            .addInterceptor(appCheckInterceptor)
            .addInterceptor(createLoggingInterceptor())
            // Add retry logic for failed requests (excluding AppCheck endpoints)
            .addInterceptor { chain ->
                val request = chain.request()
                var response = try {
                    chain.proceed(request)
                } catch (e: Exception) {
                    // Don't retry AppCheck endpoints to avoid rate limiting
                    if (request.url.toString().contains("/appCheck/")) {
                        throw e
                    }

                    Timber.w("Request failed, retrying once: ${request.url}")
                    // Small delay before retry
                    Thread.sleep(1000)
                    // Try once more
                    chain.proceed(request)
                }

                // Check if we got a server error (5xx)
                if (response.code >= 500) {
                    // Don't retry AppCheck endpoints to avoid rate limiting
                    if (!request.url.toString().contains("/appCheck/")) {
                        response.close()
                        Timber.w("Got ${response.code} response, retrying once: ${request.url}")
                        // Small delay before retry
                        Thread.sleep(1000)
                        // Try once more
                        response = chain.proceed(request)
                    }
                }

                response
            }

        return builder.build()
    }

    @Provides
    @Singleton
    fun provideKtorClient(@FirebaseOkHttpClient okHttpClient: OkHttpClient): HttpClient {
        return HttpClient(OkHttp) {
            engine {
                this.preconfigured = okHttpClient
            }
        }
    }

    private fun createLoggingInterceptor(): Interceptor {
        return Interceptor { chain ->
            val request = chain.request()
            val startTime = System.currentTimeMillis()

            // Log request
            if (com.example.upscmate.BuildConfig.DEBUG) {
                Timber.d("Sending request: ${request.method} ${request.url}")
            }

            // Execute request and catch any network errors
            try {
                val response = chain.proceed(request)
                val endTime = System.currentTimeMillis()
                val duration = endTime - startTime

                // Log response
                if (com.example.upscmate.BuildConfig.DEBUG) {
                    Timber.d("Received response for ${request.url} in ${duration}ms: ${response.code}")
                }

                response
            } catch (e: Exception) {
                Timber.e(e, "Network error for ${request.url}")
                throw e
            }
        }
    }
}