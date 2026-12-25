package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.R
import com.example.myapplication.data.model.ComboItem

@Entity(tableName = "Combo")
data class ComboEntity(
    @PrimaryKey
    @ColumnInfo(name = "MaCombo")
    val maCombo: String,
    @ColumnInfo(name = "TenCombo")
    val tenCombo: String,
    @ColumnInfo(name = "MoTa")
    val moTa: String = "",
    @ColumnInfo(name = "Gia")
    val gia: Double = 0.0,
    @ColumnInfo(name = "Tag")
    val tag: String = "",
    @ColumnInfo(name = "LoaiIcon")
    val loaiIcon: String = "SET"
) {
    fun toModel(): ComboItem = ComboItem(
        id = maCombo,
        name = tenCombo,
        description = moTa,
        price = gia,
        tag = tag,
        iconRes = iconResForType(loaiIcon),
        quantity = 0
    )

    companion object {
        fun iconResForType(type: String): Int = when (type.uppercase()) {
            "POPCORN" -> R.drawable.ic_combo_popcorn
            "DRINK" -> R.drawable.ic_combo_drink
            else -> R.drawable.ic_combo_set
        }

        fun iconTypeForRes(iconRes: Int): String = when (iconRes) {
            R.drawable.ic_combo_popcorn -> "POPCORN"
            R.drawable.ic_combo_drink -> "DRINK"
            else -> "SET"
        }

        fun fromModel(item: ComboItem): ComboEntity = ComboEntity(
            maCombo = item.id,
            tenCombo = item.name,
            moTa = item.description,
            gia = item.price,
            tag = item.tag,
            loaiIcon = iconTypeForRes(item.iconRes)
        )
    }
}
