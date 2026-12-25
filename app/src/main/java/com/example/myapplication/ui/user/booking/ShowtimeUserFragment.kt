package com.example.myapplication.ui.user.booking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.ui.adapter.CinemaUserAdapter
import com.example.myapplication.ui.adapter.DateUserAdapter
import com.example.myapplication.ui.adapter.ShowtimeUserAdapter

class ShowtimeUserFragment : Fragment() {

    private val viewModel: ShowtimeUserViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var rvCinemas: RecyclerView
    private lateinit var rvDates: RecyclerView
    private lateinit var rvShowtimes: RecyclerView
    private lateinit var cardSelectCinemaPrompt: View
    private lateinit var layoutDateAndShowtimes: View
    private lateinit var tvShowtimeSectionTitle: TextView

    private lateinit var cinemaAdapter: CinemaUserAdapter
    private lateinit var dateAdapter: DateUserAdapter
    private lateinit var showtimeAdapter: ShowtimeUserAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_showtime_user, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCinemas = view.findViewById(R.id.rvUserCinemas)
        rvDates = view.findViewById(R.id.rvUserDates)
        rvShowtimes = view.findViewById(R.id.rvUserShowtimes)
        cardSelectCinemaPrompt = view.findViewById(R.id.cardSelectCinemaPrompt)
        layoutDateAndShowtimes = view.findViewById(R.id.layoutDateAndShowtimes)
        tvShowtimeSectionTitle = view.findViewById(R.id.tvShowtimeSectionTitle)

        val movieId = arguments?.getString("MOVIE_ID") ?: ""
        val movieTitle = arguments?.getString("MOVIE_TITLE") ?: ""

        view.findViewById<TextView>(R.id.tvSelectedMovieTitle).text = movieTitle
        view.findViewById<View>(R.id.btnBackShowtime).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        setupRecyclerViews(movieTitle)
        observeViewModel()
        viewModel.loadShowtimes(movieId)
    }

    private fun setupRecyclerViews(movieTitle: String) {
        rvCinemas.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        cinemaAdapter = CinemaUserAdapter(emptyList()) { selectedCinema ->
            viewModel.selectCinema(selectedCinema.name)
        }
        rvCinemas.adapter = cinemaAdapter

        rvDates.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        dateAdapter = DateUserAdapter(emptyList()) { selectedDate ->
            viewModel.selectDate(selectedDate)
        }
        rvDates.adapter = dateAdapter

        rvShowtimes.layoutManager = LinearLayoutManager(requireContext())
        showtimeAdapter = ShowtimeUserAdapter(emptyList()) { selectedST ->
            val fragment = SeatSelectionUserFragment().apply {
                arguments = Bundle().apply {
                    putString("MOVIE_TITLE", movieTitle)
                    putString("CINEMA_NAME", selectedST.cinemaName)
                    putString("ST_ID", selectedST.id)
                    putString("ST_DATE", selectedST.date)
                    putString("ST_TIME", selectedST.time)
                    putString("ST_ROOM", selectedST.roomId)
                    putDouble("ST_PRICE", selectedST.price)
                }
            }
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
        rvShowtimes.adapter = showtimeAdapter
    }

    private fun observeViewModel() {
        viewModel.isEmpty.observe(viewLifecycleOwner) { empty ->
            if (empty) {
                Toast.makeText(requireContext(), "Phim này hiện chưa có lịch chiếu!", Toast.LENGTH_LONG).show()
            }
        }
        viewModel.availableCinemas.observe(viewLifecycleOwner) { cinemas ->
            cinemaAdapter.updateData(cinemas)
        }
        viewModel.selectedCinema.observe(viewLifecycleOwner) { cinemaName ->
            if (cinemaName.isNullOrBlank()) {
                cardSelectCinemaPrompt.visibility = View.VISIBLE
                layoutDateAndShowtimes.visibility = View.GONE
            } else {
                cardSelectCinemaPrompt.visibility = View.GONE
                layoutDateAndShowtimes.visibility = View.VISIBLE
                tvShowtimeSectionTitle.text = "3. Chọn giờ chiếu tại $cinemaName"
            }
        }
        viewModel.availableDates.observe(viewLifecycleOwner) { dates ->
            dateAdapter.updateData(dates)
        }
        viewModel.filteredShowtimes.observe(viewLifecycleOwner) { showtimes ->
            showtimeAdapter.updateData(showtimes)
        }
    }
}
