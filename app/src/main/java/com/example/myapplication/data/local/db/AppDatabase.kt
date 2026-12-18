package com.example.myapplication.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myapplication.data.local.dao.*
import com.example.myapplication.data.local.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        AccountEntity::class,
        MovieEntity::class,
        RoomEntity::class,
        SeatEntity::class,
        ShowtimeEntity::class,
        TicketEntity::class,
        InvoiceEntity::class,
        InvoiceDetailEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun movieDao(): MovieDao
    // Thêm các DAO khác ở đây khi cần

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "QLRapChieuPhim_Room.db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(AppDatabaseCallback(scope, context))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope,
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Lấy instance thông qua getDatabase để đảm bảo không bị null
            scope.launch(Dispatchers.IO) {
                populateDatabase(getDatabase(context, scope))
            }
        }

        suspend fun populateDatabase(db: AppDatabase) {
            val accountDao = db.accountDao()
            val movieDao = db.movieDao()

            // Chèn dữ liệu mẫu
            accountDao.insertAccount(AccountEntity(
                id = "TK001", 
                username = "adminbcc", 
                email = "chungbc@gmail.com", 
                phone = "0912345678", 
                password = "123456", 
                role = "Quản lý tất cả", 
                name = "Bùi Cao Chung", 
                sex = "Nam", 
                dob = "1990-01-01"
            ))
            accountDao.insertAccount(AccountEntity(
                id = "KH001", 
                username = "customer1", 
                email = "anle@gmail.com", 
                phone = "0988001122", 
                password = "123456", 
                role = "user", 
                name = "Lê Văn An", 
                sex = "Nam", 
                dob = "2000-01-01"
            ))
            
            movieDao.insertMovie(MovieEntity("P001", "Avengers: Endgame", "Hành động", 181, "2019-04-26", "", "Russo Brothers", "Robert Downey Jr.", "The epic conclusion..."))
        }
    }
}
