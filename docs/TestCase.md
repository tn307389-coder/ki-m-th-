# Test Case — PawCafé

Tổng: **35** test case tự động (21 API + 8 Auth + 6 UI). Tất cả đang **PASS** (Selenium cần bật `-Dselenium.enabled=true` và app đang chạy).

Quy ước:
- **Loại**: `Happy` (luồng đúng), `Negative` (lỗi), `Boundary` (biên).
- **Ưu tiên**: P1 (smoke/quan trọng), P2 (chức năng), P3 (bổ trợ).
- **Tự động**: lớp#method trong `Backend/src/test/java`.

## A. API — Thú cưng & Thực đơn

| ID | Module | Tên test case | Tiền điều kiện | Bước / Dữ liệu | Kết quả mong đợi | Loại | P | Tự động | TT |
|---|---|---|---|---|---|---|---|---|---|
| TC-API-01 | Pets | Lấy danh sách thú cưng | DB seed | `GET /api/pets` | 200; ≥ 4 phần tử; có `name`, `species` | Happy | P1 | `ApiControllerTest#getPets_returnsSeededPets` | PASS |
| TC-API-02 | Pets | Chỉ trả thú cưng có thể nhận nuôi | DB seed | `GET /api/pets/adoptable` | 200; mọi phần tử `availableForAdoption=true` | Happy | P2 | `ApiControllerTest#adoptablePets_onlyReturnAvailableOnes` | PASS |
| TC-API-03 | Pets | CRUD thú cưng trọn vòng đời | DB sạch | `POST /api/pets` (AutoPet) → `PUT /{id}` (AutoPet Updated, Chó) → `DELETE /{id}` → `GET /api/pets` | 200 ở mỗi bước; danh sách có rồi không còn bản ghi | Happy | P1 | `ApiControllerTest#petCrud_fullLifecycle` | PASS |
| TC-API-04 | Menu | Menu công khai chỉ món còn bán, `/menu/all` trả tất cả | DB có món `available=false` | `GET /api/menu` và `GET /api/menu/all` | Công khai không có món ngừng bán; all có | Happy | P2 | `ApiControllerTest#menu_onlyAvailableOnPublicEndpoint_butAllOnAdminEndpoint` | PASS |
| TC-API-05 | Menu | CRUD món trọn vòng đời | DB sạch | `POST /api/menu` (AutoDrink) → `PUT /{id}` (giá 50000) → `DELETE` → `GET /api/menu/all` | 200; tên/giá cập nhật; xóa xong không còn | Happy | P2 | `ApiControllerTest#menuCrud_fullLifecycle` | PASS |

## B. API — Khung giờ & Đặt chỗ

