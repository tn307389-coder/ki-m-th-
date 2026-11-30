# Test Plan — PawCafé (Assignment "Kiểm thử nâng cao cùng AI")

| Thông tin | Giá trị |
|---|---|
| Sinh viên | `<<Họ và tên>>` |
| MSSV | `<<MSSV>>` |
| Lớp | `<<Lớp>>` |
| Môn học | SD21304 — Kiểm thử nâng cao cùng AI (JAVA) |
| Đề tài | PawCafé — Quán cà phê thú cưng (Spring Boot + Vue 3) |
| Phiên bản tài liệu | 1.0 |
| Ngày | 2026-11-30 |

---

## 1. Mục tiêu

1. Xây dựng/bổ sung một ứng dụng chạy được (PawCafé) có đủ luồng nghiệp vụ để kiểm thử.
2. Thiết kế **Test Plan** và **Test Case** có truy vết yêu cầu, có sử dụng Gen AI + RAG.
3. Viết bộ kiểm thử tự động **JUnit 5** cho tầng API (MockMvc).
4. Viết bộ kiểm thử giao diện **Selenium WebDriver** theo **Page Object Model**.
5. Thiết lập **GitHub Actions CI** chạy test tự động khi push/PR.
6. Ghi lại **minh chứng sử dụng AI** (prompt, đầu ra, chỉnh sửa, đánh giá).

## 2. Phạm vi

### Trong phạm vi
- API backend: thú cưng, thực đơn, khung giờ, đặt chỗ, check-in/check-out, nhận nuôi, dashboard, đăng ký/đăng nhập.
- Giao diện: trang chủ, modal đăng nhập/đăng ký, header trạng thái tài khoản, trang quản trị CRUD thú cưng/thực đơn.
- Quy tắc nghiệp vụ: 5 khung giờ, sức chứa 20 khách/khung, 1–8 khách/lượt, vé 79.000₫/người, hủy trước ≥ 2 giờ, trạng thái nhận nuôi, doanh thu.

### Ngoài phạm vi
- Thanh toán thật, email/SMS, phân quyền theo token (JWT) đầy đủ — bản hiện tại dùng token minh hoạ, chưa bảo vệ endpoint.
- Kiểm thử hiệu năng/tải, bảo mật chuyên sâu, đa trình duyệt (chỉ Chrome), mobile native.

## 3. Hệ thống dưới kiểm thử (SUT)

| Thành phần | Công nghệ |
|---|---|
| Backend | Java 17, Spring Boot 2.7.18, Spring Web, Spring Data JPA, H2 |
| Frontend | Vue 3, Vite 6, lucide-vue-next |
| CSDL | H2 (file khi chạy thật, in-memory khi test) |
| Build | Maven 3.9.x, npm |
| Test | JUnit 5, Spring MockMvc, Selenium 4.54, ExtentReports 5.1.1 |

Luồng chính: Trình duyệt (5173) → Vue gọi `/api` → Vite proxy → Spring Boot (8080) → H2.

## 4. Môi trường kiểm thử

| Môi trường | Mô tả |
|---|---|
| Local (dev) | Windows 11, JDK 17, Maven 3.9.16, Node 18+, Chrome 158, backend 8080 + frontend 5173 |
| Test API | `@SpringBootTest` + `MockMvc`, profile `test`, H2 in-memory `jdbc:h2:mem:pawcafe-test` |
| Test UI | Chrome headless (`--headless=new`), Selenium Manager tự tải driver |
| CI | GitHub Actions `ubuntu-latest`, Temurin JDK 17, Node 20, Chrome có sẵn |

Dữ liệu test:
- `application-test.properties`: `ddl-auto=create-drop`, DB in-memory, mỗi lớp test có dữ liệu sạch.
- `DataSeeder` seed sẵn tài khoản `admin / admin123` (role `ADMIN`) và dữ liệu mẫu.
- UI test dùng profile Chrome mới cho từng test để không rò `localStorage` giữa các test.

## 5. Chiến lược kiểm thử

