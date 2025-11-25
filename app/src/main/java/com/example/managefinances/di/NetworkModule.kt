package com.example.managefinances.di

import com.example.managefinances.api.AssetApiService
import com.example.managefinances.api.FavoriteApiService
import com.example.managefinances.api.MarketApiService
import com.example.managefinances.api.RankingApiService
import com.example.managefinances.api.StockApiService
import com.example.managefinances.api.TradeApiService
import com.example.managefinances.api.UserApiService
import com.example.managefinances.util.SessionManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // 使用 10.0.2.2 以便在 Android 模拟器中访问本地主机
    private const val BASE_URL = "http://10.0.2.2:8080/"

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(sessionManager: SessionManager): Interceptor {
        return Interceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
            sessionManager.getAuthToken()?.let { token ->
                // 从令牌中提取用户ID
                val userId = token.split("-").last()
                requestBuilder.addHeader("X-User-Id", userId)
            }
            chain.proceed(requestBuilder.build())
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        authInterceptor: Interceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            // 设置日期格式，支持多种常见格式
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
            // 设置宽松模式，允许解析不同格式的日期
            .setLenient()
            .create()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideUserApiService(retrofit: Retrofit): UserApiService {
        return retrofit.create(UserApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideStockApiService(retrofit: Retrofit): StockApiService {
        return retrofit.create(StockApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideTradeApiService(retrofit: Retrofit): TradeApiService {
        return retrofit.create(TradeApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAssetApiService(retrofit: Retrofit): AssetApiService {
        return retrofit.create(AssetApiService::class.java)
    }
    
    @Provides
    @Singleton
    fun provideRankingApiService(retrofit: Retrofit): RankingApiService {
        return retrofit.create(RankingApiService::class.java)
    }
    
    @Provides
    @Singleton
    fun provideFavoriteApiService(retrofit: Retrofit): FavoriteApiService {
        return retrofit.create(FavoriteApiService::class.java)
    }
    
    @Provides
    @Singleton
    fun provideMarketApiService(retrofit: Retrofit): MarketApiService {
        return retrofit.create(MarketApiService::class.java)
    }
}