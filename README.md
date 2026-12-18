# Movie-ticket — Ứng dụng Đặt vé Xem phim trên Android

> **Bài tập lớn học phần:** Phát triển ứng dụng trên thiết bị di động  
> **Trường:** Trường Đại học Công nghiệp Hà Nội (HaUI) – Trường Công nghệ Thông tin  
> **Lớp:** `20261IT6029004` — **Khóa:** `K18` — **Nhóm:** `402`  
> **Giảng viên hướng dẫn:** Lê Nguyên Khôi  

---

## 1. Giới thiệu tổng quan

**Movie-ticket (`QuanLyRapChieuPhim`)** là ứng dụng đặt vé và quản lý rạp chiếu phim chạy cục bộ trên nền tảng **Android (Kotlin)**, tích hợp trọn vẹn **14 chức năng (`UC01` – `UC14`)** chia làm hai phân hệ độc lập trên cùng một ứng dụng:

- **Phân hệ Khách hàng:** hỗ trợ cả chế độ khách vãng lai (duyệt phim, tìm kiếm/lọc theo thể loại, xem chi tiết phim) lẫn thành viên đã đăng nhập (chọn suất chiếu, chọn ghế trên sơ đồ có cử chỉ thu phóng *Pinch-to-Zoom*, áp dụng mã ưu đãi, thanh toán mô phỏng qua mã QR, quản lý vé điện tử/lịch sử giao dịch và hồ sơ cá nhân tích điểm).
- **Phân hệ Quản trị viên:** cung cấp bảng điều khiển thống kê tổng quan cùng 6 chức năng quản trị có **phân quyền động theo vai trò (RBAC)**: Quản lý phim, Suất chiếu, Tài khoản, Khách hàng, Vé và Hóa đơn.

---

## 2. Thành viên thực hiện (Nhóm 402)

| STT | Họ và tên | Mã sinh viên | Vai trò & Phân hệ phụ trách |
| :---: | :--- | :---: | :--- |
| 1 | **Giàng Seo Chính** *(Nhóm trưởng)* | `2023602847` | Điều phối, thiết kế CSDL 9 bảng, Xác thực tài khoản (`UC01`), tổng hợp báo cáo |
| 2 | **Nguyễn Công Tuấn** | `2023602166` | Giao diện khách hàng: Trang chủ, Tìm kiếm & lọc phim (`UC02`), Chi tiết (`UC03`), Lịch chiếu (`UC04`) |
| 3 | **Phùng Sơn Đông** | `2023602791` | Nghiệp vụ đặt vé: Sơ đồ ghế thu phóng, Ưu đãi & thanh toán QR mô phỏng (`UC05`), Vé & lịch sử (`UC06`) |
| 4 | **Cà Văn Nam** | `2023602570` | Quản lý hồ sơ cá nhân (`UC07`), Thẻ thành viên QR, Cài đặt, Hỗ trợ & Báo cáo làm việc nhóm |
| 5 | **Nguyễn Ninh Khánh** | `2023602780` | Phân hệ Quản trị viên (`UC08` – `UC14`, đặc tả `UC10`) và Kiểm thử 25 kịch bản |

---

## 3. Công nghệ & Môi trường phát triển

| Thành phần | Công nghệ / Thông số |
| :--- | :--- |
| **Ngôn ngữ & JVM** | Kotlin `2.0.21`, Java `11`, KSP `2.0.21-1.0.27` |
| **Android SDK & Build** | `minSdk 24` (Android 7.0) → `compileSdk / targetSdk 35` (Android 15), AGP `8.7.3`, Gradle `9.3.1` |
| **Giao diện (UI/UX)** | Material Design 3 (`1.12.0`), ViewBinding, ConstraintLayout, ViewPager2, RecyclerView (`ListAdapter + DiffUtil`) |
| **Cơ sở dữ liệu** | SQLite cục bộ (`DatabaseHelper` v13 – 9 bảng chuẩn hóa) + khung mở rộng Room `2.6.1` & MVVM |
| **Bất đồng bộ** | Kotlin Coroutines (`1.9.0`), Lifecycle ViewModel / LiveData (`2.8.7`) |
| **Hình ảnh & Mã QR** | Glide `4.16.0`, ZXing Android Embedded `4.3.0` & ZXing Core `3.5.3` |

