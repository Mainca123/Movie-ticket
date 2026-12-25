package com.example.myapplication.ui.user.movie

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.ui.adapter.MovieUserAdapter
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class MoviesUserFragment : Fragment() {

    private val viewModel: MoviesUserViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var rvMovies: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var chipGroupFilter: ChipGroup
    private lateinit var movieAdapter: MovieUserAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_movies_user, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvMovies = view.findViewById(R.id.rvExploreMovies)
        etSearch = view.findViewById(R.id.etExploreSearchMovie)
        chipGroupFilter = view.findViewById(R.id.chipGroupFilter)

        setupRecyclerView()
        setupSearch()
        setupChips()
        observeViewModel()

        viewModel.loadMovies()
    }

    private fun setupRecyclerView() {
        rvMovies.layoutManager = GridLayoutManager(requireContext(), 2)
        movieAdapter = MovieUserAdapter(emptyList()) { selectedMovie ->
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
        rvMovies.adapter = movieAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupChips() {
        chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip = group.findViewById<Chip>(checkedIds[0])
                viewModel.setCategoryFilter(chip.text.toString())
            }
        }
    }

    private fun observeViewModel() {
        viewModel.filteredMovies.observe(viewLifecycleOwner) { movies ->
            movieAdapter.updateData(movies)
        }
    }
}
