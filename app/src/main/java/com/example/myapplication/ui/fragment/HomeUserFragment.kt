package com.example.myapplication.ui.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.model.Movie
import com.example.myapplication.adapter.MovieUserAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.example.myapplication.adapter.BannerAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class HomeUserFragment : Fragment() {

    private lateinit var rvNowShowing: RecyclerView
    private lateinit var rvUpcoming: RecyclerView
    private lateinit var tvGreeting: TextView
    private lateinit var vpBanner: ViewPager2
    private lateinit var tabIndicator: TabLayout

    private lateinit var nowShowingAdapter: MovieUserAdapter
    private lateinit var upcomingAdapter: MovieUserAdapter
    private lateinit var bannerAdapter: BannerAdapter

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_home_user, container, false)

        dbHelper = DatabaseHelper(requireContext())
        rvNowShowing = view.findViewById(R.id.rvNowShowing)
        rvUpcoming = view.findViewById(R.id.rvUpcoming)
        tvGreeting = view.findViewById(R.id.tvUserGreeting)
        vpBanner = view.findViewById(R.id.vpBanner)
        tabIndicator = view.findViewById(R.id.tabIndicator)

        val sharedPref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("IS_LOGGED_IN", false)
        val userName = sharedPref.getString("FULLNAME", "")

        if (isLoggedIn && !userName.isNullOrEmpty()) {
            tvGreeting.text = "$userName!"
        } else {
            tvGreeting.text = "Chào bạn mới!"
        }

        val tvViewAllNow = view.findViewById<TextView>(R.id.tvViewAllNow)
        val tvViewAllUp = view.findViewById<TextView>(R.id.tvViewAllUp)

        val viewAllClickListener = View.OnClickListener {
            requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation).selectedItemId = R.id.nav_movies
        }

        tvViewAllNow.setOnClickListener(viewAllClickListener)
        tvViewAllUp.setOnClickListener(viewAllClickListener)

        setupRecyclerViews()
        loadData()

        return view
    }

    private fun setupRecyclerViews() {
        rvNowShowing.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rvUpcoming.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        val onBookAction: (Movie) -> Unit = { selectedMovie ->
            val bundle = Bundle().apply {
                putString("MOVIE_ID", selectedMovie.id)
            }
            val fragment = MovieDetailUserFragment()
            fragment.arguments = bundle

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        nowShowingAdapter = MovieUserAdapter(listOf<Movie>(), onBookAction)
        upcomingAdapter = MovieUserAdapter(listOf<Movie>(), onBookAction)
        bannerAdapter = BannerAdapter(listOf<Movie>(), onBookAction)

        rvNowShowing.adapter = nowShowingAdapter
        rvUpcoming.adapter = upcomingAdapter
        vpBanner.adapter = bannerAdapter
    }

    private fun loadData() {
        lifecycleScope.launch(Dispatchers.IO) {
            val allMovies = dbHelper.getAllMovies()
            
            // For a prototype, we just split the list. 
            val halfPoint = allMovies.size / 2
            val nowShowingList = allMovies.take(halfPoint)
            val upcomingList = allMovies.drop(halfPoint)
            
            // FETCH EXACTLY 3 FEATURED MOVIES
            val bannerList = allMovies.shuffled().take(3)

            withContext(Dispatchers.Main) {
                nowShowingAdapter.updateData(nowShowingList)
                upcomingAdapter.updateData(upcomingList)
                bannerAdapter.updateData(bannerList)
                
                // Attach Mediator only after data is loaded to be safe
                if (vpBanner.adapter != null && vpBanner.adapter!!.itemCount > 0) {
                    TabLayoutMediator(tabIndicator, vpBanner) { _, _ -> }.attach()
                }
            }
        }
    }
}