---

## 4. Danh mục 14 chức năng chính

### Phân hệ Dùng chung & Khách hàng (`UC01` – `UC07`)
- **`UC01` – Xác thực tài khoản:** Đăng nhập bằng Username/Email, kiểm tra trạng thái tài khoản (`Đang hoạt động` / `Khóa`), đăng ký tài khoản mới, quên mật khẩu 2 bước và điều hướng tự động theo vai trò.
- **`UC02` – Tìm kiếm và lọc phim:** Tìm kiếm thời gian thực theo tên/thể loại kết hợp bộ lọc `ChipGroup`.
- **`UC03` – Xem chi tiết phim:** Hiển thị áp phích, đạo diễn, danh sách diễn viên và mô tả nội dung.
- **`UC04` – Lựa chọn suất chiếu và ghế ngồi:** Chọn ngày chiếu, khung giờ chiếu và chọn ghế trên sơ đồ 8 cột hỗ trợ thu phóng 2 ngón tay (`0.5x – 2.0x`).
- **`UC05` – Áp dụng ưu đãi và thanh toán đặt vé:** Chọn/nhập mã khuyến mãi (`BETA20`, `CINEMA10`), sinh mã QR thanh toán mô phỏng (`512×512px`) và lưu giao dịch nguyên tử (`HoaDon`, `Ve`, `ChiTietHoaDon`, `+10` điểm thưởng/vé).
- **`UC06` – Vé điện tử và lịch sử giao dịch:** Tra cứu vé đã đặt kèm mã QR check-in (`500×500px`) và danh sách ghế gom theo hóa đơn.
- **`UC07` – Quản lý hồ sơ cá nhân:** Xem điểm thưởng, hạng thành viên (`BẠC` / `VÀNG` / `KIM CƯƠNG`), mã QR thẻ thành viên, chỉnh sửa hồ sơ, đổi mật khẩu, cài đặt thông báo và hỗ trợ.

### Phân hệ Quản trị viên (`UC08` – `UC14`)
- **`UC08` – Thống kê tổng quan:** Bảng điều khiển hiển thị tổng số phim, tổng doanh thu, vé hoạt động và tổng khách hàng.
- **`UC09` – Quản lý phim:** CRUD phim, vuốt để xóa (*Swipe-to-Delete*), chọn ảnh áp phích lưu bộ nhớ trong `filesDir`, chặn xóa phim còn suất chiếu.
- **`UC10` – Quản lý suất chiếu:** Lập lịch bằng `MaterialDatePicker` & `MaterialTimePicker`, kiểm tra trùng giờ trong cùng phòng chiếu, chặn xóa suất đã có vé.
- **`UC11` – Quản lý tài khoản và phân quyền:** Gán vai trò quản trị động (RBAC) và khóa/mở khóa tài khoản.
- **`UC12` – Quản lý khách hàng:** Tra cứu khách hàng, cập nhật thông tin và điểm thưởng.
- **`UC13` – Quản lý vé:** Tra cứu đa bảng và cập nhật trạng thái vé (`Đã đặt` / `Đã thanh toán` / `Đã hủy`).
- **`UC14` – Quản lý hóa đơn:** Xem chi tiết hóa đơn và cập nhật trạng thái thanh toán.

---

## 5. Cấu trúc cơ sở dữ liệu (`QLRapChieuPhim.db`)

Cơ sở dữ liệu SQLite gồm **9 bảng** được khởi tạo sẵn **20 phim**, **3 phòng chiếu**, **40 suất chiếu**, **120 ghế**, **10 tài khoản** và **2 mã ưu đãi**:

`Phim` · `PhongChieu` · `Ghe` · `SuatChieu` · `TaiKhoan` · `Ve` *(ràng buộc `UNIQUE(MaSuatChieu, MaGhe)`)* · `HoaDon` · `ChiTietHoaDon` · `Voucher`

