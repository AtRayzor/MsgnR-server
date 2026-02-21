package dev.timray.messager.di

import android.content.Context
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.timray.messager.data.credentials.CredentialsManager
import dev.timray.messager.data.repositories.UserRepository
import dev.timray.messager.data.services.AuthApiService
import dev.timray.messager.services.RegistrationService
import dev.timray.messager.services.UserManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

const val BASE_URL: String = "http://10.0.2.2:5050/api/v1/"

@Module
@InstallIn(SingletonComponent::class)
object MessageRExternalDependenciesModule {
    @Singleton
    @Provides
    fun providesGson() = Gson()

    @Singleton
    @Provides
    fun providesOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.level = HttpLoggingInterceptor.Level.BODY

        return OkHttpClient
            .Builder()
            .addInterceptor(loggingInterceptor)
            .pingInterval(5, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .connectTimeout(60, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Singleton
    @Provides
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit = Retrofit.Builder()
        .addConverterFactory(GsonConverterFactory.create())
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .build()

}

@Module
@InstallIn(SingletonComponent::class)
class MessageRSingletonModule {
    @Singleton
    @Provides
    fun provideUserRepository(
        authApiService: AuthApiService,
        credentialsManager: CredentialsManager,
        gson: Gson
    ): UserRepository {
        return UserRepository(authApiService, credentialsManager, gson)
    }

    @Singleton
    @Provides
    fun providesRegistrationService(authApiService: AuthApiService, gson: Gson) =
        RegistrationService(authApiService, gson)


    @Singleton
    @Provides
    fun providesSignInService(
        authApiService: AuthApiService,
        userRepository: UserRepository,
        credentialsManager: CredentialsManager,
        gson: Gson
    ) =
        UserManager(authApiService, userRepository, credentialsManager, gson)

    @Singleton
    @Provides
    fun providesCredentialsManager(@ApplicationContext appContext: Context) =
        CredentialsManager(appContext)


    @Singleton
    @Provides
    fun providesAuthApiService(retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)
}