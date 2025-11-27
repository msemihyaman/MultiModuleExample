package com.msy.data.di

import android.content.Context
import androidx.room.Room
import com.msy.data.local.AppDatabase
import com.msy.data.local.dao.ExampleDao
import com.msy.data.remote.MultiModuleExampleApi
import com.msy.data.repository.ExampleDataRepositoryImpl
import com.msy.domain.repository.ExampleDataRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideRetrofitApi(): MultiModuleExampleApi {
        return Retrofit.Builder()
            .baseUrl("https://mpb0d165f65840313a0b.free.beeceptor.com")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MultiModuleExampleApi::class.java)
    }

    @Provides
    @Singleton
    fun provideExampleDataRepository(api: MultiModuleExampleApi, dao: ExampleDao): ExampleDataRepository {
        return ExampleDataRepositoryImpl(api, dao)
    }

    @Provides
    @Singleton
    fun provideRoomDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "example_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideExampleDao(database: AppDatabase): ExampleDao {
        return database.exampleDao()
    }
}

