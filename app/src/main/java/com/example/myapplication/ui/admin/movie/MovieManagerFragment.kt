package com.example.myapplication.ui.admin.movie

import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myapplication.MovieApplication
import com.example.myapplication.R
import com.example.myapplication.data.model.Movie
import com.example.myapplication.databinding.DialogMovieDetailBinding
import com.example.myapplication.databinding.DialogYoutubePickerBinding
import com.example.myapplication.databinding.FragmentMovieManagerBinding
import com.example.myapplication.ui.adapter.MovieAdminAdapter
import com.example.myapplication.ui.adapter.YouTubeVideoAdapter
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.imageview.ShapeableImageView
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MovieManagerFragment : Fragment() {

    private var _binding: FragmentMovieManagerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovieManagerViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var movieAdapter: MovieAdminAdapter
    private var selectedImageUri: Uri? = null
    private var currentDialogPoster: ShapeableImageView? = null
    private var activeDialog: AlertDialog? = null

    // Active YouTube picker references (cleared on dialog dismiss)
    private var youtubePickerDialog: AlertDialog? = null
    private var youtubeVideoAdapter: YouTubeVideoAdapter? = null
    private var youtubeLoadingBar: ProgressBar? = null
    private var youtubeStatusText: TextView? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            currentDialogPoster?.let { imageView ->
                Glide.with(this).load(uri).into(imageView)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMovieManagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        observeViewModel()
        viewModel.loadMovies()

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

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val movie = movieAdapter.currentList[position]

                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa Phim")
                    .setMessage("Bạn có chắc chắn muốn xóa phim ${movie.title}?")
                    .setPositiveButton("Xóa") { _, _ ->
                        viewModel.deleteMovie(movie.id)
                    }
                    .setNegativeButton("Hủy") { _, _ ->
                        movieAdapter.notifyItemChanged(position)
                    }
                    .setOnCancelListener {
                        movieAdapter.notifyItemChanged(position)
                    }
                    .show()
            }
        }).attachToRecyclerView(binding.rvAdminMovies)
    }

    private fun setupSearch() {
        binding.etSearchMovie.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun observeViewModel() {
        viewModel.movies.observe(viewLifecycleOwner) { movies ->
            movieAdapter.submitList(movies.toList())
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

        viewModel.youtubeVideos.observe(viewLifecycleOwner) { videos ->
            youtubeVideoAdapter?.submitList(videos)
            if (videos.isNotEmpty()) {
                youtubeStatusText?.visibility = View.GONE
            }
        }

        viewModel.isSearchingYouTube.observe(viewLifecycleOwner) { isLoading ->
            youtubeLoadingBar?.visibility = if (isLoading) View.VISIBLE else View.GONE
            if (isLoading) {
                youtubeStatusText?.visibility = View.GONE
            }
        }

        viewModel.youtubeError.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { errorMessage ->
                youtubeStatusText?.apply {
                    text = errorMessage
                    visibility = View.VISIBLE
                }
            }
        }
    }

    private fun showMovieDialog(movie: Movie?) {
        val dialogBinding = DialogMovieDetailBinding.inflate(LayoutInflater.from(requireContext()))
        currentDialogPoster = dialogBinding.ivDialogMoviePoster
        selectedImageUri = null

        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
            .setView(dialogBinding.root)
            .create()
        activeDialog = dialog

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

        dialogBinding.etDialogTrailerId.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                updateTrailerPreview(dialogBinding, s?.toString().orEmpty())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        dialogBinding.btnDialogSearchYoutube.setOnClickListener {
            val movieTitle = dialogBinding.etDialogTenPhim.text?.toString()?.trim().orEmpty()
            val initialQuery = if (movieTitle.isNotEmpty()) "$movieTitle official trailer" else ""
            showYouTubePickerDialog(initialQuery) { selectedVideoId ->
                dialogBinding.etDialogTrailerId.setText(selectedVideoId)
                updateTrailerPreview(dialogBinding, selectedVideoId)
            }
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

                val trailerId = extractYouTubeVideoId(dialogBinding.etDialogTrailerId.text?.toString().orEmpty())

                val newMovie = Movie(
                    id = maPhim,
                    title = tenPhim,
                    genre = dialogBinding.etDialogTheLoai.text.toString().trim(),
                    duration = thoiLuong,
                    releaseDate = dialogBinding.etDialogNgayChieu.text.toString().trim(),
                    director = dialogBinding.etDialogDaoDien.text.toString().trim(),
                    actors = dialogBinding.etDialogDienVien.text.toString().trim(),
                    description = dialogBinding.etDialogMoTa.text.toString().trim(),
                    image = imagePath,
                    trailerId = trailerId
                )

                viewModel.addMovie(newMovie)
            }
        } else {
            dialogBinding.tvDialogMovieTitle.text = "Chi Tiết Phim"
            dialogBinding.layoutMovieEditDelete.visibility = View.VISIBLE
            dialogBinding.btnDialogMovieAdd.visibility = View.GONE

            dialogBinding.etDialogMaPhim.setText(movie.id)
            dialogBinding.etDialogMaPhim.isEnabled = false
            dialogBinding.etDialogTenPhim.setText(movie.title)
            dialogBinding.etDialogTheLoai.setText(movie.genre)
            dialogBinding.etDialogThoiLuong.setText(movie.duration.toString())
            dialogBinding.etDialogNgayChieu.setText(movie.releaseDate)
            dialogBinding.etDialogDaoDien.setText(movie.director)
            dialogBinding.etDialogDienVien.setText(movie.actors)
            dialogBinding.etDialogMoTa.setText(movie.description)
            dialogBinding.etDialogTrailerId.setText(movie.trailerId)
            updateTrailerPreview(dialogBinding, movie.trailerId)

            val imageSource = movie.image
            val context = requireContext()
            if (imageSource.startsWith("drawable:")) {
                val resName = imageSource.substringAfter("drawable:")
                val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
                Glide.with(this)
                    .load(if (resId != 0) resId else android.R.drawable.ic_menu_gallery)
                    .centerCrop()
                    .into(dialogBinding.ivDialogMoviePoster)
            } else if (imageSource.isNotEmpty()) {
                Glide.with(this)
                    .load(if (imageSource.startsWith("http")) imageSource else File(imageSource))
                    .error(android.R.drawable.ic_menu_gallery)
                    .centerCrop()
                    .into(dialogBinding.ivDialogMoviePoster)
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

                var imagePath = movie.image
                selectedImageUri?.let {
                    imagePath = saveImageToInternalStorage(it) ?: imagePath
                }

                val trailerId = extractYouTubeVideoId(dialogBinding.etDialogTrailerId.text?.toString().orEmpty())

                AlertDialog.Builder(requireContext())
                    .setTitle("Sửa Phim")
                    .setMessage("Lưu các thay đổi này?")
                    .setPositiveButton("Lưu") { _, _ ->
                        val updatedMovie = Movie(
                            id = movie.id,
                            title = tenPhim,
                            genre = dialogBinding.etDialogTheLoai.text.toString().trim(),
                            duration = thoiLuong,
                            releaseDate = dialogBinding.etDialogNgayChieu.text.toString().trim(),
                            director = dialogBinding.etDialogDaoDien.text.toString().trim(),
                            actors = dialogBinding.etDialogDienVien.text.toString().trim(),
                            description = dialogBinding.etDialogMoTa.text.toString().trim(),
                            image = imagePath,
                            trailerId = trailerId
                        )
                        viewModel.updateMovie(updatedMovie)
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }

            dialogBinding.btnDialogMovieDelete.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa Phim")
                    .setMessage("Xóa phim ${movie.title}?")
                    .setPositiveButton("Xóa") { _, _ ->
                        viewModel.deleteMovie(movie.id)
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        }
        dialog.show()
    }

    private fun showYouTubePickerDialog(initialQuery: String, onPicked: (String) -> Unit) {
        val pickerBinding = DialogYoutubePickerBinding.inflate(LayoutInflater.from(requireContext()))
        val pickerDialog = AlertDialog.Builder(requireContext())
            .setView(pickerBinding.root)
            .create()

        val adapter = YouTubeVideoAdapter { selectedVideo ->
            onPicked(selectedVideo.videoId)
            Toast.makeText(
                requireContext(),
                "Đã chọn trailer: ${selectedVideo.title}",
                Toast.LENGTH_SHORT
            ).show()
            pickerDialog.dismiss()
        }

        pickerBinding.rvYoutubeResults.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
        }

        youtubePickerDialog = pickerDialog
        youtubeVideoAdapter = adapter
        youtubeLoadingBar = pickerBinding.pbYoutubeLoading
        youtubeStatusText = pickerBinding.tvYoutubeStatus

        pickerBinding.etYoutubeSearchQuery.setText(initialQuery)

        val triggerSearch = {
            val query = pickerBinding.etYoutubeSearchQuery.text?.toString().orEmpty()
            viewModel.searchYouTubeTrailers(query)
        }

        pickerBinding.btnYoutubeSearchSubmit.setOnClickListener { triggerSearch() }
        pickerBinding.etYoutubeSearchQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                triggerSearch()
                true
            } else {
                false
            }
        }
        pickerBinding.btnYoutubeClose.setOnClickListener { pickerDialog.dismiss() }

        pickerDialog.setOnDismissListener {
            youtubePickerDialog = null
            youtubeVideoAdapter = null
            youtubeLoadingBar = null
            youtubeStatusText = null
        }

        pickerDialog.show()

        if (initialQuery.isNotBlank()) {
            triggerSearch()
        } else {
            pickerBinding.tvYoutubeStatus.apply {
                text = "Nhập tên phim để tìm video trailer trên YouTube."
                visibility = View.VISIBLE
            }
        }
    }

    private fun updateTrailerPreview(dialogBinding: DialogMovieDetailBinding, rawValue: String) {
        val videoId = extractYouTubeVideoId(rawValue)
        if (videoId.isBlank()) {
            dialogBinding.cardDialogTrailerPreview.visibility = View.GONE
            return
        }

        dialogBinding.cardDialogTrailerPreview.visibility = View.VISIBLE
        dialogBinding.tvDialogTrailerIdPreview.text = "ID: $videoId"
        val thumbUrl = "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
        Glide.with(this)
            .load(thumbUrl)
            .placeholder(android.R.drawable.ic_media_play)
            .error(android.R.drawable.ic_media_play)
            .centerCrop()
            .into(dialogBinding.ivDialogTrailerThumb)
    }

    private fun extractYouTubeVideoId(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        val patterns = listOf(
            Regex("(?:v=|/embed/|/shorts/|youtu\\.be/)([A-Za-z0-9_-]{11})")
        )
        for (regex in patterns) {
            val match = regex.find(trimmed)
            if (match != null) return match.groupValues[1]
        }
        return trimmed
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return null
            val fileName = "poster_${System.currentTimeMillis()}.jpg"
            val file = File(requireContext().filesDir, fileName)
            inputStream.use { input ->
                FileOutputStream(file).use { output ->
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
        youtubePickerDialog?.dismiss()
        youtubePickerDialog = null
        youtubeVideoAdapter = null
        youtubeLoadingBar = null
        youtubeStatusText = null
        activeDialog = null
        currentDialogPoster = null
        _binding = null
    }
}