| Mức | Công cụ | Phạm vi | Số case |
|---|---|---|---|
| API integration | JUnit 5 + MockMvc | Controller, validation, mã lỗi HTTP, quy tắc nghiệp vụ | 21 |
| API auth | JUnit 5 + MockMvc | Đăng ký/đăng nhập, trùng tên, mật khẩu ngắn | 8 |
| UI E2E | Selenium + POM | Đăng ký, đăng nhập, đăng xuất, CRUD admin | 6 |
| **Tổng** | | | **35** |

Kỹ thuật thiết kế test case: phân vùng tương đương, giá trị biên (khách 0/1/8/9, sức chứa 20/21), bảng quyết định (trạng thái booking), kiểm thử lỗi (400/401/404/409), happy path + negative.

## 6. Tiêu chí đạt / dừng

- **Pass**: tất cả test API/auth pass; 6 test UI pass khi backend + frontend đang chạy; frontend build thành công.
- **Fail**: có test fail/error, build lỗi, hoặc report không sinh ra.
- **Exit criteria**: `mvn test` xanh (Selenium skip nếu không bật), `mvn test -Dselenium.enabled=true` xanh khi có app, CI xanh trên `main`.
- **Báo cáo**: `Backend/target/surefire-reports` + `Backend/target/extent-report/ExtentReport.html`.

## 7. Rủi ro & giảm thiểu

| Rủi ro | Mức | Giảm thiểu |
|---|---|---|
| Máy hết dung lượng ổ C khi tải dependency/driver | Cao | Dùng Maven repo/cache tạm trên ổ còn trống; `.gitignore` loại `target`, `node_modules` |
| Selenium/Chrome lệch phiên bản | Cao | Ghim Selenium 4.54, dùng Selenium Manager, Chrome headless |
| Test UI flaky do dữ liệu tồn giữa test | Trung bình | Profile Chrome mới mỗi test, tên dữ liệu có timestamp |
| Test phụ thuộc thứ tự chạy | Trung bình | Mỗi test tự chuẩn bị dữ liệu, không dùng biến static |
| Endpoint DELETE trả body rỗng | Thấp | Frontend đọc `text()` trước khi `JSON.parse` |

## 8. Lịch trình (map Y1–Y6)

| Giai đoạn | Nội dung | Kết quả |
|---|---|---|
| Y1 | Bổ sung xác thực + chuẩn hoá dự án, build chạy được | Auth API/UI, monorepo sạch |
| Y2 | Test Plan + Test Case (Gen AI + RAG) | `docs/TestPlan.md`, `docs/TestCase.md` |
| Y3 | JUnit 5 cho API | 29 test API/auth pass |
| Y4 | Selenium POM cho UI | 6 test UI pass |
| Y5 | GitHub Actions CI | `.github/workflows/ci.yml` |
| Y6 | Minh chứng AI + đóng gói | `docs/AI_Evidence/*`, file zip |

## 9. Sản phẩm bàn giao

- Source: `Backend/`, `Fontend/`.
- Tài liệu: `docs/TestPlan.md`, `docs/TestCase.md`, `docs/AI_Evidence/01..05`, `README.md`.
- CI: `.github/workflows/ci.yml`.
- Báo cáo test: `Backend/target/extent-report/ExtentReport.html`.

## 10. Truy vết yêu cầu → kiểm thử

| Yêu cầu | Test Case |
|---|---|
| Xem/CRUD thú cưng | TC-API-01, 02, 03; TC-UI-05 |
| Thực đơn công khai vs quản trị, CRUD | TC-API-04, 05; TC-UI-06 |
| Khung giờ & sức chứa | TC-API-06, 07, 08 |
| Đặt chỗ & giá vé | TC-API-09 → 13 |
| Hủy / check-in / check-out | TC-API-14 → 17 |
| Nhận nuôi | TC-API-18 → 20 |
| Dashboard/doanh thu | TC-API-21 |
| Đăng ký/đăng nhập | TC-AUTH-01 → 08; TC-UI-01 → 04 |
