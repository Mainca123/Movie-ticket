package com.example.myapplication.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.myapplication.R
import com.example.myapplication.ui.user.booking.SeatSelectionUserFragment
import com.example.myapplication.ui.user.booking.ShowtimeUserFragment
import com.example.myapplication.ui.user.chatbot.AiChatbotBottomSheet
import com.example.myapplication.ui.user.home.HomeUserFragment
import com.example.myapplication.ui.user.movie.MovieDetailUserFragment
import com.example.myapplication.ui.user.movie.MoviesUserFragment
import com.example.myapplication.ui.user.profile.MyProfileUserFragment
import com.example.myapplication.ui.user.ticket.MyTicketsUserFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HomeActivity : AppCompatActivity() {

    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        bottomNavigationView = findViewById(R.id.bottom_navigation)

        if (savedInstanceState == null) {
            loadFragment(HomeUserFragment())
        }

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeUserFragment())
                    true
                }
                R.id.nav_movies -> {
                    loadFragment(MoviesUserFragment())
                    true
                }
                R.id.nav_tickets -> {
                    loadFragment(MyTicketsUserFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(MyProfileUserFragment())
                    true
                }
                else -> false
            }
        }

        if (savedInstanceState == null) {
            bottomNavigationView.selectedItemId = R.id.nav_home
        }

        val fabChatbot = findViewById<FloatingActionButton>(R.id.fabChatbot)
        fabChatbot.setOnClickListener {
            AiChatbotBottomSheet().show(supportFragmentManager, "AiChatbot")
        }

        supportFragmentManager.registerFragmentLifecycleCallbacks(
            object : FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentResumed(fm: FragmentManager, f: Fragment) {
                    if (f.id == R.id.fragment_container) {
                        val hideChat = f is MovieDetailUserFragment ||
                            f is ShowtimeUserFragment ||
                            f is SeatSelectionUserFragment
                        fabChatbot.visibility = if (hideChat) View.GONE else View.VISIBLE
                    }
                }
            },
            false
        )

        handleWidgetIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetIntent(intent)
    }

    private fun handleWidgetIntent(intent: Intent?) {
        val movieId = intent?.getStringExtra(EXTRA_OPEN_MOVIE_ID)?.trim().orEmpty()
        if (movieId.isNotEmpty()) {
            intent?.removeExtra(EXTRA_OPEN_MOVIE_ID)
            val detailFragment = MovieDetailUserFragment().apply {
                arguments = Bundle().apply {
                    putString("MOVIE_ID", movieId)
                }
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, detailFragment)
                .addToBackStack(null)
                .commit()
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    companion object {
        const val EXTRA_OPEN_MOVIE_ID = "EXTRA_OPEN_MOVIE_ID"
    }
}
