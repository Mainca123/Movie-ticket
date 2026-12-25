package com.example.myapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myapplication.data.local.dao.AccountDao
import com.example.myapplication.data.local.dao.BookingDao
import com.example.myapplication.data.local.dao.ComboDao
import com.example.myapplication.data.local.dao.MovieDao
import com.example.myapplication.data.local.dao.ShowtimeDao
import com.example.myapplication.data.local.entity.AccountEntity
import com.example.myapplication.data.local.entity.ComboEntity
import com.example.myapplication.data.local.entity.InvoiceDetailEntity
import com.example.myapplication.data.local.entity.InvoiceEntity
import com.example.myapplication.data.local.entity.MovieEntity
import com.example.myapplication.data.local.entity.RoomEntity
import com.example.myapplication.data.local.entity.SeatEntity
import com.example.myapplication.data.local.entity.ShowtimeEntity
import com.example.myapplication.data.local.entity.TicketEntity
import com.example.myapplication.data.local.entity.VoucherEntity
import java.util.Locale

@Database(
    entities = [
        AccountEntity::class,
        MovieEntity::class,
        RoomEntity::class,
        SeatEntity::class,
        ShowtimeEntity::class,
        TicketEntity::class,
        InvoiceEntity::class,
        InvoiceDetailEntity::class,
        VoucherEntity::class,
        ComboEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun movieDao(): MovieDao
    abstract fun showtimeDao(): ShowtimeDao
    abstract fun bookingDao(): BookingDao
    abstract fun comboDao(): ComboDao

    companion object {
        private const val DATABASE_NAME = "QLRapChieuPhim_Room.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE Phim ADD COLUMN TrailerId TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE Phim SET TrailerId = 'vKQi3bBA1y8' WHERE MaPhim = 'P001' AND TrailerId = ''")
                db.execSQL("UPDATE Phim SET TrailerId = 'Way9Dexny3w' WHERE MaPhim = 'P011' AND TrailerId = ''")
                db.execSQL("UPDATE Phim SET TrailerId = 'uYPbbksJxIg' WHERE MaPhim = 'P014' AND TrailerId = ''")
                db.execSQL("UPDATE Phim SET TrailerId = 'qEVUtrk8_B4' WHERE MaPhim = 'P015' AND TrailerId = ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE SuatChieu ADD COLUMN RapChieu TEXT NOT NULL DEFAULT 'HAUI Minh Khai'")
                seedMultiCinemaShowtimes(db)
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `Combo` (" +
                        "`MaCombo` TEXT NOT NULL, " +
                        "`TenCombo` TEXT NOT NULL, " +
                        "`MoTa` TEXT NOT NULL, " +
                        "`Gia` REAL NOT NULL, " +
                        "`Tag` TEXT NOT NULL, " +
                        "`LoaiIcon` TEXT NOT NULL, " +
                        "PRIMARY KEY(`MaCombo`))"
                )
                seedDefaultCombos(db)
                db.execSQL("UPDATE SuatChieu SET RapChieu = 'HAUI Minh Khai' WHERE RapChieu = 'Beta Mỹ Đình'")
                db.execSQL("UPDATE SuatChieu SET RapChieu = 'HAUI Mỹ Đình' WHERE RapChieu = 'Beta Thanh Xuân'")
                db.execSQL("UPDATE SuatChieu SET RapChieu = 'HAUI Thanh Xuân' WHERE RapChieu = 'Beta Giải Phóng'")
            }
        }

        private fun seedDefaultCombos(db: SupportSQLiteDatabase) {
            val combos = listOf(
                arrayOf<Any>("CB01", "HAUI Combo 1", "1 Bắp rang bơ lớn (ngọt/phô mai) + 1 Nước ngọt size L", 79000.0, "BÁN CHẠY", "SET"),
                arrayOf<Any>("CB02", "Couple Combo", "1 Bắp rang bơ lớn + 2 Nước ngọt size L cho cặp đôi", 109000.0, "TIẾT KIỆM", "SET"),
                arrayOf<Any>("CB03", "Family Combo", "2 Bắp rang bơ lớn + 4 Nước ngọt size L cho nhóm bạn", 189000.0, "NHÓM BẠN", "SET"),
                arrayOf<Any>("CB04", "Bắp Rang Bơ Lớn", "Bắp rang bơ nóng giòn size L (Ngọt / Phô mai / Caramel)", 55000.0, "", "POPCORN"),
                arrayOf<Any>("CB05", "Nước Ngọt Tươi (Size L)", "Coca-Cola / Pepsi / Sprite / Fanta mát lạnh ly lớn", 35000.0, "", "DRINK"),
                arrayOf<Any>("CB06", "Trà Đào Cam Sả / Nước Suối", "Thức uống giải khát thanh mát không gas", 25000.0, "", "DRINK")
            )
            for (c in combos) {
                db.execSQL(
                    "INSERT OR IGNORE INTO Combo (MaCombo, TenCombo, MoTa, Gia, Tag, LoaiIcon) VALUES (?, ?, ?, ?, ?, ?)",
                    c
                )
            }
        }

        private fun seedMultiCinemaShowtimes(db: SupportSQLiteDatabase) {
            val cinemas = listOf("HAUI Minh Khai", "HAUI Mỹ Đình", "HAUI Thanh Xuân")
            val dates = listOf("2026-06-15", "2026-06-16", "2026-06-17")
            val timeSlots = listOf("09:30:00", "13:15:00", "17:30:00", "20:45:00")
            var stCounter = 100
            for (movieIdx in 1..20) {
                val mId = "P${String.format(Locale.US, "%03d", movieIdx)}"
                for ((cinemaIdx, cinema) in cinemas.withIndex()) {
                    for ((dateIdx, date) in dates.withIndex()) {
                        for (slotOffset in 0..1) {
                            val time = timeSlots[(movieIdx + cinemaIdx + dateIdx + slotOffset) % timeSlots.size]
                            val roomId = "P0${((movieIdx + cinemaIdx + slotOffset) % 3) + 1}"
                            val scId = "SC${String.format(Locale.US, "%04d", stCounter++)}"
                            val basePrice = when {
                                time.startsWith("09") -> 75000.0
                                time.startsWith("20") -> 105000.0
                                else -> 90000.0
                            }
                            db.execSQL(
                                "INSERT OR IGNORE INTO SuatChieu (MaSuatChieu, MaPhim, MaPhong, GioChieu, GiaVe, TrangThai, RapChieu) VALUES (?, ?, ?, ?, ?, ?, ?)",
                                arrayOf<Any>(scId, mId, roomId, "$date $time", basePrice, "Đang chiếu", cinema)
                            )
                        }
                    }
                }
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .fallbackToDestructiveMigration()
                    .addCallback(PrepopulateCallback)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private object PrepopulateCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            seedDatabase(db)
        }

        override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
            super.onDestructiveMigration(db)
            seedDatabase(db)
        }

        private fun seedDatabase(db: SupportSQLiteDatabase) {
            db.beginTransaction()
            try {
                // Seed Vouchers
                db.execSQL(
                    "INSERT INTO Voucher (MaVoucher, NoiDung, GiaTri, HSD, TrangThai) VALUES " +
                        "('BETA20', 'Giảm 20% cho thành viên mới', 0.2, '2026-12-31', 'Chưa dùng'), " +
                        "('CINEMA10', 'Giảm 10% cho hóa đơn trên 200k', 0.1, '2026-06-30', 'Chưa dùng')"
                )

                // Seed Rooms
                db.execSQL(
                    "INSERT INTO PhongChieu (MaPhong, TenPhong, SoGhe) VALUES " +
                        "('P01', 'Phòng 1', 80), ('P02', 'Phòng 2', 80), ('P03', 'Phòng 3', 80)"
                )

                // Seed Seats (P01-P03, A1-J8 = 80 seats per room)
                val rooms = listOf("P01", "P02", "P03")
                val rows = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J")
                for (room in rooms) {
                    for (row in rows) {
                        for (col in 1..8) {
                            db.execSQL(
                                "INSERT INTO Ghe (MaGhe, MaPhong, TenGhe) VALUES (?, ?, ?)",
                                arrayOf("${room}_$row$col", room, "$row$col")
                            )
                        }
                    }
                }

                // Seed Movies (P001-P020)
                val moviesData: List<Array<Any>> = listOf(
                    arrayOf<Any>("P001", "The Matrix", "Hành động, Khoa học viễn tưởng", 136, "1999-03-31", "drawable:matrix", "The Wachowskis", "Keanu Reeves, Laurence Fishburne", "Thomas Anderson, một hacker với biệt danh Neo, luôn cảm thấy có điều gì đó không ổn với thực tại xung quanh mình. Khi anh gặp được Morpheus bí ẩn, bức màn về thế giới thực đã được hé mở: nhân loại thực chất đang bị giam cầm trong một mô phỏng máy tính khổng lồ. Tham gia vào cuộc kháng chiến cuối cùng, Neo phải học cách bẻ cong các quy luật vật lý và chấp nhận định mệnh trở thành 'Người được chọn' để giải phóng con người."),
                    arrayOf<Any>("P002", "Forrest Gump", "Tâm lý, Tình cảm", 142, "1994-07-06", "drawable:forrestgump", "Robert Zemeckis", "Tom Hanks", "Forrest Gump là một chàng trai với chỉ số IQ thấp nhưng lại có một trái tim vô cùng thuần khiết và chân thành. Cuộc đời anh là một chuỗi những sự kiện kỳ diệu khi anh vô tình góp mặt vào những khoảnh khắc quan trọng nhất của lịch sử nước Mỹ hiện đại. Dẫu trải qua bao nhiêu biến cố, từ chiến trường khắc nghiệt đến ánh hào quang rực rỡ, Forrest vẫn luôn giữ trọn lời hứa và tình yêu sâu nặng dành cho người bạn thanh mai trúc mã Jenny."),
                    arrayOf<Any>("P003", "The Shawshank Redemption", "Tâm lý, Tội phạm", 142, "1994-09-23", "drawable:shawshank", "Frank Darabont", "Tim Robbins, Morgan Freeman", "Andy Dufresne, một chủ ngân hàng bị kết án oan vì tội giết vợ, phải đối mặt với thực tại tàn khốc của nhà tù Shawshank đầy rẫy sự bất công và bạo lực. Tại đây, anh đã kết bạn với Ellis Boyd 'Red' Redding và dùng trí tuệ cùng sự kiên trì của mình để mang lại hy vọng cho những tâm hồn đã héo úa. Câu chuyện là một bản anh hùng ca về sức mạnh của ý chí và tinh thần tự do, khẳng định rằng hy vọng là điều quý giá nhất mà không bức tường nhà tù nào có thể giam cầm."),
                    arrayOf<Any>("P004", "Gladiator", "Hành động, Lịch sử", 155, "2000-05-05", "drawable:gladiator", "Ridley Scott", "Russell Crowe", "Vị tướng vĩ đại Maximus bị phản bội bởi Commodus, đứa con tham vọng của Hoàng đế, sau khi gia đình ông bị sát hại một cách tàn nhẫn. Từ đỉnh cao quyền lực, Maximus bị đẩy xuống làm nô lệ và trở thành một đấu sĩ lừng danh trong đấu trường La Mã rực lửa. Với lòng hận thù rực cháy và khát khao công lý, ông chiến đấu không chỉ để sinh tồn mà còn để lật đổ kẻ bạo chúa và thực hiện lời hứa cuối cùng với người cha tinh thần của mình."),
                    arrayOf<Any>("P005", "La La Land", "Âm nhạc, Tình cảm", 128, "2016-12-09", "drawable:lalaland", "Damien Chazelle", "Ryan Gosling, Emma Stone", "Giữa lòng thành phố Los Angeles hoa lệ, Mia - một nữ diễn viên trẻ đầy tham vọng và Sebastian - một nhạc công jazz bảo thủ đã tìm thấy nhau thông qua những giai điệu đầy cảm xúc. Họ cùng nhau mơ mộng, cùng nhau vượt qua những thất bại cay đắng trên con đường chinh phục đỉnh cao nghệ thuật. Tuy nhiên, khi thành công dần gõ cửa, thực tại nghiệt ngã đã buộc họ phải lựa chọn giữa tình yêu cháy bỏng và đam mê cá nhân, tạo nên một bản tình ca vừa ngọt ngào vừa đầy tiếc nuối."),
                    arrayOf<Any>("P006", "The Lion King", "Hoạt hình, Gia đình", 88, "1994-06-24", "drawable:lionking", "Roger Allers", "Matthew Broderick", "Tại vùng đất kiêu hãnh Pride Lands, chú sư tử nhỏ Simba được sinh ra với định mệnh trở thành vị vua tương lai. Sau thảm kịch kinh hoàng do người chú Scar gây ra khiến vua cha Mufasa qua đời, Simba phải bỏ chạy và sống cuộc đời lang bạt đầy tủi nhục. Nhờ sự giúp đỡ của những người bạn mới, Simba đã tìm lại lòng dũng cảm, đối diện với quá khứ đau thương để trở về đòi lại vương vị và khôi phục sự cân bằng cho vương quốc."),
                    arrayOf<Any>("P007", "Harry Potter and the Sorcerer's Stone", "Phiêu lưu, Giả tưởng", 152, "2001-11-16", "drawable:harrypotter1", "Chris Columbus", "Daniel Radcliffe", "Harry Potter, một cậu bé mồ côi sống trong sự hắt hủi của gia đình dì dượng, đột nhiên phát hiện ra mình là một phù thủy vào sinh nhật lần thứ 11. Cậu được đưa đến trường Pháp thuật và Ma thuật Hogwarts, nơi cậu bắt đầu khám phá thế giới kỳ bí với những người bạn thân thiết Ron và Hermione. Tại đây, Harry không chỉ học phép thuật mà còn phải đối mặt với những bí mật đen tối về quá khứ và sự trỗi dậy của thế lực hắc ám đã sát hại cha mẹ mình."),
                    arrayOf<Any>("P008", "The Lord of the Rings: The Fellowship of the Ring", "Phiêu lưu, Giả tưởng", 178, "2001-12-19", "drawable:lotr1", "Peter Jackson", "Elijah Wood", "Trong thế giới Trung Địa huyền bí, chiếc Nhẫn Chủ tà ác của Chúa tể Sauron đã bị đánh thức sau hàng ngàn năm thất lạc. Một nhóm gồm chín thành viên đại diện cho các chủng tộc đã được thành lập với nhiệm vụ đưa chiếc nhẫn đến Núi Diệt Vong để tiêu hủy. Frodo Baggins, một chàng Hobbit bé nhỏ, gánh trên vai trọng trách nặng nề nhất trong hành trình đầy rẫy hiểm nguy, nơi lòng trung thành và lòng dũng cảm sẽ bị thử thách đến giới hạn cuối cùng."),
                    arrayOf<Any>("P009", "Fight Club", "Tâm lý", 139, "1999-10-15", "drawable:fightclub", "David Fincher", "Brad Pitt, Edward Norton", "Một thanh niên văn phòng bị mắc chứng mất ngủ mãn tính và cảm thấy trống rỗng giữa xã hội tiêu dùng hiện đại. Cuộc đời anh thay đổi hoàn toàn khi gặp Tyler Durden, một kẻ bán xà phòng đầy lôi cuốn với triết lý sống nổi loạn. Họ cùng nhau thành lập 'Fight Club' - một nơi đàn ông đến để giải phóng bản năng qua những trận đánh tay đôi. Nhưng đằng sau những trận chiến đó là một kế hoạch lật đổ hệ thống xã hội đầy điên rồ và những bí mật tâm lý kinh hoàng."),
                    arrayOf<Any>("P010", "Inglourious Basterds", "Chiến tranh, Hành động", 153, "2009-08-21", "drawable:basterds", "Quentin Tarantino", "Brad Pitt", "Trong bối cảnh nước Pháp bị phát xít Đức chiếm đóng, một nhóm lính Mỹ gốc Do Thái được gọi là 'The Basterds' đã gieo rắc nỗi kinh hoàng cho quân đội phát xít bằng những vụ ám sát tàn bạo. Kế hoạch của họ giao thoa với một cô gái người Do Thái đang nỗ lực trả thù cho gia đình tại một rạp chiếu phim ở Paris. Bộ phim là một sự hư cấu lịch sử đầy kịch tính, bạo lực và những màn đấu trí căng thẳng, dẫn đến một đoạn kết làm thay đổi cục diện Thế chiến II."),
                    arrayOf<Any>("P011", "Dune: Part Two", "Khoa học viễn tưởng, Phiêu lưu", 166, "2024-03-01", "drawable:dune2", "Denis Villeneuve", "Timothée Chalamet, Zendaya", "Paul Atreides tiếp tục hành trình trả thù đầy gian khổ sau cuộc tấn công đẫm máu đã hủy diệt gia tộc của mình trên hành tinh cát Arrakis. Anh phải học cách thích nghi với văn hóa của người Fremen và nỗ lực giành lấy lòng tin của họ để xây dựng một đội quân hùng mạnh. Giữa những âm mưu chính trị phức tạp và những tiên tri về một tương lai tăm tối, Paul phải lựa chọn giữa tình yêu với Chani và định mệnh trở thành đấng cứu thế của cả vũ trụ."),
                    arrayOf<Any>("P012", "Mai", "Tình cảm, Gia đình", 131, "2024-02-10", "drawable:mai", "Trấn Thành", "Phương Anh Đào, Tuấn Trần", "Mai là một người phụ nữ xinh đẹp nhưng mang trong mình quá khứ đầy tổn thương và nỗi đau thầm kín. Khi cô gặp Dương, một chàng trai trẻ phóng khoáng và nhiệt thành, trái tim băng giá của cô bắt đầu tan chảy trước sự chân thành của anh. Tuy nhiên, những định kiến xã hội và bí mật gia đình dần lộ diện, tạo nên những rào cản nghiệt ngã thử thách tình yêu của họ. Bộ phim là một lát cắt đầy xúc động về thân phận con người và khát vọng tìm kiếm hạnh phúc giữa những bão giông cuộc đời."),
                    arrayOf<Any>("P013", "Godzilla x Kong", "Hành động, Viễn tưởng", 115, "2024-03-29", "drawable:godzilla_kong", "Adam Wingard", "Rebecca Hall, Brian Tyree Henry", "Sau những trận chiến nảy lửa trước đó, hai quái thú khổng lồ Godzilla và Kong buộc phải gạt bỏ hiềm khích để cùng đối đầu với một thế lực hắc ám mới trỗi dậy từ sâu trong lòng Trái Đất. Mối đe dọa này không chỉ đe dọa sự sinh tồn của các Titan mà còn có thể khiến nhân loại đi đến hồi diệt vong. Những cuộc đối đầu kinh thiên động địa và những bí mật về nguồn gốc của các quái vật cổ xưa sẽ dần được hé lộ trong cuộc chiến sinh tử này."),
                    arrayOf<Any>("P014", "Oppenheimer", "Tiểu sử, Lịch sử", 180, "2023-07-21", "drawable:oppenheimer", "Christopher Nolan", "Cillian Murphy, Emily Blunt", "Bộ phim tái hiện cuộc đời đầy thăng trầm của J. Robert Oppenheimer, nhà vật lý lý thuyết được mệnh danh là 'cha đẻ của bom nguyên tử'. Trong cuộc chạy đua nghẹt thở tại Dự án Manhattan, ông đã cùng các cộng sự chế tạo nên thứ vũ khí có sức hủy diệt khủng khiếp nhất lịch sử nhân loại. Oppenheimer phải đối mặt với những dằn vặt đạo đức khôn nguôi và những hệ lụy chính trị nặng nề sau khi thế giới vĩnh viễn thay đổi bởi sức mạnh của hạt nhân."),
                    arrayOf<Any>("P015", "John Wick: Chapter 4", "Hành động, Tội phạm", 169, "2023-03-24", "drawable:johnwick4", "Chad Stahelski", "Keanu Reeves, Donnie Yen", "Sát thủ huyền thoại John Wick tiếp tục hành trình đơn độc chống lại Hội đồng Tối cao (High Table) để tìm kiếm con đường dẫn đến tự do thực sự. Từ New York đến Paris, Osaka và Berlin, John phải đối đầu với những sát thủ nguy hiểm bậc nhất thế giới và cả những người bạn cũ nay đã trở thành kẻ thù. Với những màn hành động mãn nhãn và kỹ xảo đỉnh cao, chương thứ tư này là một cuộc rượt đuổi không hồi kết nơi ranh giới giữa sự sống và cái chết chỉ cách nhau một viên đạn."),
                    arrayOf<Any>("P016", "Fast & Furious 10", "Hành động, Tội phạm", 141, "2023-05-19", "drawable:fast10", "Louis Leterrier", "Vin Diesel, Jason Momoa", "Gia đình của Dom Toretto đối mặt với thử thách lớn nhất từ trước đến nay khi Dante - đứa con trai đầy thù hận của một ông trùm ma túy trong quá khứ - xuất hiện để thực hiện kế hoạch trả thù tinh vi. Hắn nhắm vào những người mà Dom yêu thương nhất, buộc anh phải thực hiện một hành trình xuyên quốc gia để bảo vệ gia đình mình. Những màn đua xe nghẹt thở và những pha hành động cháy nổ đặc trưng sẽ đưa khán giả vào một cuộc chiến tốc độ đầy kịch tính."),
                    arrayOf<Any>("P017", "The Nun II", "Kinh dị", 110, "2023-09-08", "drawable:nun2", "Michael Chaves", "Taissa Farmiga", "Lấy bối cảnh nước Pháp những năm 1950, sơ Irene một lần nữa phải đối mặt với ác quỷ Valak - dưới hình dạng một ma sơ đầy ám ảnh - sau khi một linh mục bị sát hại một cách bí ẩn. Sự tà ác bắt đầu lan rộng trong ngôi trường nội trú, đe dọa linh hồn của những đứa trẻ vô tội. Irene phải vận dụng đức tin và lòng dũng cảm để thực hiện một cuộc trừ tà đầy nguy hiểm, đối diện trực tiếp với nỗi sợ hãi nguyên thủy nhất để ngăn chặn thế lực bóng tối."),
                    arrayOf<Any>("P018", "Coco", "Hoạt hình, Âm nhạc", 105, "2017-11-22", "drawable:coco", "Lee Unkrich", "Anthony Gonzalez", "Cậu bé Miguel với niềm đam mê âm nhạc mãnh liệt đã vô tình lạc vào Vùng Đất Linh Hồn đầy màu sắc trong ngày lễ Dia de los Muertos. Tại đây, cậu gặp gỡ người bạn đồng hành Hector và bắt đầu hành trình tìm kiếm sự thật về lịch sử gia đình vốn đã cấm kỵ âm nhạc từ nhiều đời. Bộ phim là một câu chuyện cảm động về tình cảm gia đình, sự tưởng nhớ người đã khuất và lòng kiên trì theo đuổi ước mơ, hòa quyện trong những giai điệu âm nhạc tuyệt vời."),
                    arrayOf<Any>("P019", "Up", "Hoạt hình, Phiêu lưu", 96, "2009-05-29", "drawable:up", "Pete Docter", "Ed Asner", "Ông lão Carl Fredricksen quyết định thực hiện lời hứa với người vợ quá cố bằng cách buộc hàng ngàn quả bóng bay vào ngôi nhà của mình để bay đến Thác Thiên Đường ở Nam Mỹ. Chuyến đi bỗng trở nên rắc rối khi ông phát hiện ra Russell - một cậu bé hướng đạo sinh đầy nhiệt huyết - đang kẹt ở hiên nhà. Hai con người ở hai thế hệ khác nhau đã cùng nhau trải qua một cuộc phiêu lưu kỳ thú, khám phá ra ý nghĩa thực sự của cuộc sống và tình bạn chân chính."),
                    arrayOf<Any>("P020", "The Conjuring", "Kinh dị", 112, "2013-07-19", "drawable:conjuring", "James Wan", "Patrick Wilson, Vera Farmiga", "Dựa trên một câu chuyện có thật, hai nhà điều tra hiện tượng siêu nhiên nổi tiếng Ed và Lorraine Warren được gọi đến để giúp đỡ gia đình Perron đang bị khủng bố bởi những thực thể tà ác trong ngôi nhà mới của họ. Khi những hiện tượng kỳ quái ngày càng trở nên bạo lực và đe dọa đến tính mạng, vợ chồng Warren phát hiện ra một lịch sử đen tối và một lời nguyền kinh hoàng đang ám lấy mảnh đất này. Cuộc chiến giành giật linh hồn bắt đầu đầy căng thẳng và rùng rợn.")
                )
                val defaultTrailers = mapOf(
                    "P001" to "vKQi3bBA1y8",
                    "P011" to "Way9Dexny3w",
                    "P014" to "uYPbbksJxIg",
                    "P015" to "qEVUtrk8_B4"
                )
                for (m in moviesData) {
                    val movieId = m[0] as String
                    val trailerId = defaultTrailers[movieId] ?: ""
                    db.execSQL(
                        "INSERT INTO Phim (MaPhim, TenPhim, TheLoai, ThoiLuong, NgayKhoiChieu, HinhAnh, DaoDien, DienVien, MoTa, TrailerId) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        arrayOf(*m, trailerId)
                    )
                }

                // Seed Showtimes across 3 HAUI Cinemas branches & default Combos
                seedMultiCinemaShowtimes(db)
                seedDefaultCombos(db)

                // Seed Admin & Customer Accounts
                val accounts = listOf(
                    arrayOf("TK001", "admin1", "chungbc@gmail.com", "0912345678", "123456", "Quản lý tất cả", "Bùi Cao Chung", "Nam"),
                    arrayOf("TK002", "admin2", "nam@gmail.com", "0912345679", "123456", "Quản lý vé, Quản lý hóa đơn", "Nguyễn Văn Nam", "Nam"),
                    arrayOf("TK003", "admin3", "khanh@gmail.com", "0912345680", "123456", "Quản lý phim, Quản lý suất chiếu", "Trần Quốc Khánh", "Nam"),
                    arrayOf("TK004", "admin4", "nga@gmail.com", "0912345681", "123456", "Quản lý khách hàng", "Lê Thị Nga", "Nữ"),
                    arrayOf("TK005", "admin5", "quan@gmail.com", "0912345682", "123456", "Quản lý tất cả", "Phạm Minh Quân", "Nam"),
                    arrayOf("KH001", "customer1", "huy@gmail.com", "0988001122", "123456", "user", "Hoàng Quang Huy", "Nam"),
                    arrayOf("KH002", "customer2", "hien@gmail.com", "0988777666", "123456", "user", "Vũ Thu Hiền", "Nữ"),
                    arrayOf("KH003", "customer3", "tung@gmail.com", "0977111222", "123456", "user", "Đỗ Thanh Tùng", "Nam"),
                    arrayOf("KH004", "customer4", "anle@gmail.com", "0966555444", "123456", "user", "Lê Văn An", "Nam"),
                    arrayOf("KH005", "customer5", "maingt@gmail.com", "0955333444", "123456", "user", "Nguyễn Thị Mai", "Nữ")
                )
                for (acc in accounts) {
                    db.execSQL(
                        "INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex, Dob, TrangThai, DiemThuong, CreatedAt) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, '', 'Đang hoạt động', 0, datetime('now'))",
                        acc
                    )
                }

                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }
}
