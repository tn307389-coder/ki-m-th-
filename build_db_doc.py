from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from pathlib import Path

OUT = Path(__file__).parent / 'PawCafe_Database_MySQL.docx'

SQL = r'''-- PAWCAFE DATABASE - MySQL 8.0+
-- Chạy toàn bộ script trong MySQL Workbench hoặc MySQL client.
CREATE DATABASE IF NOT EXISTS pawcafe
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pawcafe;

-- 1. Tài khoản khách hàng, nhân viên và quản trị
CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(190) NOT NULL,
  phone VARCHAR(30),
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('CUSTOMER','RECEPTIONIST','CARETAKER','BARISTA','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
  status ENUM('ACTIVE','INACTIVE','LOCKED') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id), UNIQUE KEY uk_users_email (email), KEY idx_users_phone (phone)
) ENGINE=InnoDB;

-- 2. Thú cưng của quán (khớp entity Domain.Pet trong Backend)
CREATE TABLE IF NOT EXISTS pets (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  species VARCHAR(50) NOT NULL,
  breed VARCHAR(100),
  personality VARCHAR(500),
  image_url VARCHAR(1000),
  health VARCHAR(500),
  status VARCHAR(80),
  available_for_adoption BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY idx_pets_adoption (available_for_adoption), KEY idx_pets_status (status)
) ENGINE=InnoDB;

-- 3. Thực đơn (khớp entity Domain.MenuItem trong Backend)
CREATE TABLE IF NOT EXISTS menu_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(160) NOT NULL,
  category VARCHAR(80) NOT NULL,
  description VARCHAR(500),
  image_url VARCHAR(1000),
  price BIGINT NOT NULL DEFAULT 0,
  available BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY idx_menu_available (available), KEY idx_menu_category (category)
) ENGINE=InnoDB;

-- 4. Khung giờ có thể cấu hình sức chứa
CREATE TABLE IF NOT EXISTS time_slots (
  id BIGINT NOT NULL AUTO_INCREMENT,
  slot_name VARCHAR(60) NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  capacity INT NOT NULL DEFAULT 20,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id), UNIQUE KEY uk_slot_name (slot_name)
) ENGINE=InnoDB;

-- 5. Đặt chỗ (các cột đầu tương thích entity Domain.Booking)
CREATE TABLE IF NOT EXISTS bookings (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_name VARCHAR(120) NOT NULL,
  email VARCHAR(190) NOT NULL,
  phone VARCHAR(30),
  slot VARCHAR(60) NOT NULL,
  status VARCHAR(40) NOT NULL DEFAULT 'CONFIRMED',
  visit_date DATE NOT NULL,
  guests INT NOT NULL,
  total BIGINT NOT NULL DEFAULT 0,
  customer_id BIGINT NULL,
  time_slot_id BIGINT NULL,
  checkin_at DATETIME NULL,
  checkout_at DATETIME NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_booking_date_slot (visit_date, slot), KEY idx_booking_customer (customer_id),
  CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE SET NULL,
  CONSTRAINT fk_booking_timeslot FOREIGN KEY (time_slot_id) REFERENCES time_slots(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. Thú cưng khách mang đến và hồ sơ tiêm phòng
CREATE TABLE IF NOT EXISTS customer_pets (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT NOT NULL,
  name VARCHAR(120) NOT NULL,
  species VARCHAR(50) NOT NULL,
  breed VARCHAR(100),
  vaccine_document_url VARCHAR(1000),
  vaccination_expires_on DATE,
  review_status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
  reviewed_by BIGINT NULL,
  reviewed_at DATETIME NULL,
  review_note VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY idx_customer_pet_owner (customer_id), KEY idx_customer_pet_review (review_status),
  CONSTRAINT fk_customer_pet_owner FOREIGN KEY (customer_id) REFERENCES users(id),
  CONSTRAINT fk_customer_pet_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 7. Lịch chăm sóc, ăn uống, sức khỏe và thời gian nghỉ của thú cưng quán
CREATE TABLE IF NOT EXISTS pet_care_logs (
  id BIGINT NOT NULL AUTO_INCREMENT,
  pet_id BIGINT NOT NULL,
  staff_id BIGINT NULL,
  care_type ENUM('MEAL','HEALTH','REST','VACCINATION','CHECKUP','NOTE') NOT NULL,
  details VARCHAR(1000) NOT NULL,
  recorded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  rest_until DATETIME NULL,
  PRIMARY KEY (id), KEY idx_care_pet_time (pet_id, recorded_at),
  CONSTRAINT fk_care_pet FOREIGN KEY (pet_id) REFERENCES pets(id),
  CONSTRAINT fk_care_staff FOREIGN KEY (staff_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 8. Gói thẻ thành viên
CREATE TABLE IF NOT EXISTS membership_plans (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  plan_type ENUM('VISITS','MONTHLY') NOT NULL,
  visit_count INT NULL,
  duration_days INT NULL,
  price BIGINT NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  description VARCHAR(500),
  PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS customer_memberships (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT NOT NULL,
  plan_id BIGINT NOT NULL,
  purchased_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  starts_on DATE NOT NULL,
  expires_on DATE NULL,
  visits_remaining INT NULL,
  status ENUM('ACTIVE','EXPIRED','USED_UP','CANCELLED') NOT NULL DEFAULT 'ACTIVE',
  PRIMARY KEY (id), KEY idx_membership_owner_status (customer_id, status),
  CONSTRAINT fk_membership_owner FOREIGN KEY (customer_id) REFERENCES users(id),
  CONSTRAINT fk_membership_plan FOREIGN KEY (plan_id) REFERENCES membership_plans(id)
) ENGINE=InnoDB;

-- 9. Đơn gọi món và chi tiết món
CREATE TABLE IF NOT EXISTS orders (
  id BIGINT NOT NULL AUTO_INCREMENT,
  booking_id BIGINT NULL,
  customer_id BIGINT NULL,
  order_status ENUM('NEW','PREPARING','READY','SERVED','CANCELLED') NOT NULL DEFAULT 'NEW',
  note VARCHAR(500),
  subtotal BIGINT NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY idx_orders_booking (booking_id), KEY idx_orders_status_time (order_status, created_at),
  CONSTRAINT fk_order_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE SET NULL,
  CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  menu_item_id BIGINT NULL,
  item_name VARCHAR(160) NOT NULL,
  unit_price BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  line_total BIGINT NOT NULL,
  note VARCHAR(300),
  PRIMARY KEY (id), KEY idx_order_items_order (order_id),
  CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_order_item_menu FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 10. Thanh toán và hóa đơn
CREATE TABLE IF NOT EXISTS payments (
  id BIGINT NOT NULL AUTO_INCREMENT,
  booking_id BIGINT NULL,
  order_id BIGINT NULL,
  customer_id BIGINT NULL,
  amount BIGINT NOT NULL,
  method ENUM('CASH','BANK_TRANSFER','CARD','MEMBERSHIP') NOT NULL DEFAULT 'CASH',
  status ENUM('PENDING','PAID','REFUNDED','FAILED') NOT NULL DEFAULT 'PENDING',
  paid_at DATETIME NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY idx_payment_status (status),
  CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE SET NULL,
  CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE SET NULL,
  CONSTRAINT fk_payment_customer FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 11. Hồ sơ đăng ký nhận nuôi (khớp entity Domain.Adoption)
CREATE TABLE IF NOT EXISTS adoption_applications (
  id BIGINT NOT NULL AUTO_INCREMENT,
  applicant_name VARCHAR(120) NOT NULL,
  email VARCHAR(190) NOT NULL,
  phone VARCHAR(30),
  experience VARCHAR(1000),
  status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
  pet_id BIGINT NOT NULL,
  customer_id BIGINT NULL,
  reviewed_by BIGINT NULL,
  reviewed_at DATETIME NULL,
  review_note VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY idx_adoption_status (status),
  CONSTRAINT fk_adoption_pet FOREIGN KEY (pet_id) REFERENCES pets(id),
  CONSTRAINT fk_adoption_customer FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE SET NULL,
  CONSTRAINT fk_adoption_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 12. Sự cố tại khu vui chơi
CREATE TABLE IF NOT EXISTS incidents (
  id BIGINT NOT NULL AUTO_INCREMENT,
  booking_id BIGINT NULL,
  pet_id BIGINT NULL,
  staff_id BIGINT NULL,
  incident_type VARCHAR(100) NOT NULL,
  description TEXT NOT NULL,
  action_taken TEXT,
  occurred_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status ENUM('OPEN','FOLLOW_UP','CLOSED') NOT NULL DEFAULT 'OPEN',
  PRIMARY KEY (id), KEY idx_incident_time (occurred_at),
  CONSTRAINT fk_incident_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE SET NULL,
  CONSTRAINT fk_incident_pet FOREIGN KEY (pet_id) REFERENCES pets(id) ON DELETE SET NULL,
  CONSTRAINT fk_incident_staff FOREIGN KEY (staff_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 13. Kho nguyên liệu và thức ăn thú cưng
CREATE TABLE IF NOT EXISTS inventory_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(160) NOT NULL,
  category ENUM('INGREDIENT','PET_FOOD','SUPPLY','OTHER') NOT NULL DEFAULT 'OTHER',
  unit VARCHAR(30) NOT NULL,
  quantity DECIMAL(12,3) NOT NULL DEFAULT 0,
  minimum_quantity DECIMAL(12,3) NOT NULL DEFAULT 0,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY idx_inventory_category (category)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS inventory_transactions (
  id BIGINT NOT NULL AUTO_INCREMENT,
  inventory_item_id BIGINT NOT NULL,
  staff_id BIGINT NULL,
  transaction_type ENUM('IMPORT','EXPORT','ADJUSTMENT') NOT NULL,
  quantity DECIMAL(12,3) NOT NULL,
  reason VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY idx_inventory_tx_item_time (inventory_item_id, created_at),
  CONSTRAINT fk_inventory_tx_item FOREIGN KEY (inventory_item_id) REFERENCES inventory_items(id),
  CONSTRAINT fk_inventory_tx_staff FOREIGN KEY (staff_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 14. Đánh giá sau lượt ghé quán
CREATE TABLE IF NOT EXISTS feedback (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT NULL,
  booking_id BIGINT NULL,
  rating TINYINT NOT NULL,
  comment VARCHAR(1500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id), KEY idx_feedback_created (created_at),
  CONSTRAINT fk_feedback_customer FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE SET NULL,
  CONSTRAINT fk_feedback_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Khung giờ mẫu; có thể thay đổi sức chứa và giờ theo vận hành quán.
INSERT IGNORE INTO time_slots (slot_name, start_time, end_time, capacity) VALUES
  ('09:00 - 11:00','09:00:00','11:00:00',20),
  ('11:30 - 13:30','11:30:00','13:30:00',20),
  ('14:00 - 16:00','14:00:00','16:00:00',20),
  ('16:30 - 18:30','16:30:00','18:30:00',20),
  ('19:00 - 21:00','19:00:00','21:00:00',20);
'''

