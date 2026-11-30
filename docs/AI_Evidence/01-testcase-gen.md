# 01 — Sinh Test Case bằng Gen AI + RAG

## Mục tiêu
Sinh bộ test case cho PawCafé từ **mã nguồn thật** (RAG trên repository) thay vì để AI "đoán" theo mô tả chung.

## Nguồn RAG (đã đưa vào ngữ cảnh)
- `README.md` — mô tả chức năng, quy tắc nghiệp vụ.
- `Backend/src/main/java/vn/pawcafe/ApiController.java` — endpoint, validation, mã lỗi.
- `Backend/src/main/java/vn/pawcafe/AuthController.java` — đăng ký/đăng nhập.
- `Backend/src/main/java/vn/pawcafe/Domain.java` — entity và ràng buộc.
- `Fontend/src/App.vue`, `AuthModal.vue`, `AdminDashboard.vue` — luồng UI và id phần tử.
- `Backend/src/test/resources/application-test.properties` — cấu hình H2 test.

## Prompt chính (rút gọn)
```
Bạn là QA engineer. Dưới đây là ApiController.java, AuthController.java, README.md.
Hãy sinh test case dạng bảng gồm: ID, module, tiền điều kiện, bước/dữ liệu,
kết quả mong đợi, loại (happy/negative/boundary), ưu tiên.
Yêu cầu:
- Bao phủ mọi endpoint và mọi nhánh lỗi (400/401/404/409).
- Kiểm tra biên: guests 0/1/8/9, sức chứa 20/21, hủy trước/ sau 2 giờ.
- Mỗi test case ánh xạ tới một JUnit method cụ thể.
- Không bịa endpoint không tồn tại; chỉ dùng những gì có trong file.
```

## Kết quả AI tạo (trước chỉnh sửa)
AI đề xuất 38 case, trong đó:
- 21 case API khớp controller (pets, menu, slots, bookings, adoptions, dashboard).
- 8 case auth (register/login, trùng tên, mật khẩu ngắn, username rỗng).
- 9 case UI.

## Human review — thay đổi đã thực hiện
| Vấn đề AI tạo | Hành động |
|---|---|
| Đề xuất test "xóa pet đang được tham chiếu bởi adoption phải 409" | **Loại** — backend hiện không có ràng buộc FK, test sẽ sai kỳ vọng |
| Đề xuất JWT hết hạn/refresh token | **Loại** — token hiện chỉ là UUID minh hoạ, chưa có expiry |
| Tách "slots invalid date" và "slots missing date" | **Gộp** thành 1 case 400 (Spring trả 400 cho cả hai) |
| Đề xuất 9 case UI | **Giảm còn 6** để khớp id/flow thật trong `App.vue` |
| Thêm case biên guests=0/9, capacity 19+2 | **Giữ** — đúng logic `guests<1||guests>8`, `reserved+guests>20` |

## Kết quả cuối
- 35 test case (21 API + 8 Auth + 6 UI) trong `docs/TestCase.md`.
- Tất cả được hiện thực và **PASS**:
  - `ApiControllerTest`: 21/21
  - `AuthControllerTest`: 8/8
  - `AuthUiTest` + `AdminCrudUiTest`: 6/6 (khi bật Selenium)

## Bài học
- RAG bắt buộc: nếu chỉ đưa README, AI bịa thêm endpoint/validate không có.
- Luôn đối chiếu test case với mã nguồn và **chạy thật** để xác nhận kỳ vọng.
- AI giỏi liệt kê nhánh; con người quyết định case nào **đúng với hệ thống hiện tại**.