| ID | Module | Tên test case | Tiền điều kiện | Bước / Dữ liệu | Kết quả mong đợi | Loại | P | Tự động | TT |
|---|---|---|---|---|---|---|---|---|---|
| TC-API-06 | Slots | Trả đúng 5 khung, sức chứa 20 | Ngày tương lai, chưa có booking | `GET /api/slots?date=<future>` | 200; 5 phần tử; mỗi khung `capacity=20`, `reserved=0`, `available=20` | Boundary | P1 | `ApiControllerTest#slots_returnsFiveSlotsWithCapacity20` | PASS |
| TC-API-07 | Slots | Ngày sai định dạng | — | `GET /api/slots?date=2026-13-99` | 400; có `message` | Negative | P2 | `ApiControllerTest#slots_invalidDate_returns400` | PASS |
| TC-API-08 | Slots | `reserved/available` phản ánh booking | Có booking 3 khách khung 14:00–16:00 | `GET /api/slots?date=<same>` | Khung đó `reserved=3`, `available=17` | Happy | P2 | `ApiControllerTest#slots_reservedReflectsBookings` | PASS |
| TC-API-09 | Booking | Đặt chỗ hợp lệ, tính tiền, trạng thái | Ngày tương lai, khung hợp lệ | `POST /api/bookings` 2 khách | 200; có `id`; `status=CONFIRMED`; `total=158000` | Happy | P1 | `ApiControllerTest#createBooking_valid_computesPriceAndStatus` | PASS |
| TC-API-10 | Booking | Ngày trong quá khứ | — | `POST /api/bookings` `visitDate` hôm qua | 400; `message="Ngày đặt không hợp lệ"` | Negative | P2 | `ApiControllerTest#createBooking_pastDate_returns400` | PASS |
| TC-API-11 | Booking | Số khách ngoài 1–8 | — | `POST` với `guests=0` và `guests=9` | 400 cả hai | Boundary | P2 | `ApiControllerTest#createBooking_guestCountOutOfRange_returns400` | PASS |
| TC-API-12 | Booking | Khung giờ không hợp lệ | — | `POST` slot `"07:00 - 08:00"` | 400; `message="Khung giờ không hợp lệ"` | Negative | P2 | `ApiControllerTest#createBooking_invalidSlot_returns400` | PASS |
| TC-API-13 | Booking | Vượt sức chứa 20 | Đã đặt 19 khách/khung | `POST` thêm 2 khách | 409; `message="Khung giờ đã hết chỗ"` | Boundary | P1 | `ApiControllerTest#createBooking_overCapacity_returns409` | PASS |
| TC-API-14 | Booking | Hủy khi còn > 2 giờ | Booking ngày mai | `PATCH /api/bookings/{id}/cancel` | 200; `status=CANCELLED` | Happy | P1 | `ApiControllerTest#cancelBooking_farEnoughInFuture_succeeds` | PASS |
| TC-API-15 | Booking | Hủy hai lần | Booking đã CANCELLED | `PATCH .../cancel` lần 2 | 409; `message="Đặt chỗ đã được hủy"` | Negative | P2 | `ApiControllerTest#cancelBooking_twice_returns409` | PASS |
| TC-API-16 | Booking | Hủy id không tồn tại | — | `PATCH /api/bookings/999999/cancel` | 404 | Negative | P2 | `ApiControllerTest#cancelBooking_notFound_returns404` | PASS |
| TC-API-17 | Booking | Check-in rồi check-out | Booking CONFIRMED | `PATCH .../checkin` → `PATCH .../checkout` | 200; lần lượt `CHECKED_IN`, `COMPLETED` | Happy | P2 | `ApiControllerTest#checkinThenCheckout_updatesStatus` | PASS |

## C. API — Nhận nuôi & Dashboard

| ID | Module | Tên test case | Tiền điều kiện | Bước / Dữ liệu | Kết quả mong đợi | Loại | P | Tự động | TT |
|---|---|---|---|---|---|---|---|---|---|
| TC-API-18 | Adoption | Tạo & duyệt hồ sơ → thú cưng ngừng nhận nuôi | Có pet đang nhận nuôi | `POST /api/adoptions` → `PATCH /{id}/status?value=APPROVED` → `GET /api/pets` | 200; `status=APPROVED`; pet `availableForAdoption=false` | Happy | P1 | `ApiControllerTest#createAndApproveAdoption_marksPetUnavailable` | PASS |
| TC-API-19 | Adoption | Hồ sơ cho pet không tồn tại | — | `POST /api/adoptions` `petId=999999` | 404; `message="Không tìm thấy thú cưng"` | Negative | P2 | `ApiControllerTest#createAdoption_unknownPet_returns404` | PASS |
| TC-API-20 | Adoption | Cập nhật trạng thái không hợp lệ | Có hồ sơ | `PATCH .../status?value=FOO` | 400 | Negative | P2 | `ApiControllerTest#updateAdoption_invalidStatus_returns400` | PASS |
| TC-API-21 | Dashboard | Doanh thu chỉ tính booking chưa hủy | Có booking CONFIRMED & CANCELLED | `GET /api/dashboard` | 200; các trường số; `revenue=2*79000` | Happy | P1 | `ApiControllerTest#dashboard_revenueCountsConfirmedBookingsOnly` | PASS |

## D. Auth API