---

## 6. Cấu trúc thư mục dự án

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/myapplication/
│   ├── MovieApplication.kt          # Khởi tạo tài nguyên dùng chung
│   ├── database/DatabaseHelper.kt   # SQLiteOpenHelper v13 (9 bảng + dữ liệu mẫu)
│   ├── data/                        # Room AppDatabase, Entities, DAOs, Repositories
│   ├── model/                       # Account, Movie, Showtime, Ticket, Invoice
│   ├── adapter/                     # 13 RecyclerView / ViewPager2 Adapters
│   └── ui/
│       ├── activity/                # MainActivity, LoginActivity, RegisterActivity, HomeActivity, AdminActivity
│       ├── fragment/                # 18 Fragments (User & Admin)
│       ├── base/                    # ViewModelFactory
│       ├── login/                   # LoginViewModel, RegisterViewModel
│       └── movie/                   # MovieViewModel
└── res/
    ├── drawable/                    # 20 poster phim (.jpg), shapes, icons
    ├── layout/                      # XML layouts cho Activities, Fragments, Items, Dialogs
    ├── menu/                        # bottom_nav_menu.xml, admin_drawer_menu.xml
    └── values/                      # colors.xml, strings.xml, themes.xml
```

---

## 7. Hướng dẫn cài đặt và chạy thử

1. **Clone dự án:**
   ```bash
   git clone https://github.com/Mainca123/Movie-ticket.git
   ```
2. Mở thư mục dự án bằng **Android Studio** (khuyến nghị bản Ladybug/Meerkat trở lên, JDK 11, Android SDK 35).
3. Chờ Gradle đồng bộ thư viện, chọn máy ảo Android Emulator hoặc thiết bị Android (`API ≥ 24`) và nhấn **Run** (`Shift + F10`).

---

## 8. Tài khoản mẫu & Mã ưu đãi thử nghiệm (Dữ liệu tháng 12/2026)

*(Mật khẩu mặc định cho tất cả tài khoản mẫu: **`123456`** — Lịch chiếu khởi tạo từ `19/12/2026` đến `23/12/2026`, không trùng phòng/giờ)*

### 5 tài khoản Quản trị viên (5 thành viên Nhóm 402)

| ID | Tên đăng nhập | Họ và tên | Vai trò (Role) | Phạm vi sử dụng |
| :---: | :--- | :--- | :--- | :--- |
| `TK001` | `chinh_admin` | Giàng Seo Chính | `Quản lý tất cả` | Toàn quyền 7 phân hệ quản trị |
| `TK002` | `tuan_phim` | Nguyễn Công Tuấn | `Quản lý phim, Quản lý suất chiếu` | Quản lý Phim & Suất chiếu |
| `TK003` | `dong_ve` | Phùng Sơn Đông | `Quản lý vé, Quản lý hóa đơn` | Quản lý Vé & Hóa đơn |
| `TK004` | `nam_khach` | Cà Văn Nam | `Quản lý khách hàng` | Quản lý Khách hàng |
| `TK005` | `khanh_admin` | Nguyễn Ninh Khánh | `Quản lý tất cả` | Toàn quyền 7 phân hệ quản trị |

### 5 tài khoản Khách hàng mô phỏng

| ID | Tên đăng nhập | Họ và tên | Vai trò |
| :---: | :--- | :--- | :--- |
| `KH001` | `khach_huy` | Hoàng Quang Huy | `user` |
| `KH002` | `khach_hien` | Vũ Thu Hiền | `user` |
| `KH003` | `khach_tung` | Đỗ Thanh Tùng | `user` |
| `KH004` | `khach_an` | Lê Văn An | `user` |
| `KH005` | `khach_mai` | Nguyễn Thị Mai | `user` |

**Mã ưu đãi mẫu (HSD `31/12/2026`):** `BETA20` *(giảm 20%)* · `CINEMA10` *(giảm 10%)*
