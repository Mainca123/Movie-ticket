package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.myapplication.data.model.Account

@Entity(
    tableName = "TaiKhoan",
    indices = [Index(value = ["Username"], unique = true)]
)
data class AccountEntity(
    @PrimaryKey
    @ColumnInfo(name = "Id")
    val id: String,
    @ColumnInfo(name = "Username")
    val username: String,
    @ColumnInfo(name = "Email")
    val email: String = "",
    @ColumnInfo(name = "Phone")
    val phone: String = "",
    @ColumnInfo(name = "Password")
    val password: String,
    @ColumnInfo(name = "Role")
    val role: String = "user",
    @ColumnInfo(name = "Name")
    val name: String = "",
    @ColumnInfo(name = "Sex")
    val sex: String = "",
    @ColumnInfo(name = "Dob")
    val dob: String = "",
    @ColumnInfo(name = "TrangThai")
    val trangThai: String = "Đang hoạt động",
    @ColumnInfo(name = "DiemThuong")
    val diemThuong: Int = 0,
    @ColumnInfo(name = "CreatedAt")
    val createdAt: String = ""
) {
    fun toModel(): Account = Account(
        id = id,
        username = username,
        email = email,
        phone = phone,
        password = password,
        role = role,
        name = name,
        sex = sex,
        dob = dob,
        trangThai = trangThai,
        diemThuong = diemThuong
    )

    companion object {
        fun fromModel(account: Account, createdAt: String = ""): AccountEntity = AccountEntity(
            id = account.id,
            username = account.username,
            email = account.email,
            phone = account.phone,
            password = account.password,
            role = account.role,
            name = account.name,
            sex = account.sex,
            dob = account.dob,
            trangThai = account.trangThai,
            diemThuong = account.diemThuong,
            createdAt = createdAt
        )
    }
}
