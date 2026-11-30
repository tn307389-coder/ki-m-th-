# 04 — Giải thích GitHub Actions Workflow

File: `.github/workflows/ci.yml`. Chạy khi `push`/`pull_request` vào `main`/`master` và cho phép chạy tay (`workflow_dispatch`).

## Job 1 — `backend`

Mục đích: chạy toàn bộ test API/Auth trên CI.

```yaml
defaults: { run: { working-directory: Backend } }
steps:
  - actions/checkout@v4
  - actions/setup-java@v4 (temurin 17, cache: maven)
  - mvn -B -ntp test
  - upload artifact: Surefire + Extent report     # if: always()
```

- `-B` batch mode (log gọn), `-ntp` tắt progress bar.
- Selenium tự **skip** vì `@EnabledIfSystemProperty(named="selenium.enabled", matches="true")` chỉ bật khi có `-Dselenium.enabled=true`.
- `if: always()` để vẫn lấy báo cáo khi test fail.

## Job 2 — `frontend`

Mục đích: đảm bảo frontend build production được.

```yaml
defaults: { run: { working-directory: Fontend } }
steps:
  - actions/setup-node@v4 (node 20, cache npm)
  - npm ci
  - npm run build
```

`npm ci` dùng `package-lock.json` để build lặp lại được.

## Job 3 — `e2e` (chạy sau 2 job trên)

Mục đích: dựng app thật rồi chạy Selenium.

Các bước:
1. Setup JDK 17 + Node 20.
2. `npm ci && npm run build` ở `Fontend`.
3. `mvn -B -ntp -DskipTests package` ở `Backend` → tạo `target/pawcafe-api-1.0.0.jar`.
4. Chạy backend nền: `java -jar target/pawcafe-api-1.0.0.jar &` + vòng chờ `curl http://localhost:8080/api/pets`.
5. Chạy frontend dev nền: `npm run dev -- --host 127.0.0.1 --port 5173 --strictPort &` + chờ `curl http://127.0.0.1:5173`.
   - Dùng **dev server** để Vite proxy `/api` → `8080` hoạt động (proxy của `server` không áp dụng cho `preview`).
6. `mvn -B -ntp test -Dselenium.enabled=true -Dapp.baseUrl=http://127.0.0.1:5173`.
7. Upload `surefire-reports`, `extent-report`, `selenium-screenshots` (`if: always()`).
8. Dừng server (`kill` theo PID) trong bước `if: always()`.

## Vì sao cấu hình này chạy được trên Linux

- `DriverFactory` dùng `java.io.tmpdir` cho `--user-data-dir`/`--disk-cache-dir` → không còn hardcode `E:\`.
- Chrome headless (`--headless=new`) có sẵn trên runner `ubuntu-latest`.
- Selenium Manager tự tải `chromedriver` khớp Chrome.
- Profile mới mỗi test → không phụ thuộc trạng thái giữa các job/lần chạy.

## Bảo mật & tối ưu
- Không hardcode secret; repo chỉ chứa H2 seed `admin/admin123` phục vụ demo.
- Cache Maven/npm giúp giảm thời gian các lần sau.
- E2E chỉ chạy sau khi unit/API và build frontend xanh → tiết kiệm runner.