| ID | Module | Tên test case | Tiền điều kiện | Bước / Dữ liệu | Kết quả mong đợi | Loại | P | Tự động | TT |
|---|---|---|---|---|---|---|---|---|---|
| TC-AUTH-01 | Auth | Đăng ký user mới trả session | Username chưa tồn tại | `POST /api/auth/register` | 200; có `token`, `username`, `role=USER` | Happy | P1 | `AuthControllerTest#register_newUser_returnsSession` | PASS |
| TC-AUTH-02 | Auth | Đăng ký trùng username | Đã có user | `POST` cùng username | 409; `message="Tên đăng nhập đã tồn tại"` | Negative | P2 | `AuthControllerTest#register_duplicateUsername_returns409` | PASS |
| TC-AUTH-03 | Auth | Mật khẩu ngắn | — | `POST` password `"123"` | 400; `message="Mật khẩu phải có ít nhất 6 ký tự"` | Boundary | P2 | `AuthControllerTest#register_shortPassword_returns400` | PASS |
| TC-AUTH-04 | Auth | Username rỗng | — | `POST` username `"   "` | 400; `message="Tên đăng nhập không được để trống"` | Negative | P2 | `AuthControllerTest#register_blankUsername_returns400` | PASS |
| TC-AUTH-05 | Auth | Đăng nhập admin seed | `admin/admin123` | `POST /api/auth/login` | 200; `role=ADMIN` | Happy | P1 | `AuthControllerTest#login_seededAdmin_succeeds` | PASS |
| TC-AUTH-06 | Auth | Sai mật khẩu | User tồn tại | `POST` sai mật khẩu | 401; `message="Sai tên đăng nhập hoặc mật khẩu"` | Negative | P2 | `AuthControllerTest#login_wrongPassword_returns401` | PASS |
| TC-AUTH-07 | Auth | User không tồn tại | — | `POST` username lạ | 401 | Negative | P2 | `AuthControllerTest#login_unknownUser_returns401` | PASS |
| TC-AUTH-08 | Auth | Đăng ký rồi đăng nhập | — | `register` → `login` cùng tài khoản | 200 cả hai; cùng `username`, `role` | Happy | P1 | `AuthControllerTest#registerThenLogin_succeeds` | PASS |

## E. UI — Selenium (Chrome headless, POM)

| ID | Module | Tên test case | Tiền điều kiện | Bước / Dữ liệu | Kết quả mong đợi | Loại | P | Tự động | TT |
|---|---|---|---|---|---|---|---|---|---|
| TC-UI-01 | Auth UI | Đăng ký user mới, header hiện tên | App chạy | Mở trang → click `Đăng ký` → nhập user `ui_<ts>` / `secret123` / xác nhận → Gửi | Header hiện chip `Xin chào, <user>` | Happy | P1 | `AuthUiTest#registerNewUser_headerShowsUsername` | PASS |
| TC-UI-02 | Auth UI | Đăng nhập admin, thấy mục Quản lý | Seed admin | Mở trang → `Đăng nhập` → `admin/admin123` | Chip admin; link `Quản lý` hiển thị | Happy | P1 | `AuthUiTest#loginSeededAdmin_showsAdminEntry` | PASS |
| TC-UI-03 | Auth UI | Sai mật khẩu hiện lỗi | — | `Đăng nhập` → `admin/wrong-pass` | Modal hiện `.auth-error` chứa "Sai tên đăng nhập" | Negative | P2 | `AuthUiTest#loginWrongPassword_showsError` | PASS |
| TC-UI-04 | Auth UI | Đăng xuất ẩn chip tài khoản | Đã đăng nhập admin | Click `Đăng xuất` | Chip tài khoản biến mất; hiện lại `Đăng nhập`/`Đăng ký` | Happy | P2 | `AuthUiTest#logout_hidesAccountChip` | PASS |
| TC-UI-05 | Admin UI | CRUD thú cưng qua giao diện | Đăng nhập admin | Vào `Quản lý` → tab `Thú cưng` → Thêm → Sửa → Xóa `AutoPet<ts>` | Card xuất hiện, đổi tên, rồi biến mất | Happy | P1 | `AdminCrudUiTest#petCrud_viaAdminUi` | PASS |
| TC-UI-06 | Admin UI | CRUD món qua giao diện | Đăng nhập admin | Vào `Quản lý` → tab `Thực đơn` → Thêm → Sửa giá → Xóa `AutoDrink<ts>` | Dòng xuất hiện, cập nhật, rồi biến mất | Happy | P1 | `AdminCrudUiTest#menuCrud_viaAdminUi` | PASS |

## F. Cách chạy

```powershell
# API + Auth (Selenium tự skip)
mvn -f Backend/pom.xml test

# Chỉ smoke
mvn -f Backend/pom.xml test -Dgroups=smoke

# UI (cần backend 8080 + frontend 5173 đang chạy)
mvn -f Backend/pom.xml test -Dselenium.enabled=true -Dtest=AuthUiTest,AdminCrudUiTest
```

Báo cáo: `Backend/target/surefire-reports/` và `Backend/target/extent-report/ExtentReport.html`.
