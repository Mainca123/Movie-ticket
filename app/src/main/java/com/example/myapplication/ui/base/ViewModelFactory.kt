package com.example.myapplication.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.repository.AccountRepository
import com.example.myapplication.data.repository.MovieRepository
import com.example.myapplication.ui.login.LoginViewModel
import com.example.myapplication.ui.login.RegisterViewModel
import com.example.myapplication.ui.movie.MovieViewModel

class ViewModelFactory(private val repository: Any) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(repository as AccountRepository) as T
        } else if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegisterViewModel(repository as AccountRepository) as T
        } else if (modelClass.isAssignableFrom(MovieViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MovieViewModel(repository as MovieRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}