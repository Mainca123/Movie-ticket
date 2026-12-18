package com.example.myapplication.ui.fragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.local.entities.MovieEntity
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.databinding.DialogMovieDetailBinding
import com.example.myapplication.databinding.FragmentMovieManagerBinding
import com.example.myapplication.adapter.MovieAdminAdapter
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MovieManagerFragment : Fragment() {

    private var _binding: FragmentMovieManagerBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var movieAdapter: MovieAdminAdapter
    private var allMovies = mutableListOf<com.example.myapplication.model.Movie>()

    private var selectedImageUri: android.net.Uri? = null
    private var currentDialogPoster: com.google.android.material.imageview.ShapeableImageView? = null

    private val pickImageLauncher = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            currentDialogPoster?.let { imageView ->
                com.bumptech.glide.Glide.with(this).load(uri).into(imageView)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMovieManagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())
        setupRecyclerView()
        setupSearch()
        loadMovies()

        binding.btnOpenAddMovieDialog.setOnClickListener { showMovieDialog(null) }
    }

    private fun setupRecyclerView() {
        movieAdapter = MovieAdminAdapter { selectedMovie ->
            showMovieDialog(selectedMovie)
        }
        binding.rvAdminMovies.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = movieAdapter
        }

        // SWIPE TO DELETE
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val movieEntity = movieAdapter.currentList[position]
                
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa Phim")
                    .setMessage("Bạn có chắc chắn muốn xóa phim ${movieEntity.tenPhim}?")
                    .setPositiveButton("Xóa") { _, _ ->
                        val result = dbHelper.deleteMovie(movieEntity.maPhim)
                        if (result.first) {
                            Toast.makeText(requireContext(), "Đã xóa!", Toast.LENGTH_SHORT).show()
                            loadMovies()
                        } else {
                            Toast.makeText(requireContext(), result.second, Toast.LENGTH_LONG).show()
                            movieAdapter.notifyItemChanged(position)
                        }
                    }
                    .setNegativeButton("Hủy") { _, _ ->
                        movieAdapter.notifyItemChanged(position)
                    }
                    .show()
            }
        }).attachToRecyclerView(binding.rvAdminMovies)
    }

    private fun loadMovies() {
        allMovies.clear()
        allMovies.addAll(dbHelper.getAllMovies())
        movieAdapter.submitList(allMovies.map { it.toEntity() })
    }

    private fun com.example.myapplication.model.Movie.toEntity() = MovieEntity(
        maPhim = id,
        tenPhim = title,
        theLoai = genre,
        thoiLuong = duration,
        ngayKhoiChieu = releaseDate,
        hinhAnh = image,
        daoDien = director,
        dienVien = actors,
        moTa = description
    )

    private fun setupSearch() {
        binding.etSearchMovie.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim().lowercase()
                val filtered = allMovies.filter { 
                    it.title.lowercase().contains(query) || it.id.lowercase().contains(query) 
                }
                movieAdapter.submitList(filtered.map { it.toEntity() })
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun showMovieDialog(movie: MovieEntity?) {
        val dialogBinding = DialogMovieDetailBinding.inflate(LayoutInflater.from(requireContext()))
        currentDialogPoster = dialogBinding.ivDialogMoviePoster
        selectedImageUri = null
        
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
            .setView(dialogBinding.root)
            .create()

        // Setup Date Picker
        dialogBinding.etDialogNgayChieu.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Chọn ngày khởi chiếu")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()
            
            datePicker.addOnPositiveButtonClickListener { selection ->
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                dialogBinding.etDialogNgayChieu.setText(sdf.format(Date(selection)))
            }
            datePicker.show(parentFragmentManager, "DATE_PICKER")
        }

        dialogBinding.btnDialogPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        if (movie == null) {
            dialogBinding.tvDialogMovieTitle.text = "Thêm Phim Mới"
            dialogBinding.layoutMovieEditDelete.visibility = View.GONE
            dialogBinding.btnDialogMovieAdd.visibility = View.VISIBLE
            dialogBinding.etDialogMaPhim.isEnabled = true

            dialogBinding.btnDialogMovieAdd.setOnClickListener {
                val maPhim = dialogBinding.etDialogMaPhim.text.toString().trim()
                val tenPhim = dialogBinding.etDialogTenPhim.text.toString().trim()
                val thoiLuongStr = dialogBinding.etDialogThoiLuong.text.toString().trim()

                if (maPhim.isEmpty()) {
                    dialogBinding.etDialogMaPhim.error = "Không được để trống"
                    return@setOnClickListener
                }
                if (tenPhim.isEmpty()) {
                    dialogBinding.etDialogTenPhim.error = "Không được để trống"
                    return@setOnClickListener
                }
                val thoiLuong = thoiLuongStr.toIntOrNull()
                if (thoiLuong == null || thoiLuong <= 0) {
                    dialogBinding.etDialogThoiLuong.error = "Thời lượng không hợp lệ"
                    return@setOnClickListener
                }

                var imagePath = ""
                selectedImageUri?.let {
                    imagePath = saveImageToInternalStorage(it) ?: ""
                }

                val newMovie = com.example.myapplication.model.Movie(
                    id = maPhim,
                    title = tenPhim,
                    genre = dialogBinding.etDialogTheLoai.text.toString().trim(),
                    duration = thoiLuong,
                    releaseDate = dialogBinding.etDialogNgayChieu.text.toString().trim(),
                    director = dialogBinding.etDialogDaoDien.text.toString().trim(),
                    actors = dialogBinding.etDialogDienVien.text.toString().trim(),
                    description = dialogBinding.etDialogMoTa.text.toString().trim(),
                    image = imagePath
                )

                if (dbHelper.addMovie(newMovie)) {
                    Toast.makeText(requireContext(), "Thêm phim thành công!", Toast.LENGTH_SHORT).show()
                    loadMovies()
                    dialog.dismiss()
                } else {
                    Toast.makeText(requireContext(), "Mã phim đã tồn tại hoặc có lỗi xảy ra!", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            dialogBinding.tvDialogMovieTitle.text = "Chi Tiết Phim"
            dialogBinding.layoutMovieEditDelete.visibility = View.VISIBLE
            dialogBinding.btnDialogMovieAdd.visibility = View.GONE

            dialogBinding.etDialogMaPhim.setText(movie.maPhim)
            dialogBinding.etDialogMaPhim.isEnabled = false
            dialogBinding.etDialogTenPhim.setText(movie.tenPhim)
            dialogBinding.etDialogTheLoai.setText(movie.theLoai)
            dialogBinding.etDialogThoiLuong.setText(movie.thoiLuong.toString())
            dialogBinding.etDialogNgayChieu.setText(movie.ngayKhoiChieu)
            dialogBinding.etDialogDaoDien.setText(movie.daoDien)
            dialogBinding.etDialogDienVien.setText(movie.dienVien)
            dialogBinding.etDialogMoTa.setText(movie.moTa)
            
            // Load existing image
            val imageSource = movie.hinhAnh ?: ""
            val context = requireContext()
            if (imageSource.startsWith("drawable:")) {
                val resName = imageSource.substringAfter("drawable:")
                val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
                com.bumptech.glide.Glide.with(this).load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery).centerCrop().into(dialogBinding.ivDialogMoviePoster)
            } else if (imageSource.isNotEmpty()) {
                com.bumptech.glide.Glide.with(this).load(if (imageSource.startsWith("http")) imageSource else java.io.File(imageSource)).error(android.R.drawable.ic_menu_gallery).centerCrop().into(dialogBinding.ivDialogMoviePoster)
            }

            dialogBinding.btnDialogMovieEdit.setOnClickListener {
                val tenPhim = dialogBinding.etDialogTenPhim.text.toString().trim()
                val thoiLuongStr = dialogBinding.etDialogThoiLuong.text.toString().trim()

                if (tenPhim.isEmpty()) {
                    dialogBinding.etDialogTenPhim.error = "Không được để trống"
                    return@setOnClickListener
                }
                val thoiLuong = thoiLuongStr.toIntOrNull()
                if (thoiLuong == null || thoiLuong <= 0) {
                    dialogBinding.etDialogThoiLuong.error = "Thời lượng không hợp lệ"
                    return@setOnClickListener
                }

                var imagePath = movie.hinhAnh ?: ""
                selectedImageUri?.let {
                    imagePath = saveImageToInternalStorage(it) ?: imagePath
                }

                AlertDialog.Builder(requireContext()).setTitle("Sửa Phim").setMessage("Lưu các thay đổi này?")
                    .setPositiveButton("Lưu") { _, _ ->
                        val updatedMovie = com.example.myapplication.model.Movie(
                            id = movie.maPhim,
                            title = tenPhim,
                            genre = dialogBinding.etDialogTheLoai.text.toString().trim(),
                            duration = thoiLuong,
                            releaseDate = dialogBinding.etDialogNgayChieu.text.toString().trim(),
                            director = dialogBinding.etDialogDaoDien.text.toString().trim(),
                            actors = dialogBinding.etDialogDienVien.text.toString().trim(),
                            description = dialogBinding.etDialogMoTa.text.toString().trim(),
                            image = imagePath
                        )

                        if (dbHelper.updateMovie(updatedMovie)) {
                            Toast.makeText(requireContext(), "Đã cập nhật!", Toast.LENGTH_SHORT).show()
                            loadMovies()
                            dialog.dismiss()
                        }
                    }.setNegativeButton("Hủy", null).show()
            }

            dialogBinding.btnDialogMovieDelete.setOnClickListener {
                AlertDialog.Builder(requireContext()).setTitle("Xóa Phim").setMessage("Xóa phim ${movie.tenPhim}?")
                    .setPositiveButton("Xóa") { _, _ ->
                        val result = dbHelper.deleteMovie(movie.maPhim)
                        if (result.first) {
                            Toast.makeText(requireContext(), "Đã xóa!", Toast.LENGTH_SHORT).show()
                            loadMovies()
                            dialog.dismiss()
                        } else {
                            Toast.makeText(requireContext(), result.second, Toast.LENGTH_LONG).show()
                        }
                    }.setNegativeButton("Hủy", null).show()
            }
        }
        dialog.show()
    }

    private fun saveImageToInternalStorage(uri: android.net.Uri): String? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return null
            val fileName = "poster_${System.currentTimeMillis()}.jpg"
            val file = java.io.File(requireContext().filesDir, fileName)
            val outputStream = java.io.FileOutputStream(file)
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}