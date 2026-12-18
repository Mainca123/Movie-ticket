package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.local.db.AppDatabase
import com.example.myapplication.data.repository.AccountRepository
import com.example.myapplication.data.repository.MovieRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class MovieApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val accountRepository by lazy { AccountRepository(database.accountDao()) }
    val movieRepository by lazy { MovieRepository(database.movieDao()) }
}