package com.example.myapplication.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.model.Showtime
import com.example.myapplication.adapter.DateUserAdapter
import com.example.myapplication.adapter.ShowtimeUserAdapter

class ShowtimeUserFragment : Fragment() {

    private lateinit var rvDates: RecyclerView
    private lateinit var rvShowtimes: RecyclerView
    private lateinit var dateAdapter: DateUserAdapter
    private lateinit var showtimeAdapter: ShowtimeUserAdapter
    private lateinit var dbHelper: DatabaseHelper

    // Lưu lại toàn bộ suất chiếu của riêng bộ phim này
    private var movieShowtimes: List<Showtime> = listOf()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_showtime_user, container, false)

        dbHelper = DatabaseHelper(requireContext())
        rvDates = view.findViewById(R.id.rvUserDates)
        rvShowtimes = view.findViewById(R.id.rvUserShowtimes)

        val movieId = arguments?.getString("MOVIE_ID") ?: ""
        val movieTitle = arguments?.getString("MOVIE_TITLE") ?: ""

        view.findViewById<TextView>(R.id.tvSelectedMovieTitle).text = movieTitle

        view.findViewById<View>(R.id.btnBackShowtime).setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        // Đã sửa: Truyền thêm movieTitle vào hàm để mang sang màn hình chọn ghế
        loadShowtimes(movieId, movieTitle)
        return view
    }

    private fun loadShowtimes(movieId: String, movieTitle: String) {
        // Lấy tất cả suất chiếu của phim này
        movieShowtimes = dbHelper.getAllShowtimes().filter { it.movieId == movieId }

        if (movieShowtimes.isEmpty()) {
            Toast.makeText(requireContext(), "Phim này hiện chưa có lịch chiếu!", Toast.LENGTH_LONG).show()
            return
        }

        // Lọc ra các NGÀY CHIẾU KHÔNG TRÙNG NHAU (distinct) và sắp xếp tăng dần
        val uniqueDates = movieShowtimes.map { it.date }.distinct().sorted()

        // 1. Cài đặt thanh CHỌN NGÀY (Vuốt ngang)
        rvDates.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        dateAdapter = DateUserAdapter(uniqueDates) { selectedDate ->
            // KHI BẤM CHỌN 1 NGÀY: Gọi hàm lọc giờ chiếu bên dưới
            filterShowtimesByDate(selectedDate)
        }
        rvDates.adapter = dateAdapter

        // 2. Cài đặt danh sách GIỜ CHIẾU (Vuốt dọc)
        rvShowtimes.layoutManager = LinearLayoutManager(requireContext())

        // ĐÃ SỬA: Thay Toast bằng lệnh chuyển sang màn hình SeatSelectionUserFragment
        showtimeAdapter = ShowtimeUserAdapter(listOf()) { selectedST ->
            val bundle = Bundle().apply {
                putString("MOVIE_TITLE", movieTitle)
                putString("ST_ID", selectedST.id)
                putString("ST_TIME", selectedST.time)
                putString("ST_ROOM", selectedST.roomId)
                putDouble("ST_PRICE", selectedST.price)
            }
            val fragment = SeatSelectionUserFragment()
            fragment.arguments = bundle

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
        rvShowtimes.adapter = showtimeAdapter

        // Mặc định khi vừa vào màn hình: Hiển thị giờ chiếu của NGÀY ĐẦU TIÊN
        if (uniqueDates.isNotEmpty()) {
            filterShowtimesByDate(uniqueDates[0])
        }
    }

    // Hàm lọc: Chỉ giữ lại các suất chiếu khớp với ngày được truyền vào
    private fun filterShowtimesByDate(date: String) {
        val filteredList = movieShowtimes.filter { it.date == date }

        // Sắp xếp lại giờ chiếu từ sáng đến tối cho khoa học
        val sortedList = filteredList.sortedBy { it.time }
        showtimeAdapter.updateData(sortedList)
    }
}