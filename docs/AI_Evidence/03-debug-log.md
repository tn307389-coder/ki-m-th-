# 03 — Nhật ký gỡ lỗi (AI hỗ trợ)

Ghi lại các lỗi thật gặp phải khi đưa bộ test lên chạy xanh, kèm prompt/nhận định và cách xác minh.

---

## Lỗi 1 — Maven: `Input length = 1` với đường dẫn có tiếng Việt

**Triệu chứng**
```
[ERROR] Error while storing the mojo status: Input length = 1
```
Build dừng dù mã nguồn hợp lệ.

**Nguyên nhân**
Maven ghi file trạng thái trong `target/` và giải mã đường dẫn theo charset mặc định (không phải UTF-8) khi project nằm ở `E:\kiểm thử\...`.

**Cách sửa**
- Xoá `Backend/target` cũ.
- Đặt `MAVEN_OPTS=-Dfile.encoding=UTF-8` và `JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8`.
- Khai báo `project.build.sourceEncoding`/`reporting.outputEncoding` = UTF-8 trong `pom.xml`.

**Xác minh**: `mvn test` chạy qua giai đoạn compile.

---

## Lỗi 2 — Selenium 4.1.4: `Unable to establish websocket connection ... /devtools/browser/...`

**Triệu chứng**
Mọi Selenium test fail ngay khi tạo driver; stack nhắc `Build info: version: '4.1.4'`.

**Nguyên nhân**
Spring Boot 2.7.18 BOM ghim `selenium.version=4.1.4`, không tương thích Chrome 158 (giao thức DevTools mới).

**Cách sửa**
- Override property `<selenium.version>4.54.0</selenium.version>` trong `pom.xml`.
- Selenium 4.54 không còn phụ thuộc `httpclient5` → bỏ dependency thừa.

**Xác minh**: Chrome mở được, driver tạo thành công.

---

## Lỗi 3 — `IllegalAccessError` khi dùng TestWatcher ẩn danh

**Triệu chứng**
JUnit ném lỗi truy cập khi extension chụp ảnh chạy.

**Nguyên nhân**
Lớp anonymous không public, JUnit reflect vào method.

**Cách sửa**
Tách thành lớp `public class ScreenshotWatcher implements TestWatcher`.

---

## Lỗi 4 — Ổ C đầy: `There is not enough space on the disk`

**Triệu chứng**
Tải Selenium 4.54 thất bại; sau đó `ZipException ... zip END header not found` (jar tải dở).

**Nguyên nhân**
`C:` còn 0 GB; Maven repo mặc định `C:\Users\...\.m2` và temp cũng trên C.

**Cách sửa**
- Chuyển Maven repo sang ổ còn trống: `-Dmaven.repo.local=E:\m2repo` (copy repo cũ sang trước).
- Đặt `java.io.tmpdir=E:\mvn-tmp`, `SE_CACHE_PATH=E:\selenium-cache`.
- Xoá nhóm `org/seleniumhq/selenium` bị hỏng rồi tải lại.

**Xác minh**: dependency resolve sạch, test compile.

---

## Lỗi 5 — Session rò giữa các test UI

**Triệu chứng**
`AdminCrudUiTest.menuCrud` chạy trước đăng nhập admin; các test sau (`petCrud`, toàn bộ `AuthUiTest`) không tìm thấy link `Đăng nhập`:
```
NoSuchElementException: Unable to locate element ... 'Đăng nhập'
```
Trong khi DOM thật (profile mới) vẫn có 2 link `auth-nav-link`.

**Nguyên nhân**
Dùng chung `--user-data-dir` cố định → `localStorage['pawcafe_session']` còn từ test trước; App.vue đổi sang nhánh `.account-chip` nên ẩn link đăng nhập.

**Cách sửa**
Tạo **profile Chrome mới cho mỗi driver** dưới `java.io.tmpdir`, tên có `nanoTime + random`.

**Xác minh**: `AuthUiTest` 4/4 và `petCrud` chạy đúng.

---

## Lỗi 6 — Xóa món trên UI không làm dòng biến mất

**Triệu chứng**
`deleteMenu` bấm nút xóa, accept `confirm`, nhưng chờ 15s dòng vẫn còn:
```
waiting for ... to become invisible
```

**Nguyên nhân**
Backend `DELETE /api/menu/{id}` trả **HTTP 200 body rỗng**. Frontend `request()` gọi `r.json()` → ném lỗi parse → `action()` bắt lỗi và **không gọi `refresh()`**; dữ liệu đã xóa ở server nhưng bảng không reload.

**Cách sửa** (`AdminDashboard.vue`)
```js
if (r.status === 204) return null
const body = await r.text()
return body ? JSON.parse(body) : null
```

**Xác minh**: `AdminCrudUiTest` 2/2 PASS.

---

## Lỗi 7 — Không sinh Extent Report

**Triệu chứng**
`target/extent-report/ExtentReport.html` không tồn tại dù có `META-INF/services/...Extension`.

**Nguyên nhân**
JUnit 5 **không tự nạp** extension qua ServiceLoader trừ khi bật autodetection.

**Cách sửa**
Thêm `Backend/src/test/resources/junit-platform.properties`:
```
junit.jupiter.extensions.autodetection.enabled=true
```

**Xác minh**: `ExtentReport.html` (~59 KB) được tạo sau `mvn test`.

---

## Tổng kết xác minh cuối

| Hạng mục | Kết quả |
|---|---|
| `mvn test` | 35 run, 0 fail, 6 skipped (Selenium off) — BUILD SUCCESS |
| `mvn test -Dselenium.enabled=true` | 6/6 UI PASS — BUILD SUCCESS |
| `npm run build` | BUILD thành công (116.96 kB JS) |
| Extent report | Có |
