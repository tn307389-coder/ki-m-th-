# 05 — AI Code Review (bộ test + thay đổi Y1)

Prompt dùng: yêu cầu AI review như một senior QA/Dev, tập trung vào độ tin cậy test, bảo mật, khả năng bảo trì; nêu mức độ và cách sửa. Dưới đây là các phát hiện đã được con người xác nhận và xử lý.

## Đã sửa

| # | Mức | File | Phát hiện | Hành động |
|---|---|---|---|---|
| 1 | Cao | `AdminDashboard.vue` | `DELETE` trả 200 body rỗng nhưng frontend gọi `r.json()` → lỗi parse, không refresh | Đọc `r.text()` rồi parse có điều kiện |
| 2 | Cao | `DriverFactory.java` | `--user-data-dir` cố định gây rò session giữa test | Profile mới mỗi driver dưới `java.io.tmpdir` |
| 3 | Cao | `DriverFactory.java` | Hardcode `E:\...` không chạy được trên CI Linux | Dùng `java.io.tmpdir` (cross-platform) |
| 4 | Trung bình | `ExtentReportExtension` | Report không sinh do autodetection tắt | Thêm `junit-platform.properties` |
| 5 | Trung bình | `ScreenshotWatcher` | `TestWatcher` ẩn danh gây `IllegalAccessError` | Tách lớp public |
| 6 | Trung bình | `pom.xml` | BOM kéo Selenium 4.1.4 lỗi websocket | Override 4.54.0, bỏ `httpclient5` |

## Ghi nhận (chưa sửa — ngoài phạm vi bài)

| # | Mức | Vị trí | Vấn đề | Khuyến nghị |
|---|---|---|---|---|
| 7 | Cao (bảo mật) | `AuthController` | `token` chỉ là `UUID.randomUUID()`, không lưu/không kiểm tra; mọi endpoint `/api` không được bảo vệ | Tích hợp JWT + filter phân quyền; test 401/403 cho endpoint admin |
| 8 | Trung bình | `ApiController` | `DELETE` trả 200 body rỗng thay vì 204 | Trả `ResponseEntity.noContent()` hoặc `@ResponseStatus(NO_CONTENT)` |
| 9 | Trung bình | Page Objects | XPath theo text tiếng Việt dễ vỡ khi đổi nhãn | Thêm `data-testid`/id ổn định cho link, tab, nút |
| 10 | Trung bình | UI test | Phụ thuộc `confirm()` native của trình duyệt | Cân nhắc modal xác nhận trong app để test ổn định hơn |
| 11 | Thấp | `application-test.properties` | Dùng `create-drop` — tốt cho cô lập, nhưng che lỗi migration | Bổ sung test schema/constraint riêng nếu dùng DB thật |
| 12 | Thấp | Test UI | Tên dữ liệu theo timestamp không dọn sau test | Thêm bước cleanup qua API trong `@AfterEach` |
| 13 | Thấp | CI | E2E chạy `npm run dev` (chậm hơn preview) | Thêm `preview.proxy` rồi dùng `vite preview` |

## Điểm tốt đã xác nhận
- Test API dùng `@SpringBootTest` + `@AutoConfigureMockMvc` + `@Transactional` → cô lập dữ liệu tốt.
- Có tag `smoke` để chạy nhanh: `-Dgroups=smoke`.
- Có cả happy path và negative/boundary (400/401/404/409), sát quy tắc nghiệp vụ.
- Báo cáo kép: Surefire XML + Extent HTML.
- Test UI chỉ bật khi có cờ → `mvn test` mặc định không cần app đang chạy.

## Kết luận review
Bộ test đủ tin cậy để làm regression cho các luồng chính. Hai điểm cần ưu tiên nếu phát triển tiếp: (1) bảo vệ endpoint bằng JWT thật, (2) thêm `data-testid` để giảm phụ thuộc text khi UI đổi.
