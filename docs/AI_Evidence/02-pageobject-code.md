# 02 — Sinh Page Object Model (Selenium) bằng AI

## Mục tiêu
Tạo lớp Page Object cho trang chủ và trang quản trị, giữ test ngắn và dễ bảo trì.

## Nguồn RAG
- `Fontend/src/App.vue` — cấu trúc header, modal, text nút.
- `Fontend/src/AuthModal.vue` — id `auth-username`, `auth-password`, `auth-confirm`, `auth-submit`, `.auth-error`.
- `Fontend/src/AdminDashboard.vue` — tab `side-link`, form `pet-name`, `pet-breed`, `menu-name`, `menu-price`, nút `.icon-action`, `title="Chỉnh sửa"`, `title="Xóa"`.
- `Fontend/src/style.css` — class `.auth-nav-link`, `.account-chip`, `.logout-link`, `.manage-card`, `.menu-admin-name`.

## Prompt chính (rút gọn)
```
Sinh 3 lớp Java Selenium theo Page Object Model: HomePage, AdminPage, BaseSeleniumTest.
Ràng buộc:
- Dùng WebDriverWait tường minh, không Thread.sleep.
- Selector ưu tiên id/class ổn định; chỉ dùng text khi không có id.
- HomePage: open, openAuth(login|register), fillCredentials, submitAuth, isLoggedInAs, logout, openAdmin.
- AdminPage: openTab, add/edit/delete cho pet và menu.
- BaseSeleniumTest: @BeforeEach tạo driver, @AfterEach quit, chụp ảnh khi fail,
  chỉ chạy khi -Dselenium.enabled=true.
Trả về mã đầy đủ, không giải thích dài.
```

## Kết quả AI tạo
- `DriverFactory` (Chrome headless, Selenium Manager).
- `HomePage`, `AdminPage` đúng danh sách method.
- `BaseSeleniumTest` + `ScreenshotWatcher` (TestWatcher).

## Human review — chỉnh sửa quan trọng
| Vấn đề | Chỉnh sửa |
|---|---|
| AI dùng `Thread.sleep(2000)` | Thay bằng `WebDriverWait` + `ExpectedConditions` |
| AI dùng `--user-data-dir` cố định | Đổi sang **profile mới mỗi driver** (dưới `java.io.tmpdir`) để tránh rò `localStorage` giữa test |
| AI để `TestWatcher` là anonymous class | Tách thành lớp public `ScreenshotWatcher` (tránh `IllegalAccessError`) |
| AI chọn nút xóa bằng text | Dùng `(.//button[contains(@class,'icon-action')])[2]` theo đúng thứ tự trong template |
| AI hardcode `http://localhost:5173` | Cho override bằng `-Dapp.baseUrl=...` để chạy CI |
| Đường dẫn profile kiểu Windows `E:\...` | Đổi sang `java.io.tmpdir` cho cross-platform (Windows + Linux CI) |

## Ví dụ selector cuối
```java
private By authLink(String label) {
    return By.xpath("//a[contains(@class,'auth-nav-link') and normalize-space()='" + label + "']");
}
private By menuRow(String name) {
    return By.xpath("//tr[.//b[contains(@class,'menu-admin-name')][contains(normalize-space(.),'" + name + "')]]");
}
```

## Kết quả
6 test UI chạy ổn định trên Chrome headless:
`AuthUiTest` (4) + `AdminCrudUiTest` (2) — **PASS**.
