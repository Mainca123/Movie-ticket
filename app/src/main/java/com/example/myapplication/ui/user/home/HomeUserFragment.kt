package com.example.myapplication.ui.user.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.data.model.Movie
import com.example.myapplication.ui.adapter.BannerAdapter
import com.example.myapplication.ui.adapter.MovieGridAdapter
import com.example.myapplication.ui.auth.LoginActivity
import com.example.myapplication.ui.user.movie.MovieDetailUserFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class HomeUserFragment : Fragment() {

    private val viewModel: HomeUserViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var tvGreeting: TextView
    private lateinit var vpBanner: ViewPager2
    private lateinit var layoutBannerIndicators: LinearLayout
    private lateinit var rvMovieGrid: RecyclerView

    private lateinit var tvTabUpcoming: TextView
    private lateinit var tvTabNowShowing: TextView
    private lateinit var tvTabEarlyShow: TextView
    private lateinit var indicatorUpcoming: View
    private lateinit var indicatorNowShowing: View
    private lateinit var indicatorEarlyShow: View

    private lateinit var bannerAdapter: BannerAdapter
    private lateinit var movieGridAdapter: MovieGridAdapter
    private var autoSlideJob: Job? = null

    private val bannerPageCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            super.onPageSelected(position)
            updateBannerIndicators(position)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_home_user, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvGreeting = view.findViewById(R.id.tvUserGreeting)
        vpBanner = view.findViewById(R.id.vpBanner)
        layoutBannerIndicators = view.findViewById(R.id.layoutBannerIndicators)
        rvMovieGrid = view.findViewById(R.id.rvHomeMovieGrid)

        tvTabUpcoming = view.findViewById(R.id.tvTabUpcoming)
        tvTabNowShowing = view.findViewById(R.id.tvTabNowShowing)
        tvTabEarlyShow = view.findViewById(R.id.tvTabEarlyShow)
        indicatorUpcoming = view.findViewById(R.id.indicatorUpcoming)
        indicatorNowShowing = view.findViewById(R.id.indicatorNowShowing)
        indicatorEarlyShow = view.findViewById(R.id.indicatorEarlyShow)

        val sessionManager = (requireActivity().application as MovieApplication).sessionManager
        val isLoggedIn = sessionManager.isLoggedIn && sessionManager.fullName.isNotEmpty()
        tvGreeting.text = if (isLoggedIn) sessionManager.fullName else "Đăng nhập"

        view.findViewById<View>(R.id.btnHomeAccountPill).setOnClickListener {
            if (isLoggedIn) {
                requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation).selectedItemId =
                    R.id.nav_profile
            } else {
                startActivity(Intent(requireActivity(), LoginActivity::class.java))
            }
        }

        view.findViewById<View>(R.id.tabUpcoming).setOnClickListener {
            viewModel.selectTab(HomeUserViewModel.TAB_UPCOMING)
        }
        view.findViewById<View>(R.id.tabNowShowing).setOnClickListener {
            viewModel.selectTab(HomeUserViewModel.TAB_NOW_SHOWING)
        }
        view.findViewById<View>(R.id.tabEarlyShow).setOnClickListener {
            viewModel.selectTab(HomeUserViewModel.TAB_EARLY)
        }

        setupViews()
        vpBanner.registerOnPageChangeCallback(bannerPageCallback)
        observeViewModel()
        viewModel.loadHomeData()
    }

    private fun setupViews() {
        val openMovieDetail: (Movie) -> Unit = { selectedMovie ->
            val fragment = MovieDetailUserFragment().apply {
                arguments = Bundle().apply {
                    putString("MOVIE_ID", selectedMovie.id)
                }
            }
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        bannerAdapter = BannerAdapter(emptyList(), openMovieDetail)
        vpBanner.adapter = bannerAdapter

        movieGridAdapter = MovieGridAdapter(emptyList(), openMovieDetail)
        rvMovieGrid.layoutManager = GridLayoutManager(requireContext(), 3)
        rvMovieGrid.adapter = movieGridAdapter
    }

    private fun observeViewModel() {
        viewModel.selectedTab.observe(viewLifecycleOwner) { tabIndex ->
            updateTabAppearance(tabIndex)
        }
        viewModel.displayedMovies.observe(viewLifecycleOwner) { movies ->
            movieGridAdapter.updateData(movies)
        }
        viewModel.bannerMovies.observe(viewLifecycleOwner) { bannerList ->
            bannerAdapter.updateData(bannerList)
            setupBannerIndicators(bannerList.size)
            updateBannerIndicators(vpBanner.currentItem.coerceIn(0, (bannerList.size - 1).coerceAtLeast(0)))
            startAutoSlide(bannerList.size)
        }
    }

    private fun updateTabAppearance(selectedTab: Int) {
        val activeColor = ContextCompat.getColor(requireContext(), R.color.primary_brand)
        val inactiveColor = 0xFF94A3B8.toInt()
        val transparent = android.graphics.Color.TRANSPARENT

        val tabs = listOf(
            Triple(HomeUserViewModel.TAB_UPCOMING, tvTabUpcoming, indicatorUpcoming),
            Triple(HomeUserViewModel.TAB_NOW_SHOWING, tvTabNowShowing, indicatorNowShowing),
            Triple(HomeUserViewModel.TAB_EARLY, tvTabEarlyShow, indicatorEarlyShow)
        )
        for ((index, textView, indicator) in tabs) {
            val active = index == selectedTab
            textView.setTextColor(if (active) activeColor else inactiveColor)
            textView.textSize = if (active) 13f else 12f
            indicator.setBackgroundColor(if (active) activeColor else transparent)
        }
    }

    private fun setupBannerIndicators(count: Int) {
        layoutBannerIndicators.removeAllViews()
        if (count <= 1) return

        val density = resources.displayMetrics.density
        val dotHeight = (6 * density).toInt()
        val dotMargin = (3 * density).toInt()

        for (i in 0 until count) {
            val dot = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(dotHeight, dotHeight).apply {
                    setMargins(dotMargin, 0, dotMargin, 0)
                }
                background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_banner_dot_inactive)
                setOnClickListener { vpBanner.setCurrentItem(i, true) }
            }
            layoutBannerIndicators.addView(dot)
        }
    }

    private fun updateBannerIndicators(activePosition: Int) {
        val count = layoutBannerIndicators.childCount
        if (count == 0) return

        val density = resources.displayMetrics.density
        val activeWidth = (22 * density).toInt()
        val inactiveWidth = (6 * density).toInt()
        val dotHeight = (6 * density).toInt()
        val dotMargin = (3 * density).toInt()

        for (i in 0 until count) {
            val dot = layoutBannerIndicators.getChildAt(i)
            val isActive = i == activePosition
            dot.layoutParams = LinearLayout.LayoutParams(
                if (isActive) activeWidth else inactiveWidth,
                dotHeight
            ).apply {
                setMargins(dotMargin, 0, dotMargin, 0)
            }
            dot.background = ContextCompat.getDrawable(
                requireContext(),
                if (isActive) R.drawable.bg_banner_dot_active else R.drawable.bg_banner_dot_inactive
            )
        }
    }

    private fun startAutoSlide(count: Int) {
        autoSlideJob?.cancel()
        if (count <= 1) return
        autoSlideJob = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                delay(4000)
                val nextItem = (vpBanner.currentItem + 1) % count
                vpBanner.setCurrentItem(nextItem, true)
            }
        }
    }

    override fun onDestroyView() {
        autoSlideJob?.cancel()
        autoSlideJob = null
        vpBanner.unregisterOnPageChangeCallback(bannerPageCallback)
        super.onDestroyView()
    }
}
