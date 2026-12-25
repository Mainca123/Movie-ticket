package com.example.myapplication.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.data.model.Movie

@Entity(tableName = "Phim")
data class MovieEntity(
    @PrimaryKey
    @ColumnInfo(name = "MaPhim")
    val maPhim: String,
    @ColumnInfo(name = "TenPhim")
    val tenPhim: String,
    @ColumnInfo(name = "TheLoai")
    val theLoai: String = "",
    @ColumnInfo(name = "ThoiLuong")
    val thoiLuong: Int = 0,
    @ColumnInfo(name = "NgayKhoiChieu")
    val ngayKhoiChieu: String = "",
    @ColumnInfo(name = "HinhAnh")
    val hinhAnh: String = "",
    @ColumnInfo(name = "DaoDien")
    val daoDien: String = "",
    @ColumnInfo(name = "DienVien")
    val dienVien: String = "",
    @ColumnInfo(name = "MoTa")
    val moTa: String = "",
    @ColumnInfo(name = "TrailerId")
    val trailerId: String = ""
) {
    fun toModel(): Movie = Movie(
        id = maPhim,
        title = tenPhim,
        genre = theLoai,
        duration = thoiLuong,
        releaseDate = ngayKhoiChieu,
        director = daoDien,
        actors = dienVien,
        description = moTa,
        image = hinhAnh,
        trailerId = trailerId
    )

    companion object {
        fun fromModel(movie: Movie): MovieEntity = MovieEntity(
            maPhim = movie.id,
            tenPhim = movie.title,
            theLoai = movie.genre,
            thoiLuong = movie.duration,
            ngayKhoiChieu = movie.releaseDate,
            hinhAnh = movie.image,
            daoDien = movie.director,
            dienVien = movie.actors,
            moTa = movie.description,
            trailerId = movie.trailerId
        )
    }
}
