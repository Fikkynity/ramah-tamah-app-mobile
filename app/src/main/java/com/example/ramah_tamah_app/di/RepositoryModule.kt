package com.example.ramah_tamah_app.di

import com.example.ramah_tamah_app.ApiClient
import com.example.ramah_tamah_app.data.api.ApiService
import com.example.ramah_tamah_app.data.local.AppDatabase
import com.example.ramah_tamah_app.data.local.dao.AdminStatsDao
import com.example.ramah_tamah_app.data.local.dao.AttendanceDao
import com.example.ramah_tamah_app.data.local.dao.UserDao
import com.example.ramah_tamah_app.data.local.dao.WinnerDao
import com.example.ramah_tamah_app.data.repository.RamahTamahRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideApiService(): ApiService = ApiClient.apiService

    @Provides
    @Singleton
    fun provideUserDao(database: AppDatabase): UserDao = database.userDao()

    @Provides
    @Singleton
    fun provideAdminStatsDao(database: AppDatabase): AdminStatsDao = database.adminStatsDao()

    @Provides
    @Singleton
    fun provideWinnerDao(database: AppDatabase): WinnerDao = database.winnerDao()

    @Provides
    @Singleton
    fun provideAttendanceDao(database: AppDatabase): AttendanceDao = database.attendanceDao()

    @Provides
    @Singleton
    fun provideRepository(
        userDao: UserDao,
        adminStatsDao: AdminStatsDao,
        winnerDao: WinnerDao,
        attendanceDao: AttendanceDao,
        database: AppDatabase
    ): RamahTamahRepository = RamahTamahRepository(
        userDao = userDao,
        adminStatsDao = adminStatsDao,
        winnerDao = winnerDao,
        attendanceDao = attendanceDao,
        database = database
    )
}