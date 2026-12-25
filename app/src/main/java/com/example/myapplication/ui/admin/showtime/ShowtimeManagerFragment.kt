package com.example.myapplication.ui.admin.showtime

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.data.model.Movie
import com.example.myapplication.data.model.Showtime
import com.example.myapplication.databinding.DialogShowtimeDetailBinding
import com.example.myapplication.databinding.FragmentShowtimeManagerBinding
import com.example.myapplication.ui.adapter.ShowtimeAdminAdapter
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ShowtimeManagerFragment : Fragment() {

    private var _binding: FragmentShowtimeManagerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ShowtimeManagerViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var showtimeAdapter: ShowtimeAdminAdapter
    private var allMovies: List<Movie> = emptyList()
    private var activeDialog: AlertDialog? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentShowtimeManagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        observeViewModel()
        viewModel.loadData()

        binding.btnOpenAddShowtimeDialog.setOnClickListener { showShowtimeDialog(null) }
    }

    private fun setupRecyclerView() {
        showtimeAdapter = ShowtimeAdminAdapter(emptyList()) { selectedShowtime ->
            showShowtimeDialog(selectedShowtime)
        }
        binding.rvAdminShowtimes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = showtimeAdapter
        }

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val st = showtimeAdapter.getItemAt(position)

                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa Suất Chiếu")
                    .setMessage("Bạn có chắc muốn xóa suất chiếu ${st.id} của phim ${st.movieName}?")
                    .setPositiveButton("Xóa") { _, _ ->
                        viewModel.deleteShowtime(st.id)
                    }
                    .setNegativeButton("Hủy") { _, _ ->
                        showtimeAdapter.notifyItemChanged(position)
                    }
                    .setOnCancelListener {
                        showtimeAdapter.notifyItemChanged(position)
                    }
                    .show()
            }
        }).attachToRecyclerView(binding.rvAdminShowtimes)
    }

    private fun setupSearch() {
        binding.etSearchShowtime.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun observeViewModel() {
        viewModel.movies.observe(viewLifecycleOwner) { movies ->
            allMovies = movies
        }

        viewModel.showtimes.observe(viewLifecycleOwner) { showtimes ->
            showtimeAdapter.updateData(showtimes)
        }

        viewModel.operationMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { (success, message) ->
                val duration = if (success) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
                Toast.makeText(requireContext(), message, duration).show()
                if (success) {
                    activeDialog?.dismiss()
                    activeDialog = null
                }
            }
        }
    }

    private fun showShowtimeDialog(showtime: Showtime?) {
        val dialogBinding = DialogShowtimeDetailBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
            .setView(dialogBinding.root)
            .create()
        activeDialog = dialog

        val movieNames = allMovies.map { it.title }
        dialogBinding.spnDialogPhim.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, movieNames))

        val cinemas = listOf("HAUI Minh Khai", "HAUI Mỹ Đình", "HAUI Thanh Xuân")
        dialogBinding.spnDialogRap.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, cinemas))

        val rooms = listOf("P01", "P02", "P03")
        dialogBinding.spnDialogPhong.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, rooms))

        dialogBinding.etDialogThoiGian.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("1. Chọn ngày chiếu")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(selection))

                val timePicker = MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_24H)
                    .setHour(19)
                    .setMinute(30)
                    .setTitleText("2. Chọn giờ chiếu")
                    .build()

                timePicker.addOnPositiveButtonClickListener {
                    val finalDateTime = String.format("%s %02d:%02d:00", dateStr, timePicker.hour, timePicker.minute)
                    dialogBinding.etDialogThoiGian.setText(finalDateTime)
                }
                timePicker.show(parentFragmentManager, "TIME_PICKER")
            }
            datePicker.show(parentFragmentManager, "DATE_PICKER")
        }

        if (showtime == null) {
            dialogBinding.tvDialogShowtimeTitle.text = "Thêm Suất Chiếu"
            dialogBinding.layoutShowtimeEditDelete.visibility = View.GONE
            dialogBinding.btnDialogShowtimeAdd.visibility = View.VISIBLE
            dialogBinding.etDialogMaSuatChieu.isEnabled = true
            dialogBinding.spnDialogRap.setText(cinemas[0], false)

            dialogBinding.btnDialogShowtimeAdd.setOnClickListener {
                val maSC = dialogBinding.etDialogMaSuatChieu.text.toString().trim()
                val movieTitle = dialogBinding.spnDialogPhim.text.toString()
                val cinemaName = dialogBinding.spnDialogRap.text.toString().ifBlank { cinemas[0] }
                val roomId = dialogBinding.spnDialogPhong.text.toString()
                val dateTime = dialogBinding.etDialogThoiGian.text.toString()
                val priceStr = dialogBinding.etDialogGiaVe.text.toString().trim()

                if (maSC.isEmpty() || movieTitle.isEmpty() || roomId.isEmpty() || dateTime.isEmpty() || priceStr.isEmpty()) {
                    Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val price = priceStr.toDoubleOrNull() ?: 0.0
                val movieId = allMovies.find { it.title == movieTitle }?.id ?: ""
                val parts = dateTime.split(" ")
                val date = parts.getOrElse(0) { "" }
                val time = parts.getOrElse(1) { "" }

                if (viewModel.hasConflict(cinemaName, roomId, date, time)) {
                    Toast.makeText(requireContext(), "$cinemaName - Phòng $roomId đã có suất chiếu lúc $time ngày $date", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                val newST = Showtime(
                    id = maSC,
                    movieId = movieId,
                    roomId = roomId,
                    date = date,
                    time = time,
                    price = price,
                    cinemaName = cinemaName
                )
                viewModel.addShowtime(newST)
            }
        } else {
            dialogBinding.tvDialogShowtimeTitle.text = "Chi Tiết Suất Chiếu"
            dialogBinding.layoutShowtimeEditDelete.visibility = View.VISIBLE
            dialogBinding.btnDialogShowtimeAdd.visibility = View.GONE

            dialogBinding.etDialogMaSuatChieu.setText(showtime.id)
            dialogBinding.etDialogMaSuatChieu.isEnabled = false
            dialogBinding.spnDialogPhim.setText(showtime.movieName, false)
            dialogBinding.spnDialogRap.setText(showtime.cinemaName.ifBlank { cinemas[0] }, false)
            dialogBinding.spnDialogPhong.setText(showtime.roomId, false)
            dialogBinding.etDialogThoiGian.setText("${showtime.date} ${showtime.time}")
            dialogBinding.etDialogGiaVe.setText(showtime.price.toInt().toString())

            dialogBinding.btnDialogShowtimeEdit.setOnClickListener {
                val movieTitle = dialogBinding.spnDialogPhim.text.toString()
                val cinemaName = dialogBinding.spnDialogRap.text.toString().ifBlank { cinemas[0] }
                val roomId = dialogBinding.spnDialogPhong.text.toString()
                val dateTime = dialogBinding.etDialogThoiGian.text.toString()
                val priceStr = dialogBinding.etDialogGiaVe.text.toString().trim()

                if (movieTitle.isEmpty() || roomId.isEmpty() || dateTime.isEmpty() || priceStr.isEmpty()) {
                    Toast.makeText(requireContext(), "Thông tin không hợp lệ", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val parts = dateTime.split(" ")
                val updatedST = Showtime(
                    id = showtime.id,
                    movieId = allMovies.find { it.title == movieTitle }?.id ?: showtime.movieId,
                    roomId = roomId,
                    date = parts.getOrElse(0) { showtime.date },
                    time = parts.getOrElse(1) { showtime.time },
                    price = priceStr.toDoubleOrNull() ?: 0.0,
                    cinemaName = cinemaName
                )

                AlertDialog.Builder(requireContext())
                    .setTitle("Sửa Suất Chiếu")
                    .setMessage("Lưu các thay đổi này?")
                    .setPositiveButton("Lưu") { _, _ ->
                        viewModel.updateShowtime(updatedST)
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }

            dialogBinding.btnDialogShowtimeDelete.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa Suất Chiếu")
                    .setMessage("Xóa suất chiếu ${showtime.id}?")
                    .setPositiveButton("Xóa") { _, _ ->
                        viewModel.deleteShowtime(showtime.id)
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        activeDialog = null
        _binding = null
    }
}
