package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.model.Movie
import com.example.myapplication.adapter.MovieUserAdapter

class MoviesUserFragment : Fragment() {

    private lateinit var rvMovies: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var movieAdapter: MovieUserAdapter // Dùng lại adapter cũ quá tiện!
    private lateinit var dbHelper: DatabaseHelper
    private var allMovies: List<Movie> = listOf()

    private lateinit var chipGroupFilter: com.google.android.material.chip.ChipGroup
    private var selectedFilter: String = "Tất cả"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_movies_user, container, false)

        dbHelper = DatabaseHelper(requireContext())
        rvMovies = view.findViewById(R.id.rvExploreMovies)
        etSearch = view.findViewById(R.id.etExploreSearchMovie)
        chipGroupFilter = view.findViewById(R.id.chipGroupFilter)

        setupRecyclerView()
        setupSearch()
        setupChips()
        loadData()

        return view
    }

    private fun setupRecyclerView() {
        rvMovies.layoutManager = GridLayoutManager(requireContext(), 2)

        // Thay dòng Toast bằng lệnh chuyển màn hình
        movieAdapter = MovieUserAdapter(listOf()) { selectedMovie ->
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
        rvMovies.adapter = movieAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                applyFilters()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupChips() {
        chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip = group.findViewById<com.google.android.material.chip.Chip>(checkedIds[0])
                selectedFilter = chip.text.toString()
                applyFilters()
            }
        }
    }

    private fun applyFilters() {
        val query = etSearch.text.toString().trim()
        var filtered = allMovies

        // Filter by Search Query
        if (query.isNotEmpty()) {
            filtered = filtered.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.genre.contains(query, ignoreCase = true)
            }
        }

        // Filter by Chip Category
        if (selectedFilter != "Tất cả") {
            filtered = when (selectedFilter) {
                "Đang chiếu" -> filtered.take(allMovies.size / 2) // Mock logic based on HomeUserFragment
                "Sắp chiếu" -> filtered.drop(allMovies.size / 2) // Mock logic based on HomeUserFragment
                else -> filtered.filter { it.genre.contains(selectedFilter, ignoreCase = true) }
            }
        }

        movieAdapter.updateData(filtered)
    }

    private fun loadData() {
        allMovies = dbHelper.getAllMovies()
        movieAdapter.updateData(allMovies)
    }
}