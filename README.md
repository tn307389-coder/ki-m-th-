# PawCafé — Spring Boot + Vue.js

Ứng dụng quản lý quán cà phê thú cưng theo đề Lab1. Mã giao diện nằm trong `Fontend`, API và cơ sở dữ liệu nằm trong `Backend`.

## Chạy ứng dụng

Yêu cầu: JDK 8 trở lên, Maven 3.6+, Node.js 18 trở lên.

Trên Windows, có thể mở lần lượt `run-backend.bat` và `run-frontend.bat` ở thư mục gốc. File frontend sẽ tự cài thư viện ở lần chạy đầu. Cần cài Maven trước khi mở file backend.

1. Mở terminal tại `Backend`, chạy `mvn spring-boot:run`. Backend chạy tại `http://localhost:8080`; H2 console tại `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/pawcafe`, user `sa`, mật khẩu để trống).
2. Mở terminal thứ hai tại `Fontend`, chạy `npm install`, rồi `npm run dev`. Frontend chạy cố định tại `http://localhost:5173` và chuyển các yêu cầu `/api` đến backend `http://localhost:8080`.
3. Hai cổng được cố định; nếu cổng 8080 hoặc 5173 đang được ứng dụng khác sử dụng, hãy đóng ứng dụng đó rồi chạy lại.

## Chức năng hiện có

- Trang giới thiệu PawCafé, hồ sơ thú cưng, thực đơn và thông tin ghé quán.
- Xem chỗ còn lại theo ngày; đặt chỗ 1–8 khách, giới hạn 20 khách mỗi khung giờ, vé 79.000₫/người.
- Gửi hồ sơ quan tâm nhận nuôi; quản lý hồ sơ và trạng thái nhận nuôi qua API.
- Khu vực quản lý: bảng số liệu, check-in/check-out đặt chỗ, cập nhật trạng thái hồ sơ nhận nuôi, CRUD hồ sơ thú cưng và món trong thực đơn.
- API quản lý thú cưng, thực đơn, đặt chỗ, check-in/check-out, nhận nuôi và số liệu tổng quan.
- H2 lưu dữ liệu trên máy; dữ liệu thú cưng và thực đơn mẫu tự tạo ở lần chạy đầu.

Các API chính: `GET /api/pets`, `GET /api/menu`, `GET /api/slots?date=YYYY-MM-DD`, `POST /api/bookings`, `GET/POST /api/adoptions`, `GET /api/dashboard`. Các đường dẫn quản trị thú cưng và thực đơn được ghi trong `Backend/src/main/java/vn/pawcafe/ApiController.java`.

## Cấu hình

Đổi API URL ở frontend bằng biến `VITE_API_URL` nếu backend không chạy tại `http://localhost:8080/api`. Theo cấu hình mặc định, frontend dùng proxy Vite nên API URL là `/api`. Sức chứa, khung giờ và giá vé hiện được cấu hình trong API backend.

## Phạm vi bản khởi đầu

Đây là bản MVP chạy được cho luồng giới thiệu, đặt chỗ, hồ sơ nhận nuôi và dữ liệu quản lý căn bản. Đăng nhập/phân quyền, thanh toán cổng thật, gọi món gắn booking, quản lý hồ sơ tiêm phòng thú cưng khách, kho, ca làm, phản hồi và báo cáo chi tiết cần được bổ sung trước khi triển khai vận hành thực tế.
