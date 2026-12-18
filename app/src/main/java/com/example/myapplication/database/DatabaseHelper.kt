package com.example.myapplication.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.myapplication.model.*

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "QLRapChieuPhim.db"
        private const val DATABASE_VERSION = 14 // Updated Dec 2026 schedule & team accounts
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE Phim (MaPhim TEXT PRIMARY KEY, TenPhim TEXT NOT NULL, TheLoai TEXT, ThoiLuong INTEGER, NgayKhoiChieu TEXT, HinhAnh TEXT, DaoDien TEXT, DienVien TEXT, MoTa TEXT)")
        db.execSQL("CREATE TABLE PhongChieu (MaPhong TEXT PRIMARY KEY, TenPhong TEXT, SoGhe INTEGER)")
        db.execSQL("CREATE TABLE SuatChieu (MaSuatChieu TEXT PRIMARY KEY, MaPhim TEXT, MaPhong TEXT, GioChieu TEXT, GiaVe REAL, TrangThai TEXT, FOREIGN KEY (MaPhim) REFERENCES Phim(MaPhim), FOREIGN KEY (MaPhong) REFERENCES PhongChieu(MaPhong))")
        db.execSQL("CREATE TABLE Ghe (MaGhe TEXT PRIMARY KEY, MaPhong TEXT, TenGhe TEXT, FOREIGN KEY (MaPhong) REFERENCES PhongChieu(MaPhong))")
        db.execSQL("CREATE TABLE TaiKhoan (Id TEXT PRIMARY KEY, Username TEXT UNIQUE, Email TEXT, Phone TEXT, Password TEXT, Role TEXT DEFAULT 'user', Name TEXT, Sex TEXT, Dob TEXT, TrangThai TEXT DEFAULT 'Đang hoạt động', DiemThuong INTEGER DEFAULT 0, CreatedAt DATETIME DEFAULT CURRENT_TIMESTAMP)")
        db.execSQL("CREATE TABLE Ve (MaVe TEXT PRIMARY KEY, MaSuatChieu TEXT, MaGhe TEXT, IdTaiKhoan TEXT, TrangThai TEXT, ThoiGianDat DATETIME DEFAULT CURRENT_TIMESTAMP, UNIQUE (MaSuatChieu, MaGhe), FOREIGN KEY (MaSuatChieu) REFERENCES SuatChieu(MaSuatChieu), FOREIGN KEY (MaGhe) REFERENCES Ghe(MaGhe), FOREIGN KEY (IdTaiKhoan) REFERENCES TaiKhoan(Id))")
        db.execSQL("CREATE TABLE HoaDon (MaHD TEXT PRIMARY KEY, IdTaiKhoan TEXT, NgayLap DATETIME DEFAULT CURRENT_TIMESTAMP, TongTien REAL, GhiChu TEXT, TrangThai TEXT DEFAULT 'Đã thanh toán', FOREIGN KEY (IdTaiKhoan) REFERENCES TaiKhoan(Id))")
        db.execSQL("CREATE TABLE ChiTietHoaDon (MaHD TEXT, MaVe TEXT, PRIMARY KEY (MaHD, MaVe), FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD), FOREIGN KEY (MaVe) REFERENCES Ve(MaVe))")
        db.execSQL("CREATE TABLE Voucher (MaVoucher TEXT PRIMARY KEY, NoiDung TEXT, GiaTri REAL, HSD TEXT, TrangThai TEXT DEFAULT 'Chưa dùng')")

        db.beginTransaction()
        try {
            // Seed Vouchers (Valid in Dec 2026)
            db.execSQL("INSERT INTO Voucher (MaVoucher, NoiDung, GiaTri, HSD) VALUES ('BETA20', 'Giảm 20% cho thành viên mới', 0.2, '2026-12-31'), ('CINEMA10', 'Giảm 10% cho hóa đơn trên 200k', 0.1, '2026-12-31')")
            
            // Seed Rooms
            db.execSQL("INSERT INTO PhongChieu (MaPhong, TenPhong, SoGhe) VALUES ('P01', 'Phòng 1', 40), ('P02', 'Phòng 2', 40), ('P03', 'Phòng 3', 40)")
            
            // Seed Seats (P01-P03, A1-E8)
            val rooms = listOf("P01", "P02", "P03")
            for (room in rooms) {
                for (row in listOf("A", "B", "C", "D", "E")) {
                    for (col in 1..8) {
                        db.execSQL("INSERT INTO Ghe (MaGhe, MaPhong, TenGhe) VALUES ('${room}_$row$col', '$room', '$row$col')")
                    }
                }
            }

            // Seed Movies (P001-P020) - PROFESSIONALLY EXPANDED DATA
            val moviesData = listOf(
                arrayOf("P001", "The Matrix", "Hành động, Khoa học viễn tưởng", "136", "1999-03-31", "drawable:matrix", "The Wachowskis", "Keanu Reeves, Laurence Fishburne", "Thomas Anderson, một hacker với biệt danh Neo, luôn cảm thấy có điều gì đó không ổn với thực tại xung quanh mình. Khi anh gặp được Morpheus bí ẩn, bức màn về thế giới thực đã được hé mở: nhân loại thực chất đang bị giam cầm trong một mô phỏng máy tính khổng lồ. Tham gia vào cuộc kháng chiến cuối cùng, Neo phải học cách bẻ cong các quy luật vật lý và chấp nhận định mệnh trở thành ''Người được chọn'' để giải phóng con người."),
                arrayOf("P002", "Forrest Gump", "Tâm lý, Tình cảm", "142", "1994-07-06", "drawable:forrestgump", "Robert Zemeckis", "Tom Hanks", "Forrest Gump là một chàng trai với chỉ số IQ thấp nhưng lại có một trái tim vô cùng thuần khiết và chân thành. Cuộc đời anh là một chuỗi những sự kiện kỳ diệu khi anh vô tình góp mặt vào những khoảnh khắc quan trọng nhất của lịch sử nước Mỹ hiện đại. Dẫu trải qua bao nhiêu biến cố, từ chiến trường khắc nghiệt đến ánh hào quang rực rỡ, Forrest vẫn luôn giữ trọn lời hứa và tình yêu sâu nặng dành cho người bạn thanh mai trúc mã Jenny."),
                arrayOf("P003", "The Shawshank Redemption", "Tâm lý, Tội phạm", "142", "1994-09-23", "drawable:shawshank", "Frank Darabont", "Tim Robbins, Morgan Freeman", "Andy Dufresne, một chủ ngân hàng bị kết án oan vì tội giết vợ, phải đối mặt với thực tại tàn khốc của nhà tù Shawshank đầy rẫy sự bất công và bạo lực. Tại đây, anh đã kết bạn với Ellis Boyd ''Red'' Redding và dùng trí tuệ cùng sự kiên trì của mình để mang lại hy vọng cho những tâm hồn đã héo úa. Câu chuyện là một bản anh hùng ca về sức mạnh của ý chí và tinh thần tự do, khẳng định rằng hy vọng là điều quý giá nhất mà không bức tường nhà tù nào có thể giam cầm."),
                arrayOf("P004", "Gladiator", "Hành động, Lịch sử", "155", "2000-05-05", "drawable:gladiator", "Ridley Scott", "Russell Crowe", "Vị tướng vĩ đại Maximus bị phản bội bởi Commodus, đứa con tham vọng của Hoàng đế, sau khi gia đình ông bị sát hại một cách tàn nhẫn. Từ đỉnh cao quyền lực, Maximus bị đẩy xuống làm nô lệ và trở thành một đấu sĩ lừng danh trong đấu trường La Mã rực lửa. Với lòng hận thù rực cháy và khát khao công lý, ông chiến đấu không chỉ để sinh tồn mà còn để lật đổ kẻ bạo chúa và thực hiện lời hứa cuối cùng với người cha tinh thần của mình."),
                arrayOf("P005", "La La Land", "Âm nhạc, Tình cảm", "128", "2016-12-09", "drawable:lalaland", "Damien Chazelle", "Ryan Gosling, Emma Stone", "Giữa lòng thành phố Los Angeles hoa lệ, Mia - một nữ diễn viên trẻ đầy tham vọng và Sebastian - một nhạc công jazz bảo thủ đã tìm thấy nhau thông qua những giai điệu đầy cảm xúc. Họ cùng nhau mơ mộng, cùng nhau vượt qua những thất bại cay đắng trên con đường chinh phục đỉnh cao nghệ thuật. Tuy nhiên, khi thành công dần gõ cửa, thực tại nghiệt ngã đã buộc họ phải lựa chọn giữa tình yêu cháy bỏng và đam mê cá nhân, tạo nên một bản tình ca vừa ngọt ngào vừa đầy tiếc nuối."),
                arrayOf("P006", "The Lion King", "Hoạt hình, Gia đình", "88", "1994-06-24", "drawable:lionking", "Roger Allers", "Matthew Broderick", "Tại vùng đất kiêu hãnh Pride Lands, chú sư tử nhỏ Simba được sinh ra với định mệnh trở thành vị vua tương lai. Sau thảm kịch kinh hoàng do người chú Scar gây ra khiến vua cha Mufasa qua đời, Simba phải bỏ chạy và sống cuộc đời lang bạt đầy tủi nhục. Nhờ sự giúp đỡ của những người bạn mới, Simba đã tìm lại lòng dũng cảm, đối diện với quá khứ đau thương để trở về đòi lại vương vị và khôi phục sự cân bằng cho vương quốc."),
                arrayOf("P007", "Harry Potter and the Sorcerer''s Stone", "Phiêu lưu, Giả tưởng", "152", "2001-11-16", "drawable:harrypotter1", "Chris Columbus", "Daniel Radcliffe", "Harry Potter, một cậu bé mồ côi sống trong sự hắt hủi của gia đình dì dượng, đột nhiên phát hiện ra mình là một phù thủy vào sinh nhật lần thứ 11. Cậu được đưa đến trường Pháp thuật và Ma thuật Hogwarts, nơi cậu bắt đầu khám phá thế giới kỳ bí với những người bạn thân thiết Ron và Hermione. Tại đây, Harry không chỉ học phép thuật mà còn phải đối mặt với những bí mật đen tối về quá khứ và sự trỗi dậy của thế lực hắc ám đã sát hại cha mẹ mình."),
                arrayOf("P008", "The Lord of the Rings: The Fellowship of the Ring", "Phiêu lưu, Giả tưởng", "178", "2001-12-19", "drawable:lotr1", "Peter Jackson", "Elijah Wood", "Trong thế giới Trung Địa huyền bí, chiếc Nhẫn Chủ tà ác của Chúa tể Sauron đã bị đánh thức sau hàng ngàn năm thất lạc. Một nhóm gồm chín thành viên đại diện cho các chủng tộc đã được thành lập với nhiệm vụ đưa chiếc nhẫn đến Núi Diệt Vong để tiêu hủy. Frodo Baggins, một chàng Hobbit bé nhỏ, gánh trên vai trọng trách nặng nề nhất trong hành trình đầy rẫy hiểm nguy, nơi lòng trung thành và lòng dũng cảm sẽ bị thử thách đến giới hạn cuối cùng."),
                arrayOf("P009", "Fight Club", "Tâm lý", "139", "1999-10-15", "drawable:fightclub", "David Fincher", "Brad Pitt, Edward Norton", "Một thanh niên văn phòng bị mắc chứng mất ngủ mãn tính và cảm thấy trống rỗng giữa xã hội tiêu dùng hiện đại. Cuộc đời anh thay đổi hoàn toàn khi gặp Tyler Durden, một kẻ bán xà phòng đầy lôi cuốn với triết lý sống nổi loạn. Họ cùng nhau thành lập ''Fight Club'' - một nơi đàn ông đến để giải phóng bản năng qua những trận đánh tay đôi. Nhưng đằng sau những trận chiến đó là một kế hoạch lật đổ hệ thống xã hội đầy điên rồ và những bí mật tâm lý kinh hoàng."),
                arrayOf("P010", "Inglourious Basterds", "Chiến tranh, Hành động", "153", "2009-08-21", "drawable:basterds", "Quentin Tarantino", "Brad Pitt", "Trong bối cảnh nước Pháp bị phát xít Đức chiếm đóng, một nhóm lính Mỹ gốc Do Thái được gọi là ''The Basterds'' đã gieo rắc nỗi kinh hoàng cho quân đội phát xít bằng những vụ ám sát tàn bạo. Kế hoạch của họ giao thoa với một cô gái người Do Thái đang nỗ lực trả thù cho gia đình tại một rạp chiếu phim ở Paris. Bộ phim là một sự hư cấu lịch sử đầy kịch tính, bạo lực và những màn đấu trí căng thẳng, dẫn đến một đoạn kết làm thay đổi cục diện Thế chiến II."),
                arrayOf("P011", "Dune: Part Two", "Khoa học viễn tưởng, Phiêu lưu", "166", "2024-03-01", "drawable:dune2", "Denis Villeneuve", "Timothée Chalamet, Zendaya", "Paul Atreides tiếp tục hành trình trả thù đầy gian khổ sau cuộc tấn công đẫm máu đã hủy diệt gia tộc của mình trên hành tinh cát Arrakis. Anh phải học cách thích nghi với văn hóa của người Fremen và nỗ lực giành lấy lòng tin của họ để xây dựng một đội quân hùng mạnh. Giữa những âm mưu chính trị phức tạp và những tiên tri về một tương lai tăm tối, Paul phải lựa chọn giữa tình yêu với Chani và định mệnh trở thành đấng cứu thế của cả vũ trụ."),
                arrayOf("P012", "Mai", "Tình cảm, Gia đình", "131", "2024-02-10", "drawable:mai", "Trấn Thành", "Phương Anh Đào, Tuấn Trần", "Mai là một người phụ nữ xinh đẹp nhưng mang trong mình quá khứ đầy tổn thương và nỗi đau thầm kín. Khi cô gặp Dương, một chàng trai trẻ phóng khoáng và nhiệt thành, trái tim băng giá của cô bắt đầu tan chảy trước sự chân thành của anh. Tuy nhiên, những định kiến xã hội và bí mật gia đình dần lộ diện, tạo nên những rào cản nghiệt ngã thử thách tình yêu của họ. Bộ phim là một lát cắt đầy xúc động về thân phận con người và khát vọng tìm kiếm hạnh phúc giữa những bão giông cuộc đời."),
                arrayOf("P013", "Godzilla x Kong", "Hành động, Viễn tưởng", "115", "2024-03-29", "drawable:godzilla_kong", "Adam Wingard", "Rebecca Hall, Brian Tyree Henry", "Sau những trận chiến nảy lửa trước đó, hai quái thú khổng lồ Godzilla và Kong buộc phải gạt bỏ hiềm khích để cùng đối đầu với một thế lực hắc ám mới trỗi dậy từ sâu trong lòng Trái Đất. Mối đe dọa này không chỉ đe dọa sự sinh tồn của các Titan mà còn có thể khiến nhân loại đi đến hồi diệt vong. Những cuộc đối đầu kinh thiên động địa và những bí mật về nguồn gốc của các quái vật cổ xưa sẽ dần được hé lộ trong cuộc chiến sinh tử này."),
                arrayOf("P014", "Oppenheimer", "Tiểu sử, Lịch sử", "180", "2023-07-21", "drawable:oppenheimer", "Christopher Nolan", "Cillian Murphy, Emily Blunt", "Bộ phim tái hiện cuộc đời đầy thăng trầm của J. Robert Oppenheimer, nhà vật lý lý thuyết được mệnh danh là ''cha đẻ của bom nguyên tử''. Trong cuộc chạy đua nghẹt thở tại Dự án Manhattan, ông đã cùng các cộng sự chế tạo nên thứ vũ khí có sức hủy diệt khủng khiếp nhất lịch sử nhân loại. Oppenheimer phải đối mặt với những dằn vặt đạo đức khôn nguôi và những hệ lụy chính trị nặng nề sau khi thế giới vĩnh viễn thay đổi bởi sức mạnh của hạt nhân."),
                arrayOf("P015", "John Wick: Chapter 4", "Hành động, Tội phạm", "169", "2023-03-24", "drawable:johnwick4", "Chad Stahelski", "Keanu Reeves, Donnie Yen", "Sát thủ huyền thoại John Wick tiếp tục hành trình đơn độc chống lại Hội đồng Tối cao (High Table) để tìm kiếm con đường dẫn đến tự do thực sự. Từ New York đến Paris, Osaka và Berlin, John phải đối đầu với những sát thủ nguy hiểm bậc nhất thế giới và cả những người bạn cũ nay đã trở thành kẻ thù. Với những màn hành động mãn nhãn và kỹ xảo đỉnh cao, chương thứ tư này là một cuộc rượt đuổi không hồi kết nơi ranh giới giữa sự sống và cái chết chỉ cách nhau một viên đạn."),
                arrayOf("P016", "Fast & Furious 10", "Hành động, Tội phạm", "141", "2023-05-19", "drawable:fast10", "Louis Leterrier", "Vin Diesel, Jason Momoa", "Gia đình của Dom Toretto đối mặt với thử thách lớn nhất từ trước đến nay khi Dante - đứa con trai đầy thù hận của một ông trùm ma túy trong quá khứ - xuất hiện để thực hiện kế hoạch trả thù tinh vi. Hắn nhắm vào những người mà Dom yêu thương nhất, buộc anh phải thực hiện một hành trình xuyên quốc gia để bảo vệ gia đình mình. Những màn đua xe nghẹt thở và những pha hành động cháy nổ đặc trưng sẽ đưa khán giả vào một cuộc chiến tốc độ đầy kịch tính."),
                arrayOf("P017", "The Nun II", "Kinh dị", "110", "2023-09-08", "drawable:nun2", "Michael Chaves", "Taissa Farmiga", "Lấy bối cảnh nước Pháp những năm 1950, sơ Irene một lần nữa phải đối mặt với ác quỷ Valak - dưới hình dạng một ma sơ đầy ám ảnh - sau khi một linh mục bị sát hại một cách bí ẩn. Sự tà ác bắt đầu lan rộng trong ngôi trường nội trú, đe dọa linh hồn của những đứa trẻ vô tội. Irene phải vận dụng đức tin và lòng dũng cảm để thực hiện một cuộc trừ tà đầy nguy hiểm, đối diện trực tiếp với nỗi sợ hãi nguyên thủy nhất để ngăn chặn thế lực bóng tối."),
                arrayOf("P018", "Coco", "Hoạt hình, Âm nhạc", "105", "2017-11-22", "drawable:coco", "Lee Unkrich", "Anthony Gonzalez", "Cậu bé Miguel với niềm đam mê âm nhạc mãnh liệt đã vô tình lạc vào Vùng Đất Linh Hồn đầy màu sắc trong ngày lễ Dia de los Muertos. Tại đây, cậu gặp gỡ người bạn đồng hành Hector và bắt đầu hành trình tìm kiếm sự thật về lịch sử gia đình vốn đã cấm kỵ âm nhạc từ nhiều đời. Bộ phim là một câu chuyện cảm động về tình cảm gia đình, sự tưởng nhớ người đã khuất và lòng kiên trì theo đuổi ước mơ, hòa quyện trong những giai điệu âm nhạc tuyệt vời."),
                arrayOf("P019", "Up", "Hoạt hình, Phiêu lưu", "96", "2009-05-29", "drawable:up", "Pete Docter", "Ed Asner", "Ông lão Carl Fredricksen quyết định thực hiện lời hứa với người vợ quá cố bằng cách buộc hàng ngàn quả bóng bay vào ngôi nhà của mình để bay đến Thác Thiên Đường ở Nam Mỹ. Chuyến đi bỗng trở nên rắc rối khi ông phát hiện ra Russell - một cậu bé hướng đạo sinh đầy nhiệt huyết - đang kẹt ở hiên nhà. Hai con người ở hai thế hệ khác nhau đã cùng nhau trải qua một cuộc phiêu lưu kỳ thú, khám phá ra ý nghĩa thực sự của cuộc sống và tình bạn chân chính."),
                arrayOf("P020", "The Conjuring", "Kinh dị", "112", "2013-07-19", "drawable:conjuring", "James Wan", "Patrick Wilson, Vera Farmiga", "Dựa trên một câu chuyện có thật, hai nhà điều tra hiện tượng siêu nhiên nổi tiếng Ed và Lorraine Warren được gọi đến để giúp đỡ gia đình Perron đang bị khủng bố bởi những thực thể tà ác trong ngôi nhà mới của họ. Khi những hiện tượng kỳ quái ngày càng trở nên bạo lực và đe dọa đến tính mạng, vợ chồng Warren phát hiện ra một lịch sử đen tối và một lời nguyền kinh hoàng đang ám lấy mảnh đất này. Cuộc chiến giành giật linh hồn bắt đầu đầy căng thẳng và rùng rợn.")
            )
            for (m in moviesData) {
                db.execSQL("INSERT INTO Phim (MaPhim, TenPhim, TheLoai, ThoiLuong, NgayKhoiChieu, HinhAnh, DaoDien, DienVien, MoTa) VALUES ('${m[0]}', '${m[1]}', '${m[2]}', ${m[3]}, '${m[4]}', '${m[5]}', '${m[6]}', '${m[7]}', '${m[8]}')")
            }

            // Seed Showtimes (Dec 2026 — 40 non-overlapping showtimes across 20 movies, 3 rooms, 5 days)
            val dates = listOf("2026-12-19", "2026-12-20", "2026-12-21", "2026-12-22", "2026-12-23")
            val times = listOf("09:00:00", "12:00:00", "15:00:00", "18:00:00", "21:00:00", "23:00:00")
            val usedSlots = mutableSetOf<String>()
            var stCount = 1
            for (i in 1..20) {
                val mId = "P${String.format("%03d", i)}"
                // Each movie gets 2 showtimes with unique (room, date, time)
                for (j in 0..1) {
                    var offset = 0
                    var dateStr: String
                    var t: String
                    var rId: String
                    while (true) {
                        val slotIndex = (stCount - 1) + offset
                        dateStr = dates[slotIndex % dates.size]
                        t = times[(slotIndex / dates.size) % times.size]
                        rId = "P0${((slotIndex / (dates.size * times.size)) % 3) + 1}"
                        val key = "${rId}_${dateStr}_${t}"
                        if (usedSlots.add(key)) break
                        offset++
                    }
                    val scId = "SC${String.format("%03d", stCount)}"
                    val price = when {
                        t.startsWith("09") || t.startsWith("12") -> 75000.0
                        t.startsWith("21") || t.startsWith("23") -> 110000.0
                        rId == "P03" -> 105000.0
                        else -> 90000.0
                    }
                    db.execSQL("INSERT INTO SuatChieu (MaSuatChieu, MaPhim, MaPhong, GioChieu, GiaVe, TrangThai) VALUES ('$scId', '$mId', '$rId', '$dateStr $t', $price, 'Đang chiếu')")
                    stCount++
                }
            }

            // Seed 5 Team Member Admin Accounts (Nhóm 402 - Lớp 20261IT6029004)
            db.execSQL("INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex) VALUES ('TK001', 'chinh_admin', 'chinhgs@haui.edu.vn', '0912345601', '123456', 'Quản lý tất cả', 'Giàng Seo Chính', 'Nam')")
            db.execSQL("INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex) VALUES ('TK002', 'tuan_phim', 'tuannc@haui.edu.vn', '0912345602', '123456', 'Quản lý phim, Quản lý suất chiếu', 'Nguyễn Công Tuấn', 'Nam')")
            db.execSQL("INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex) VALUES ('TK003', 'dong_ve', 'dongps@haui.edu.vn', '0912345603', '123456', 'Quản lý vé, Quản lý hóa đơn', 'Phùng Sơn Đông', 'Nam')")
            db.execSQL("INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex) VALUES ('TK004', 'nam_khach', 'namcv@haui.edu.vn', '0912345604', '123456', 'Quản lý khách hàng', 'Cà Văn Nam', 'Nam')")
            db.execSQL("INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex) VALUES ('TK005', 'khanh_admin', 'khanhnn@haui.edu.vn', '0912345605', '123456', 'Quản lý tất cả', 'Nguyễn Ninh Khánh', 'Nam')")

            // Seed 5 Simulated Customer Accounts
            db.execSQL("INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex) VALUES ('KH001', 'khach_huy', 'huy.hq@gmail.com', '0988001122', '123456', 'user', 'Hoàng Quang Huy', 'Nam')")
            db.execSQL("INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex) VALUES ('KH002', 'khach_hien', 'hien.vt@gmail.com', '0988777666', '123456', 'user', 'Vũ Thu Hiền', 'Nữ')")
            db.execSQL("INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex) VALUES ('KH003', 'khach_tung', 'tung.dt@gmail.com', '0977111222', '123456', 'user', 'Đỗ Thanh Tùng', 'Nam')")
            db.execSQL("INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex) VALUES ('KH004', 'khach_an', 'an.lv@gmail.com', '0966555444', '123456', 'user', 'Lê Văn An', 'Nam')")
            db.execSQL("INSERT INTO TaiKhoan (Id, Username, Email, Phone, Password, Role, Name, Sex) VALUES ('KH005', 'khach_mai', 'mai.nt@gmail.com', '0955333444', '123456', 'user', 'Nguyễn Thị Mai', 'Nữ')")

            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ChiTietHoaDon"); db.execSQL("DROP TABLE IF EXISTS HoaDon"); db.execSQL("DROP TABLE IF EXISTS Ve"); db.execSQL("DROP TABLE IF EXISTS TaiKhoan"); db.execSQL("DROP TABLE IF EXISTS Ghe"); db.execSQL("DROP TABLE IF EXISTS SuatChieu"); db.execSQL("DROP TABLE IF EXISTS PhongChieu"); db.execSQL("DROP TABLE IF EXISTS Phim"); db.execSQL("DROP TABLE IF EXISTS Voucher")
        onCreate(db)
    }

    private fun getAccountFromCursor(c: Cursor): Account {
        return Account(
            id = c.getString(c.getColumnIndexOrThrow("Id")),
            username = c.getString(c.getColumnIndexOrThrow("Username")),
            email = c.getString(c.getColumnIndexOrThrow("Email")),
            phone = c.getString(c.getColumnIndexOrThrow("Phone")),
            password = c.getString(c.getColumnIndexOrThrow("Password")),
            role = c.getString(c.getColumnIndexOrThrow("Role")),
            name = c.getString(c.getColumnIndexOrThrow("Name")),
            sex = c.getString(c.getColumnIndexOrThrow("Sex")),
            dob = c.getString(c.getColumnIndexOrThrow("Dob")) ?: "",
            trangThai = c.getString(c.getColumnIndexOrThrow("TrangThai")),
            diemThuong = c.getInt(c.getColumnIndexOrThrow("DiemThuong"))
        )
    }

    fun checkLogin(username: String, pass: String): Account? {
        val db = this.readableDatabase
        val c = db.rawQuery("SELECT * FROM TaiKhoan WHERE (Username = ? OR Email = ?) AND Password = ?", arrayOf(username, username, pass))
        var acc: Account? = null
        if (c.moveToFirst()) acc = getAccountFromCursor(c)
        c.close(); return acc
    }

    fun registerUser(acc: Account): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("Id", acc.id); put("Username", acc.username); put("Email", acc.email); put("Phone", acc.phone); put("Password", acc.password); put("Role", acc.role); put("Name", acc.name); put("Sex", acc.sex); put("Dob", acc.dob); put("TrangThai", acc.trangThai); put("DiemThuong", acc.diemThuong) }
        return db.insert("TaiKhoan", null, cv) != -1L
    }

    fun getAllMovies(): List<Movie> {
        val list = mutableListOf<Movie>()
        val db = this.readableDatabase
        val c = db.rawQuery("SELECT * FROM Phim", null)
        if (c.moveToFirst()) { 
            do { 
                list.add(Movie(
                    id = c.getString(c.getColumnIndexOrThrow("MaPhim")),
                    title = c.getString(c.getColumnIndexOrThrow("TenPhim")),
                    genre = c.getString(c.getColumnIndexOrThrow("TheLoai")) ?: "",
                    duration = c.getInt(c.getColumnIndexOrThrow("ThoiLuong")),
                    releaseDate = c.getString(c.getColumnIndexOrThrow("NgayKhoiChieu")) ?: "",
                    image = c.getString(c.getColumnIndexOrThrow("HinhAnh")) ?: "",
                    director = c.getString(c.getColumnIndexOrThrow("DaoDien")) ?: "",
                    actors = c.getString(c.getColumnIndexOrThrow("DienVien")) ?: "",
                    description = c.getString(c.getColumnIndexOrThrow("MoTa")) ?: ""
                )) 
            } while (c.moveToNext()) 
        }
        c.close(); return list
    }

    fun addMovie(m: Movie): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("MaPhim", m.id); put("TenPhim", m.title); put("TheLoai", m.genre); put("ThoiLuong", m.duration); put("NgayKhoiChieu", m.releaseDate); put("DaoDien", m.director); put("DienVien", m.actors); put("MoTa", m.description); put("HinhAnh", m.image) }
        return db.insert("Phim", null, cv) != -1L
    }

    fun updateMovie(m: Movie): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("TenPhim", m.title); put("TheLoai", m.genre); put("ThoiLuong", m.duration); put("NgayKhoiChieu", m.releaseDate); put("DaoDien", m.director); put("DienVien", m.actors); put("MoTa", m.description); put("HinhAnh", m.image) }
        return db.update("Phim", cv, "MaPhim=?", arrayOf(m.id)) > 0
    }

    fun deleteMovie(id: String): Pair<Boolean, String> {
        val db = this.writableDatabase
        val c = db.rawQuery("SELECT * FROM SuatChieu WHERE MaPhim=?", arrayOf(id))
        if (c.count > 0) { c.close(); return false to "Không thể xóa vì còn suất chiếu" }
        c.close(); return (db.delete("Phim", "MaPhim=?", arrayOf(id)) > 0) to "Đã xóa"
    }

    fun getAvailableVouchers(): List<Pair<String, String>> {
        val list = mutableListOf<Pair<String, String>>()
        val db = this.readableDatabase
        val c = db.rawQuery("SELECT MaVoucher, NoiDung FROM Voucher WHERE TrangThai = 'Chưa dùng'", null)
        if (c.moveToFirst()) { do { list.add(c.getString(0) to c.getString(1)) } while (c.moveToNext()) }
        c.close(); return list
    }

    fun getOccupiedSeatsByShowtime(stId: String): List<String> {
        val list = mutableListOf<String>()
        val db = this.readableDatabase
        val c = db.rawQuery("SELECT MaGhe FROM Ve WHERE MaSuatChieu = ? AND TrangThai != 'Đã hủy'", arrayOf(stId))
        if (c.moveToFirst()) { do { list.add(c.getString(0)) } while (c.moveToNext()) }
        c.close(); return list
    }

    fun bookTickets(uId: String, stId: String, sIds: List<String>, t: Double, p: String? = null): Boolean {
        val db = this.writableDatabase
        db.beginTransaction()
        try {
            val mHD = "HD" + System.currentTimeMillis()
            db.insert("HoaDon", null, ContentValues().apply { put("MaHD", mHD); put("IdTaiKhoan", uId); put("TongTien", t); put("GhiChu", if (p != null) "Mã KM: $p" else ""); put("TrangThai", "Đã thanh toán") })
            for (sid in sIds) {
                val mV = "VE" + System.currentTimeMillis() + sid
                db.insert("Ve", null, ContentValues().apply { put("MaVe", mV); put("MaSuatChieu", stId); put("MaGhe", sid); put("IdTaiKhoan", uId); put("TrangThai", "Đã đặt") })
                db.insert("ChiTietHoaDon", null, ContentValues().apply { put("MaHD", mHD); put("MaVe", mV) })
            }
            db.execSQL("UPDATE TaiKhoan SET DiemThuong = DiemThuong + ? WHERE Id = ?", arrayOf((sIds.size * 10).toString(), uId))
            db.setTransactionSuccessful(); return true
        } catch (e: Exception) { return false } finally { db.endTransaction() }
    }

    fun getAccountById(id: String): Account? {
        val db = this.readableDatabase
        val c = db.rawQuery("SELECT * FROM TaiKhoan WHERE Id = ?", arrayOf(id))
        var acc: Account? = null
        if (c.moveToFirst()) acc = getAccountFromCursor(c)
        c.close(); return acc
    }

    fun updateProfile(id: String, n: String, e: String, ph: String, s: String, d: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("Name", n); put("Email", e); put("Phone", ph); put("Sex", s); put("Dob", d) }
        return db.update("TaiKhoan", cv, "Id=?", arrayOf(id)) > 0
    }

    fun changePassword(id: String, pass: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("Password", pass) }
        return db.update("TaiKhoan", cv, "Id=?", arrayOf(id)) > 0
    }

    fun getTicketsByUserId(uId: String): List<Ticket> {
        val list = mutableListOf<Ticket>()
        val db = this.readableDatabase
        val q = "SELECT h.MaHD, p.TenPhim, s.GioChieu, GROUP_CONCAT(g.TenGhe, ', ') as Seats, tk.Name, h.TrangThai, h.NgayLap, p.HinhAnh, s.MaPhong, h.TongTien FROM HoaDon h INNER JOIN ChiTietHoaDon ct ON h.MaHD = ct.MaHD INNER JOIN Ve v ON ct.MaVe = v.MaVe INNER JOIN SuatChieu s ON v.MaSuatChieu = s.MaSuatChieu INNER JOIN Phim p ON s.MaPhim = p.MaPhim INNER JOIN Ghe g ON v.MaGhe = g.MaGhe INNER JOIN TaiKhoan tk ON h.IdTaiKhoan = tk.Id WHERE h.IdTaiKhoan = ? GROUP BY h.MaHD ORDER BY h.NgayLap DESC"
        val c = db.rawQuery(q, arrayOf(uId))
        if (c.moveToFirst()) { 
            do { 
                list.add(Ticket(
                    id = c.getString(c.getColumnIndexOrThrow("MaHD")),
                    movieName = c.getString(c.getColumnIndexOrThrow("TenPhim")),
                    showtime = c.getString(c.getColumnIndexOrThrow("GioChieu")),
                    seatName = c.getString(c.getColumnIndexOrThrow("Seats")),
                    customerName = c.getString(c.getColumnIndexOrThrow("Name")),
                    status = c.getString(c.getColumnIndexOrThrow("TrangThai")),
                    bookingTime = c.getString(c.getColumnIndexOrThrow("NgayLap")),
                    movieImage = c.getString(c.getColumnIndexOrThrow("HinhAnh")),
                    roomName = c.getString(c.getColumnIndexOrThrow("MaPhong")),
                    totalAmount = c.getDouble(c.getColumnIndexOrThrow("TongTien"))
                )) 
            } while (c.moveToNext()) 
        }
        c.close(); return list
    }

    fun getAllAccounts(): List<Account> {
        val list = mutableListOf<Account>()
        val db = this.readableDatabase
        val c = db.rawQuery("SELECT * FROM TaiKhoan", null)
        if (c.moveToFirst()) { do { list.add(getAccountFromCursor(c)) } while (c.moveToNext()) }
        c.close(); return list
    }

    fun updateAccountAdmin(acc: Account): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("Name", acc.name); put("Email", acc.email); put("Phone", acc.phone); put("Role", acc.role); put("TrangThai", acc.trangThai) }
        return db.update("TaiKhoan", cv, "Id=?", arrayOf(acc.id)) > 0
    }

    fun deleteAccount(id: String): Pair<Boolean, String> {
        val db = this.writableDatabase
        val c = db.rawQuery("SELECT * FROM Ve WHERE IdTaiKhoan=?", arrayOf(id))
        if (c.count > 0) { c.close(); return false to "Không thể xóa vì tài khoản đã có lịch sử đặt vé" }
        c.close(); return (db.delete("TaiKhoan", "Id=?", arrayOf(id)) > 0) to "Xóa thành công"
    }

    fun getAllCustomers(): List<Account> {
        val list = mutableListOf<Account>()
        val db = this.readableDatabase
        val c = db.rawQuery("SELECT * FROM TaiKhoan WHERE Role='user'", null)
        if (c.moveToFirst()) { do { list.add(getAccountFromCursor(c)) } while (c.moveToNext()) }
        c.close(); return list
    }

    fun getAllShowtimes(): List<Showtime> {
        val list = mutableListOf<Showtime>()
        val db = this.readableDatabase
        val q = "SELECT s.*, p.TenPhim FROM SuatChieu s LEFT JOIN Phim p ON s.MaPhim = p.MaPhim"
        val c = db.rawQuery(q, null)
        if (c.moveToFirst()) {
            do {
                val dt = c.getString(c.getColumnIndexOrThrow("GioChieu")) ?: "2026-01-01 00:00:00"
                val pts = dt.split(" ")
                list.add(Showtime(
                    id = c.getString(c.getColumnIndexOrThrow("MaSuatChieu")),
                    movieId = c.getString(c.getColumnIndexOrThrow("MaPhim")),
                    movieName = c.getString(c.getColumnIndexOrThrow("TenPhim")) ?: "Phim ẩn",
                    roomId = c.getString(c.getColumnIndexOrThrow("MaPhong")),
                    date = if (pts.isNotEmpty()) pts[0] else "",
                    time = if (pts.size > 1) pts[1] else "",
                    price = c.getDouble(c.getColumnIndexOrThrow("GiaVe")),
                    status = c.getString(c.getColumnIndexOrThrow("TrangThai")) ?: "Đang chiếu"
                ))
            } while (c.moveToNext())
        }
        c.close(); return list
    }

    fun addShowtime(st: Showtime): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("MaSuatChieu", st.id); put("MaPhim", st.movieId); put("MaPhong", st.roomId); put("GioChieu", "${st.date} ${st.time}"); put("GiaVe", st.price); put("TrangThai", st.status) }
        return db.insert("SuatChieu", null, cv) != -1L
    }

    fun updateShowtime(st: Showtime): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("MaPhim", st.movieId); put("MaPhong", st.roomId); put("GioChieu", "${st.date} ${st.time}"); put("GiaVe", st.price) }
        return db.update("SuatChieu", cv, "MaSuatChieu=?", arrayOf(st.id)) > 0
    }

    fun deleteShowtime(id: String): Pair<Boolean, String> {
        val db = this.writableDatabase
        val c = db.rawQuery("SELECT * FROM Ve WHERE MaSuatChieu=?", arrayOf(id))
        if (c.count > 0) { c.close(); return false to "Không thể xóa vì đã có khách đặt vé" }
        c.close(); return (db.delete("SuatChieu", "MaSuatChieu=?", arrayOf(id)) > 0) to "Đã xóa"
    }

    fun getAllInvoices(): List<Invoice> {
        val list = mutableListOf<Invoice>()
        val db = this.readableDatabase
        val q = "SELECT h.*, tk.Name FROM HoaDon h LEFT JOIN TaiKhoan tk ON h.IdTaiKhoan = tk.Id ORDER BY h.NgayLap DESC"
        val c = db.rawQuery(q, null)
        if (c.moveToFirst()) { 
            do { 
                list.add(Invoice(
                    id = c.getString(c.getColumnIndexOrThrow("MaHD")),
                    customerName = c.getString(c.getColumnIndexOrThrow("Name")) ?: "Khách vãng lai",
                    date = c.getString(c.getColumnIndexOrThrow("NgayLap")) ?: "",
                    totalAmount = c.getDouble(c.getColumnIndexOrThrow("TongTien")),
                    status = c.getString(c.getColumnIndexOrThrow("TrangThai")) ?: "Đã thanh toán"
                )) 
            } while (c.moveToNext()) 
        }
        c.close(); return list
    }

    fun updateInvoiceStatus(id: String, s: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("TrangThai", s) }
        return db.update("HoaDon", cv, "MaHD=?", arrayOf(id)) > 0
    }

    fun deleteInvoice(id: String): Boolean {
        val db = this.writableDatabase
        db.delete("ChiTietHoaDon", "MaHD=?", arrayOf(id))
        return db.delete("HoaDon", "MaHD=?", arrayOf(id)) > 0
    }

    fun getAllTickets(): List<Ticket> {
        val list = mutableListOf<Ticket>()
        val db = this.readableDatabase
        val q = "SELECT v.*, p.TenPhim, s.GioChieu, g.TenGhe, tk.Name FROM Ve v INNER JOIN SuatChieu s ON v.MaSuatChieu = s.MaSuatChieu INNER JOIN Phim p ON s.MaPhim = p.MaPhim INNER JOIN Ghe g ON v.MaGhe = g.MaGhe INNER JOIN TaiKhoan tk ON v.IdTaiKhoan = tk.Id ORDER BY v.ThoiGianDat DESC"
        val c = db.rawQuery(q, null)
        if (c.moveToFirst()) { 
            do { 
                list.add(Ticket(
                    id = c.getString(c.getColumnIndexOrThrow("MaVe")),
                    movieName = c.getString(c.getColumnIndexOrThrow("TenPhim")) ?: "Phim ẩn",
                    showtime = c.getString(c.getColumnIndexOrThrow("GioChieu")) ?: "",
                    seatName = c.getString(c.getColumnIndexOrThrow("TenGhe")) ?: "",
                    customerName = c.getString(c.getColumnIndexOrThrow("Name")) ?: "Khách",
                    status = c.getString(c.getColumnIndexOrThrow("TrangThai")) ?: "Đã đặt",
                    bookingTime = c.getString(c.getColumnIndexOrThrow("ThoiGianDat")) ?: ""
                )) 
            } while (c.moveToNext()) 
        }
        c.close(); return list
    }

    fun updateTicketStatus(id: String, s: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("TrangThai", s) }
        return db.update("Ve", cv, "MaVe=?", arrayOf(id)) > 0
    }

    fun deleteTicket(id: String): Boolean {
        val db = this.writableDatabase
        db.delete("ChiTietHoaDon", "MaVe=?", arrayOf(id))
        return db.delete("Ve", "MaVe=?", arrayOf(id)) > 0
    }

    fun getAccountByEmail(email: String): Account? {
        val db = this.readableDatabase
        val c = db.rawQuery("SELECT * FROM TaiKhoan WHERE Email = ?", arrayOf(email))
        var acc: Account? = null
        if (c.moveToFirst()) acc = getAccountFromCursor(c)
        c.close(); return acc
    }

    fun updatePasswordByEmail(email: String, pass: String): Boolean {
        val db = this.writableDatabase
        val cv = ContentValues().apply { put("Password", pass) }
        return db.update("TaiKhoan", cv, "Email=?", arrayOf(email)) > 0
    }

    // --- AI MODULE INTEGRATION METHODS ---

    fun searchMovies(query: String): List<Movie> {
        val list = mutableListOf<Movie>()
        val db = this.readableDatabase
        val q = "SELECT * FROM Phim WHERE TenPhim LIKE ? OR TheLoai LIKE ?"
        val c = db.rawQuery(q, arrayOf("%$query%", "%$query%"))
        if (c.moveToFirst()) {
            do {
                list.add(Movie(
                    id = c.getString(c.getColumnIndexOrThrow("MaPhim")),
                    title = c.getString(c.getColumnIndexOrThrow("TenPhim")),
                    genre = c.getString(c.getColumnIndexOrThrow("TheLoai")) ?: "",
                    duration = c.getInt(c.getColumnIndexOrThrow("ThoiLuong")),
                    releaseDate = c.getString(c.getColumnIndexOrThrow("NgayKhoiChieu")) ?: "",
                    image = c.getString(c.getColumnIndexOrThrow("HinhAnh")) ?: "",
                    director = c.getString(c.getColumnIndexOrThrow("DaoDien")) ?: "",
                    actors = c.getString(c.getColumnIndexOrThrow("DienVien")) ?: "",
                    description = c.getString(c.getColumnIndexOrThrow("MoTa")) ?: ""
                ))
            } while (c.moveToNext())
        }
        c.close()
        return list
    }

    fun getMoviesByMaxPrice(maxPrice: Double): List<Movie> {
        val list = mutableListOf<Movie>()
        val db = this.readableDatabase
        val q = "SELECT DISTINCT p.* FROM Phim p INNER JOIN SuatChieu s ON p.MaPhim = s.MaPhim WHERE s.GiaVe <= ?"
        val c = db.rawQuery(q, arrayOf(maxPrice.toString()))
        if (c.moveToFirst()) {
            do {
                list.add(Movie(
                    id = c.getString(c.getColumnIndexOrThrow("MaPhim")),
                    title = c.getString(c.getColumnIndexOrThrow("TenPhim")),
                    genre = c.getString(c.getColumnIndexOrThrow("TheLoai")) ?: "",
                    duration = c.getInt(c.getColumnIndexOrThrow("ThoiLuong")),
                    releaseDate = c.getString(c.getColumnIndexOrThrow("NgayKhoiChieu")) ?: "",
                    image = c.getString(c.getColumnIndexOrThrow("HinhAnh")) ?: "",
                    director = c.getString(c.getColumnIndexOrThrow("DaoDien")) ?: "",
                    actors = c.getString(c.getColumnIndexOrThrow("DienVien")) ?: "",
                    description = c.getString(c.getColumnIndexOrThrow("MoTa")) ?: ""
                ))
            } while (c.moveToNext())
        }
        c.close()
        return list
    }
}
