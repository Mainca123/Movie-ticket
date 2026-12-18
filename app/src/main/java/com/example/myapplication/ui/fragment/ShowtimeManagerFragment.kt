package com.example.myapplication.ui.fragment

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
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.adapter.ShowtimeAdminAdapter
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.databinding.DialogShowtimeDetailBinding
import com.example.myapplication.databinding.FragmentShowtimeManagerBinding
import com.example.myapplication.model.Movie
import com.example.myapplication.model.Showtime
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ShowtimeManagerFragment : Fragment() {

    private var _binding: FragmentShowtimeManagerBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var showtimeAdapter: ShowtimeAdminAdapter
    private var allShowtimes: List<Showtime> = listOf()
    private var allMovies: List<Movie> = listOf()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentShowtimeManagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())
        
        setupRecyclerView()
        setupSearch()
        loadData()

        binding.btnOpenAddShowtimeDialog.setOnClickListener { showShowtimeDialog(null) }
    }

    private fun setupRecyclerView() {
        showtimeAdapter = ShowtimeAdminAdapter(listOf()) { selectedShowtime ->
            showShowtimeDialog(selectedShowtime)
        }
        binding.rvAdminShowtimes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = showtimeAdapter
        }

        // SWIPE TO DELETE
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val st = allShowtimes[position]
                
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa Suất Chiếu")
                    .setMessage("Bạn có chắc muốn xóa suất chiếu ${st.id} của phim ${st.movieName}?")
                    .setPositiveButton("Xóa") { _, _ ->
                        val res = dbHelper.deleteShowtime(st.id)
                        if (res.first) {
                            Toast.makeText(requireContext(), "Đã xóa!", Toast.LENGTH_SHORT).show()
                            loadData()
                        } else {
                            Toast.makeText(requireContext(), res.second, Toast.LENGTH_LONG).show()
                            showtimeAdapter.notifyItemChanged(position)
                        }
                    }
                    .setNegativeButton("Hủy") { _, _ ->
                        showtimeAdapter.notifyItemChanged(position)
                    }
                    .show()
            }
        }).attachToRecyclerView(binding.rvAdminShowtimes)
    }

    private fun setupSearch() {
        binding.etSearchShowtime.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim().lowercase()
                val filtered = allShowtimes.filter {
                    it.movieName.lowercase().contains(query) || it.id.lowercase().contains(query)
                }
                showtimeAdapter.updateData(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadData() {
        allMovies = dbHelper.getAllMovies()
        allShowtimes = dbHelper.getAllShowtimes()
        showtimeAdapter.updateData(allShowtimes)
    }

    private fun showShowtimeDialog(showtime: Showtime?) {
        val dialogBinding = DialogShowtimeDetailBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
            .setView(dialogBinding.root)
            .create()

        // Populate Dropdowns
        val movieNames = allMovies.map { it.title }
        val movieAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, movieNames)
        dialogBinding.spnDialogPhim.setAdapter(movieAdapter)

        val rooms = listOf("P01", "P02", "P03")
        val roomAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, rooms)
        dialogBinding.spnDialogPhong.setAdapter(roomAdapter)

        // Date & Time Picker Sequential Logic
        dialogBinding.etDialogThoiGian.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("1. Chọn ngày chiếu")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(selection))
                
                // Now show Time Picker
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

            dialogBinding.btnDialogShowtimeAdd.setOnClickListener {
                val maSC = dialogBinding.etDialogMaSuatChieu.text.toString().trim()
                val movieTitle = dialogBinding.spnDialogPhim.text.toString()
                val roomId = dialogBinding.spnDialogPhong.text.toString()
                val dateTime = dialogBinding.etDialogThoiGian.text.toString()
                val priceStr = dialogBinding.etDialogGiaVe.text.toString().trim()

                if (maSC.isEmpty() || movieTitle.isEmpty() || roomId.isEmpty() || dateTime.isEmpty() || priceStr.isEmpty()) {
                    Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val price = priceStr.toDoubleOrNull() ?: 0.0
                val movieId = allMovies.find { it.title == movieTitle }?.id ?: ""
                
                // Split dateTime "yyyy-MM-dd HH:mm:ss" back to date and time for model compatibility
                val parts = dateTime.split(" ")
                val date = parts[0]
                val time = parts[1]

                // Conflict check
                val hasConflict = allShowtimes.any { it.roomId == roomId && it.date == date && it.time == time }
                if (hasConflict) {
                    Toast.makeText(requireContext(), "Phòng $roomId đã có suất chiếu lúc $time ngày $date", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                val newST = Showtime(id = maSC, movieId = movieId, roomId = roomId, date = date, time = time, price = price)
                if (dbHelper.addShowtime(newST)) {
                    Toast.makeText(requireContext(), "Thêm thành công!", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    loadData()
                } else Toast.makeText(requireContext(), "Lỗi: Mã suất chiếu đã tồn tại!", Toast.LENGTH_SHORT).show()
            }
        } else {
            dialogBinding.tvDialogShowtimeTitle.text = "Chi Tiết Suất Chiếu"
            dialogBinding.layoutShowtimeEditDelete.visibility = View.VISIBLE
            dialogBinding.btnDialogShowtimeAdd.visibility = View.GONE

            dialogBinding.etDialogMaSuatChieu.setText(showtime.id)
            dialogBinding.etDialogMaSuatChieu.isEnabled = false
            dialogBinding.spnDialogPhim.setText(showtime.movieName, false)
            dialogBinding.spnDialogPhong.setText(showtime.roomId, false)
            dialogBinding.etDialogThoiGian.setText("${showtime.date} ${showtime.time}")
            dialogBinding.etDialogGiaVe.setText(showtime.price.toInt().toString())

            btnActionLogic(dialogBinding, showtime, dialog)
        }
        dialog.show()
    }

    private fun btnActionLogic(binding: DialogShowtimeDetailBinding, oldST: Showtime, dialog: AlertDialog) {
        binding.btnDialogShowtimeEdit.setOnClickListener {
            val movieTitle = binding.spnDialogPhim.text.toString()
            val roomId = binding.spnDialogPhong.text.toString()
            val dateTime = binding.etDialogThoiGian.text.toString()
            val priceStr = binding.etDialogGiaVe.text.toString().trim()

            if (movieTitle.isEmpty() || roomId.isEmpty() || dateTime.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(requireContext(), "Thông tin không hợp lệ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val parts = dateTime.split(" ")
            val updatedST = Showtime(
                id = oldST.id,
                movieId = allMovies.find { it.title == movieTitle }?.id ?: oldST.movieId,
                roomId = roomId,
                date = parts[0],
                time = parts[1],
                price = priceStr.toDoubleOrNull() ?: 0.0
            )

            AlertDialog.Builder(requireContext()).setTitle("Sửa Suất Chiếu").setMessage("Lưu các thay đổi này?")
                .setPositiveButton("Lưu") { _, _ ->
                    if (dbHelper.updateShowtime(updatedST)) {
                        Toast.makeText(requireContext(), "Đã cập nhật!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        loadData()
                    }
                }.setNegativeButton("Hủy", null).show()
        }

        binding.btnDialogShowtimeDelete.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle("Xóa Suất Chiếu").setMessage("Xóa suất chiếu ${oldST.id}?")
                .setPositiveButton("Xóa") { _, _ ->
                    val res = dbHelper.deleteShowtime(oldST.id)
                    if (res.first) {
                        Toast.makeText(requireContext(), "Đã xóa!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        loadData()
                    } else Toast.makeText(requireContext(), res.second, Toast.LENGTH_LONG).show()
                }.setNegativeButton("Hủy", null).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}