def set_cell_shading(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement('w:shd'); shd.set(qn('w:fill'), fill); tc_pr.append(shd)

def set_run_font(run, name, size, color=None, bold=False):
    run.font.name = name
    run._element.get_or_add_rPr().rFonts.set(qn('w:ascii'), name)
    run._element.get_or_add_rPr().rFonts.set(qn('w:hAnsi'), name)
    run.font.size = Pt(size)
    run.bold = bold
    if color: run.font.color.rgb = RGBColor(*color)

doc = Document()
sec = doc.sections[0]
sec.top_margin = Inches(.62); sec.bottom_margin = Inches(.62)
sec.left_margin = Inches(.72); sec.right_margin = Inches(.72)

normal = doc.styles['Normal']; normal.font.name='Aptos'; normal.font.size=Pt(10)
normal._element.rPr.rFonts.set(qn('w:ascii'),'Aptos'); normal._element.rPr.rFonts.set(qn('w:hAnsi'),'Aptos')
for stylename in ('Title','Heading 1','Heading 2'):
    st=doc.styles[stylename]; st.font.name='Aptos Display'; st.font.color.rgb=RGBColor(0,0,0)
    st._element.rPr.rFonts.set(qn('w:ascii'),'Aptos Display'); st._element.rPr.rFonts.set(qn('w:hAnsi'),'Aptos Display')

p=doc.add_paragraph(style='Title'); p.alignment=WD_ALIGN_PARAGRAPH.LEFT
r=p.add_run('Cơ sở dữ liệu PawCafé cho MySQL'); set_run_font(r,'Aptos Display',25,(0,0,0),True)
p=doc.add_paragraph(); r=p.add_run('Script tạo database và cấu trúc bảng có thể sao chép vào MySQL Workbench'); set_run_font(r,'Aptos',11,(70,95,74))

doc.add_heading('Cách sử dụng', level=1)
doc.add_paragraph('Mở MySQL Workbench, tạo một SQL tab mới, sao chép toàn bộ phần “SCRIPT SQL” ở cuối tài liệu rồi chạy. Script tạo database pawcafe, các bảng, khóa liên kết và năm khung giờ mẫu.')
doc.add_paragraph('Các bảng users, pets, menu_items, bookings và adoption_applications có các cột tương thích với model Spring Boot hiện tại. Những bảng còn lại mở rộng cấu trúc theo yêu cầu SRS để dùng khi phát triển thêm tài khoản, đặt chỗ cấu hình, chăm sóc thú cưng, gọi món, thanh toán, nhận nuôi, sự cố, kho và phản hồi.')

doc.add_heading('Bảng trong cơ sở dữ liệu', level=1)
rows=[('users','Tài khoản khách, nhân viên và quản trị'),('pets','Hồ sơ thú cưng của quán'),('menu_items','Món ăn, đồ uống và giá'),('time_slots','Khung giờ và sức chứa'),('bookings','Lượt đặt chỗ, check-in và check-out'),('customer_pets','Thú cưng khách và duyệt tiêm phòng'),('pet_care_logs','Chăm sóc, sức khỏe và thời gian nghỉ'),('membership_plans / customer_memberships','Gói thẻ và lượt còn lại'),('orders / order_items','Đơn món và chi tiết món'),('payments','Thanh toán và hoàn tiền'),('adoption_applications','Hồ sơ nhận nuôi'),('incidents','Sự cố trong khu vui chơi'),('inventory_items / inventory_transactions','Danh mục kho và lịch sử nhập xuất'),('feedback','Đánh giá của khách')]
t=doc.add_table(rows=1,cols=2); t.alignment=WD_TABLE_ALIGNMENT.CENTER; t.style='Light Shading Accent 1'
t.rows[0].cells[0].text='Bảng';t.rows[0].cells[1].text='Lưu trữ'
for c in t.rows[0].cells:
    set_cell_shading(c,'35493B')
    for run in c.paragraphs[0].runs: set_run_font(run,'Aptos',9,(255,255,255),True)
for name,desc in rows:
    cells=t.add_row().cells;cells[0].text=name;cells[1].text=desc
    for c in cells:
        c.vertical_alignment=WD_CELL_VERTICAL_ALIGNMENT.CENTER
        for para in c.paragraphs:
            para.paragraph_format.space_after=Pt(1)
            for run in para.runs: set_run_font(run,'Aptos',8.5,(45,50,44))

doc.add_heading('Lưu ý khi nối backend Spring Boot', level=1)
doc.add_paragraph('Backend hiện đang lưu bằng H2 tại file. Chạy script MySQL chỉ tạo cấu trúc trong MySQL; để ứng dụng dùng database này, cần thêm MySQL Connector/J vào Backend/pom.xml và đổi spring.datasource.url, username, password trong application.properties. Không dùng spring.jpa.hibernate.ddl-auto=create vì chế độ đó có thể xóa dữ liệu khi khởi động; dùng validate hoặc update sau khi kiểm tra cấu trúc.')
doc.add_paragraph('Các bảng mở rộng chỉ là cấu trúc dữ liệu cho các use case trong đề. API hiện tại chưa triển khai đầy đủ chức năng cho toàn bộ những bảng đó. Mật khẩu phải được backend mã hóa trước khi lưu vào password_hash; không nhập mật khẩu nguyên văn vào database.')

doc.add_page_break()
doc.add_heading('SCRIPT SQL', level=1)
doc.add_paragraph('Chọn từ dòng CREATE DATABASE đến hết script để sao chép vào MySQL Workbench.')
for line in SQL.splitlines():
    para=doc.add_paragraph()
    para.paragraph_format.space_after=Pt(0)
    para.paragraph_format.space_before=Pt(0)
    para.paragraph_format.line_spacing=1.0
    if not line: continue
    run=para.add_run(line)
    is_comment=line.lstrip().startswith('--')
    set_run_font(run,'Consolas',8.2,(87,110,87) if is_comment else (35,39,35))

# Footer page number field
footer=sec.footer.paragraphs[0]; footer.alignment=WD_ALIGN_PARAGRAPH.RIGHT
run=footer.add_run('PawCafé  •  MySQL Schema  •  '); set_run_font(run,'Aptos',8,(110,115,108))
fld=OxmlElement('w:fldSimple'); fld.set(qn('w:instr'),'PAGE'); footer._p.append(fld)

doc.core_properties.title='Cơ sở dữ liệu PawCafé cho MySQL'
doc.core_properties.subject='MySQL DDL schema cho dự án PawCafé'
doc.core_properties.author='PawCafé Project'
doc.save(OUT)
print(OUT)
