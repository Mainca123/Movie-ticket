package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.CastAdapter
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.util.Log

class MovieDetailUserFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_movie_detail_user, container, false)
        dbHelper = DatabaseHelper(requireContext())

        val movieId = arguments?.getString("MOVIE_ID") ?: ""
        val movie = dbHelper.getAllMovies().find { it.id == movieId }

        if (movie != null) {
            // Populate basic info
            view.findViewById<TextView>(R.id.tvDetailTitle).text = movie.title
            view.findViewById<TextView>(R.id.tvDetailTime).text = "${movie.duration} phút"
            view.findViewById<TextView>(R.id.tvDetailDate).text = "Khởi chiếu: ${movie.releaseDate}"
            view.findViewById<TextView>(R.id.tvDetailGenre).text = movie.genre
            view.findViewById<TextView>(R.id.tvDetailDirector).text = movie.director
            view.findViewById<TextView>(R.id.tvDetailDescription).text = movie.description

            // Backdrop handling
            val ivPoster = view.findViewById<ImageView>(R.id.ivDetailPoster)
            val rawImage = movie.image ?: ""
            val context = requireContext()

            val cleanName = rawImage.replace("drawable:", "").replace(".jpg", "").replace(".png", "").trim().lowercase()
            val resId = context.resources.getIdentifier(cleanName, "drawable", context.packageName)
            
            Log.d("IMAGE_DEBUG", "DetailFragment - Raw: $rawImage | Cleaned: $cleanName | ResID: $resId")

            com.bumptech.glide.Glide.with(this)
                .load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(ivPoster)

            // Cast RecyclerView logic
            val rvCast = view.findViewById<RecyclerView>(R.id.rvCast)
            val castList = movie.actors.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            rvCast.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            rvCast.adapter = CastAdapter(castList)
        }

        // FAB Trailer handling
        view.findViewById<View>(R.id.fabTrailer).setOnClickListener {
            Toast.makeText(context, "Trailer hiện không khả dụng cho bản mẫu này", Toast.LENGTH_SHORT).show()
        }

        // Back navigation through toolbar
        val toolbar = view.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        
        // Fix for "Back button too high" - apply status bar insets as padding
        ViewCompat.setOnApplyWindowInsetsListener(toolbar) { v, insets ->
            val statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            v.setPadding(0, statusBarHeight, 0, 0)
            insets
        }

        toolbar.setNavigationOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        // Book tickets action
        view.findViewById<Button>(R.id.btnGoToShowtimes).setOnClickListener {
            val sharedPref = requireActivity().getSharedPreferences("UserSession", android.content.Context.MODE_PRIVATE)
            val isLoggedIn = sharedPref.getBoolean("IS_LOGGED_IN", false)

            if (!isLoggedIn) {
                Toast.makeText(requireContext(), "Vui lòng đăng nhập để đặt vé!", Toast.LENGTH_SHORT).show()
                startActivity(android.content.Intent(requireActivity(), com.example.myapplication.ui.activity.LoginActivity::class.java))
                return@setOnClickListener
            }

            if (movie != null) {
                val bundle = Bundle().apply {
                    putString("MOVIE_ID", movie.id)
                    putString("MOVIE_TITLE", movie.title)
                }
                val fragment = ShowtimeUserFragment()
                fragment.arguments = bundle

                requireActivity().supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        }

        return view
    }
}