package com.example.myapplication.ui.user.movie

import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.data.model.Movie
import com.example.myapplication.ui.adapter.CastAdapter
import com.example.myapplication.ui.auth.LoginActivity
import com.example.myapplication.ui.user.booking.ShowtimeUserFragment
import com.google.android.material.appbar.AppBarLayout
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import java.io.File

class MovieDetailUserFragment : Fragment() {

    private val viewModel: MovieDetailViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private var currentMovie: Movie? = null
    private var youTubePlayerView: YouTubePlayerView? = null
    private var activeYouTubePlayer: YouTubePlayer? = null
    private var isPlayerInitialized = false
    private var pendingAutoPlay = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_movie_detail_user, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val movieId = arguments?.getString("MOVIE_ID") ?: ""
        val appBarLayout = view.findViewById<AppBarLayout>(R.id.appBarLayout)
        val toolbar = view.findViewById<Toolbar>(R.id.toolbar)
        val nestedScroll = view.findViewById<NestedScrollView>(R.id.nestedScrollDetail)
        val layoutTrailerSection = view.findViewById<View>(R.id.layoutTrailerSection)
        val btnOpenTrailerYoutube = view.findViewById<Button>(R.id.btnOpenTrailerYoutube)

        youTubePlayerView = view.findViewById<YouTubePlayerView>(R.id.youtubePlayerView).also {
            viewLifecycleOwner.lifecycle.addObserver(it)
        }

        ViewCompat.setOnApplyWindowInsetsListener(toolbar) { v, insets ->
            val statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            v.setPadding(0, statusBarHeight, 0, 0)
            insets
        }

        toolbar.setNavigationOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        btnOpenTrailerYoutube.setOnClickListener {
            val videoId = currentMovie?.trailerId?.trim().orEmpty()
            if (videoId.isNotEmpty()) {
                val youtubeUrl = Uri.parse("https://www.youtube.com/watch?v=${Uri.encode(videoId)}")
                startActivity(Intent(Intent.ACTION_VIEW, youtubeUrl))
            }
        }

        view.findViewById<View>(R.id.fabTrailer).setOnClickListener {
            val movie = currentMovie
            val videoId = movie?.trailerId?.trim().orEmpty()
            if (movie == null || videoId.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Phim này chưa có video trailer. Hãy thêm bằng tài khoản Admin!",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            layoutTrailerSection.visibility = View.VISIBLE
            appBarLayout.setExpanded(false, true)
            nestedScroll.postDelayed({
                if (!isAdded) return@postDelayed
                val rect = Rect()
                layoutTrailerSection.getDrawingRect(rect)
                nestedScroll.offsetDescendantRectToMyCoords(layoutTrailerSection, rect)
                val targetY = (rect.top - (16 * resources.displayMetrics.density).toInt()).coerceAtLeast(0)
                nestedScroll.smoothScrollTo(0, targetY)
            }, 120)

            val player = activeYouTubePlayer
            if (player != null) {
                player.loadVideo(videoId, 0f)
            } else {
                pendingAutoPlay = true
                setupTrailerPlayer(videoId)
            }
        }

        view.findViewById<Button>(R.id.btnGoToShowtimes).setOnClickListener {
            val sessionManager = (requireActivity().application as MovieApplication).sessionManager
            if (!sessionManager.isLoggedIn) {
                Toast.makeText(requireContext(), "Vui lòng đăng nhập để đặt vé!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(requireActivity(), LoginActivity::class.java))
                return@setOnClickListener
            }

            currentMovie?.let { movie ->
                val fragment = ShowtimeUserFragment().apply {
                    arguments = Bundle().apply {
                        putString("MOVIE_ID", movie.id)
                        putString("MOVIE_TITLE", movie.title)
                    }
                }
                requireActivity().supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        }

        viewModel.movie.observe(viewLifecycleOwner) { movie ->
            currentMovie = movie
            if (movie != null) {
                bindMovieDetails(view, movie)
            }
        }

        viewModel.loadMovie(movieId)
    }

    private fun bindMovieDetails(view: View, movie: Movie) {
        view.findViewById<TextView>(R.id.tvDetailTitle).text = movie.title
        view.findViewById<TextView>(R.id.tvDetailTime).text = "${movie.duration} phút"
        view.findViewById<TextView>(R.id.tvDetailDate).text = "Khởi chiếu: ${movie.releaseDate}"
        view.findViewById<TextView>(R.id.tvDetailGenre).text = movie.genre
        view.findViewById<TextView>(R.id.tvDetailDirector).text = movie.director
        view.findViewById<TextView>(R.id.tvDetailDescription).text = movie.description

        val ivPoster = view.findViewById<ImageView>(R.id.ivDetailPoster)
        val rawImage = movie.image
        val context = requireContext()
        val cleanName = rawImage.replace("drawable:", "").replace(".jpg", "").replace(".png", "").trim().lowercase()
        val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)

        Log.d("IMAGE_DEBUG", "DetailFragment - Raw: $rawImage | Cleaned: $cleanName | ResID: $resId")

        val imageModel: Any = when {
            resId != 0 -> resId
            rawImage.startsWith("http") -> rawImage
            rawImage.isNotBlank() && File(rawImage).exists() -> File(rawImage)
            else -> android.R.drawable.ic_menu_gallery
        }

        Glide.with(this)
            .load(imageModel)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(ivPoster)

        val rvCast = view.findViewById<RecyclerView>(R.id.rvCast)
        val castList = movie.actors.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        rvCast.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rvCast.adapter = CastAdapter(castList)

        val layoutTrailerSection = view.findViewById<View>(R.id.layoutTrailerSection)
        val videoId = movie.trailerId.trim()
        if (videoId.isNotEmpty()) {
            layoutTrailerSection.visibility = View.VISIBLE
            setupTrailerPlayer(videoId)
        } else {
            layoutTrailerSection.visibility = View.GONE
        }
    }

    private fun setupTrailerPlayer(videoId: String) {
        val playerView = youTubePlayerView ?: return
        if (isPlayerInitialized) {
            if (pendingAutoPlay) {
                pendingAutoPlay = false
                activeYouTubePlayer?.loadVideo(videoId, 0f)
            } else {
                activeYouTubePlayer?.cueVideo(videoId, 0f)
            }
            return
        }

        isPlayerInitialized = true
        val options = IFramePlayerOptions.Builder(requireContext())
            .controls(1)
            .rel(0)
            .build()

        playerView.initialize(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                activeYouTubePlayer = youTubePlayer
                if (pendingAutoPlay) {
                    pendingAutoPlay = false
                    youTubePlayer.loadVideo(videoId, 0f)
                } else {
                    youTubePlayer.cueVideo(videoId, 0f)
                }
            }

            override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                if (!isAdded) return
                Toast.makeText(
                    requireContext(),
                    "Video không hỗ trợ phát nhúng ($error). Hãy bấm 'Mở YouTube'.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }, options)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        youTubePlayerView?.release()
        youTubePlayerView = null
        activeYouTubePlayer = null
        isPlayerInitialized = false
        pendingAutoPlay = false
    }
}
