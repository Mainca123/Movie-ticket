package com.example.myapplication.ui.admin.combo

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
import com.example.myapplication.data.model.ComboItem
import com.example.myapplication.databinding.DialogComboDetailBinding
import com.example.myapplication.databinding.FragmentComboManagerBinding
import com.example.myapplication.ui.adapter.ComboAdminAdapter

class ComboManagerFragment : Fragment() {

    private var _binding: FragmentComboManagerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ComboManagerViewModel by viewModels {
        (requireActivity().application as MovieApplication).viewModelFactory
    }

    private lateinit var comboAdapter: ComboAdminAdapter
    private var activeDialog: AlertDialog? = null

    private val iconTypes = listOf("Combo Bắp + Nước", "Bắp Rang Bơ", "Nước Ngọt / Đồ Uống")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentComboManagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        observeViewModel()
        viewModel.loadCombos()

        binding.btnOpenAddComboDialog.setOnClickListener { showComboDialog(null) }
    }

    private fun setupRecyclerView() {
        comboAdapter = ComboAdminAdapter(emptyList()) { selected ->
            showComboDialog(selected)
        }
        binding.rvAdminCombos.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = comboAdapter
        }

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val combo = comboAdapter.getItemAt(position)
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa Bỏng & Nước")
                    .setMessage("Bạn có chắc muốn xóa ${combo.name}?")
                    .setPositiveButton("Xóa") { _, _ -> viewModel.deleteCombo(combo.id) }
                    .setNegativeButton("Hủy") { _, _ -> comboAdapter.notifyItemChanged(position) }
                    .setOnCancelListener { comboAdapter.notifyItemChanged(position) }
                    .show()
            }
        }).attachToRecyclerView(binding.rvAdminCombos)
    }

    private fun setupSearch() {
        binding.etSearchCombo.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun observeViewModel() {
        viewModel.combos.observe(viewLifecycleOwner) { list ->
            comboAdapter.updateData(list)
        }
        viewModel.operationMessage.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { (success, message) ->
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                if (success) {
                    activeDialog?.dismiss()
                    activeDialog = null
                }
            }
        }
    }

    private fun iconResFromLabel(label: String): Int = when (label) {
        "Bắp Rang Bơ" -> R.drawable.ic_combo_popcorn
        "Nước Ngọt / Đồ Uống" -> R.drawable.ic_combo_drink
        else -> R.drawable.ic_combo_set
    }

    private fun labelFromIconRes(iconRes: Int): String = when (iconRes) {
        R.drawable.ic_combo_popcorn -> "Bắp Rang Bơ"
        R.drawable.ic_combo_drink -> "Nước Ngọt / Đồ Uống"
        else -> "Combo Bắp + Nước"
    }

    private fun showComboDialog(combo: ComboItem?) {
        val dialogBinding = DialogComboDetailBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
            .setView(dialogBinding.root)
            .create()
        activeDialog = dialog

        dialogBinding.spnDialogLoaiCombo.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, iconTypes)
        )

        if (combo == null) {
            dialogBinding.tvDialogComboTitle.text = "Thêm Bỏng & Nước"
            dialogBinding.layoutComboEditDelete.visibility = View.GONE
            dialogBinding.btnDialogComboAdd.visibility = View.VISIBLE
            dialogBinding.etDialogMaCombo.isEnabled = true
            dialogBinding.spnDialogLoaiCombo.setText(iconTypes[0], false)

            dialogBinding.btnDialogComboAdd.setOnClickListener {
                val id = dialogBinding.etDialogMaCombo.text.toString().trim()
                val name = dialogBinding.etDialogTenCombo.text.toString().trim()
                val price = dialogBinding.etDialogGiaCombo.text.toString().trim().toDoubleOrNull()
                if (id.isEmpty() || name.isEmpty() || price == null || price <= 0) {
                    Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ mã, tên và giá hợp lệ!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val newItem = ComboItem(
                    id = id,
                    name = name,
                    description = dialogBinding.etDialogMoTaCombo.text.toString().trim(),
                    price = price,
                    tag = dialogBinding.etDialogTagCombo.text.toString().trim().uppercase(),
                    iconRes = iconResFromLabel(dialogBinding.spnDialogLoaiCombo.text.toString())
                )
                viewModel.addCombo(newItem)
            }
        } else {
            dialogBinding.tvDialogComboTitle.text = "Chi Tiết Bỏng & Nước"
            dialogBinding.layoutComboEditDelete.visibility = View.VISIBLE
            dialogBinding.btnDialogComboAdd.visibility = View.GONE

            dialogBinding.etDialogMaCombo.setText(combo.id)
            dialogBinding.etDialogMaCombo.isEnabled = false
            dialogBinding.etDialogTenCombo.setText(combo.name)
            dialogBinding.etDialogGiaCombo.setText(combo.price.toInt().toString())
            dialogBinding.etDialogTagCombo.setText(combo.tag)
            dialogBinding.etDialogMoTaCombo.setText(combo.description)
            dialogBinding.spnDialogLoaiCombo.setText(labelFromIconRes(combo.iconRes), false)

            dialogBinding.btnDialogComboEdit.setOnClickListener {
                val name = dialogBinding.etDialogTenCombo.text.toString().trim()
                val price = dialogBinding.etDialogGiaCombo.text.toString().trim().toDoubleOrNull()
                if (name.isEmpty() || price == null || price <= 0) {
                    Toast.makeText(requireContext(), "Tên hoặc giá không hợp lệ!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val updated = ComboItem(
                    id = combo.id,
                    name = name,
                    description = dialogBinding.etDialogMoTaCombo.text.toString().trim(),
                    price = price,
                    tag = dialogBinding.etDialogTagCombo.text.toString().trim().uppercase(),
                    iconRes = iconResFromLabel(dialogBinding.spnDialogLoaiCombo.text.toString())
                )
                viewModel.updateCombo(updated)
            }

            dialogBinding.btnDialogComboDelete.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Xóa Bỏng & Nước")
                    .setMessage("Xóa ${combo.name} khỏi thực đơn?")
                    .setPositiveButton("Xóa") { _, _ -> viewModel.deleteCombo(combo.id) }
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
