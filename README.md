# GundamShop – DEV HOBBY

Website bán mô hình Gundam, Mecha, Tokusatsu và dụng cụ/sơn mô hình được xây dựng bằng **Spring Boot + Thymeleaf + Spring Data JPA + SQL Server**.

## 1. Giới thiệu

**GundamShop / DEV HOBBY** là ứng dụng web thương mại điện tử phục vụ việc:

- Xem và tìm kiếm sản phẩm mô hình.
- Lọc sản phẩm theo danh mục và khoảng giá.
- Đăng ký, đăng nhập tài khoản.
- Quản lý giỏ hàng.
- Đặt hàng và tạo hóa đơn.
- Chọn nhân viên hỗ trợ/điều phối đơn hàng.
- Theo dõi đơn hàng và trạng thái hóa đơn.
- Thanh toán bằng VietQR BIDV.
- Quản trị sản phẩm, danh mục, tài khoản và hóa đơn.
- Xem báo cáo doanh thu.
- Hỗ trợ giao diện tiếng Việt và tiếng Anh.

> **Lưu ý:** README này được viết dựa trên mã nguồn và cơ sở dữ liệu có trong project `gundamshop`.

---

## 2. Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 21 |
| Backend | Spring Boot 4.2.0 |
| Web MVC | Spring Boot Starter WebMVC |
| Template Engine | Thymeleaf |
| ORM | Spring Data JPA / Hibernate |
| Database | Microsoft SQL Server |
| Database Driver | Microsoft SQL Server JDBC |
| Validation | Spring Boot Validation |
| Build Tool | Maven |
| UI | HTML, CSS, JavaScript, Thymeleaf |
| Lombok | Có sử dụng |
| Dev Tool | Spring Boot DevTools |

---

## 3. Cấu trúc project

```text
gundamshop/
├── DB/
│   └── project_gundam.sql
│
├── src/
│   └── main/
│       ├── java/poly/edu/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── interceptor/
│       │   ├── repository/
│       │   ├── service/
│       │   └── GundamshopApplication.java
│       │
│       └── resources/
│           ├── static/
│           │   ├── css/
│           │   ├── images/
│           │   └── js/
│           ├── templates/
│           │   ├── account/
│           │   ├── admin/
│           │   ├── auth/
│           │   ├── booking/
│           │   ├── cart/
│           │   ├── consultation/
│           │   ├── home/
│           │   └── layout/
│           ├── application.properties
│           ├── messages.properties
│           ├── messages_en.properties
│           └── messages_vi.properties
│
├── .mvn/
├── .vscode/
├── mvnw
├── mvnw.cmd
├── pom.xml
└── HELP.md
```

---

## 4. Các chức năng chính

### 4.1. Khách hàng

- Trang chủ hiển thị sản phẩm nổi bật.
- Xem danh sách sản phẩm.
- Tìm kiếm sản phẩm theo từ khóa.
- Lọc theo danh mục.
- Lọc theo giá tối thiểu/tối đa.
- Sắp xếp sản phẩm.
- Xem chi tiết sản phẩm.
- Đăng ký tài khoản.
- Đăng nhập bằng username hoặc email.
- Xem/cập nhật thông tin tài khoản.
- Thêm sản phẩm vào giỏ hàng.
- Thay đổi số lượng sản phẩm.
- Xóa sản phẩm khỏi giỏ hàng.
- Xóa toàn bộ giỏ hàng.
- Chọn nhân viên xử lý đơn.
- Chọn ngày và khung giờ giao.
- Đặt hàng.
- Theo dõi danh sách và chi tiết đơn hàng.
- Hủy đơn hàng khi còn đủ điều kiện.
- Thanh toán VietQR BIDV.

### 4.2. Quản trị viên

Khu vực quản trị sử dụng prefix:

```text
/admin
```

Các chức năng chính:

- Quản lý danh mục sản phẩm.
- Thêm/sửa/xóa hoặc cập nhật trạng thái danh mục.
- Quản lý sản phẩm.
- Upload hình ảnh sản phẩm.
- Quản lý tồn kho.
- Quản lý tài khoản.
- Quản lý hóa đơn.
- Xem chi tiết hóa đơn.
- Cập nhật trạng thái hóa đơn.
- Quản lý nhân viên liên quan đến đơn hàng.
- Xem báo cáo/thống kê doanh thu.

### 4.3. Phân quyền

Project sử dụng session để lưu tài khoản đăng nhập.

Các role có trong dữ liệu mẫu:

```text
ADMIN
CUSTOMER
```

Khu vực `/admin` chỉ cho phép tài khoản có role `ADMIN` truy cập.

Các khu vực yêu cầu đăng nhập:

```text
/orders
/checkout
/account
/admin
```

Nếu chưa đăng nhập, người dùng sẽ được chuyển đến:

```text
/auth/login
```

Nếu người dùng không có quyền truy cập khu vực quản trị, hệ thống chuyển đến:

```text
/auth/access-denied
```

---

## 5. Chuẩn bị môi trường

Cần cài đặt:

### Java

Project yêu cầu:

```text
Java 21
```

Kiểm tra:

```bash
java -version
```

### Maven

Project có Maven Wrapper nên có thể sử dụng trực tiếp:

**Windows:**

```powershell
.\mvnw.cmd -version
```

**Linux/macOS:**

```bash
./mvnw -version
```

Không bắt buộc phải cài Maven riêng nếu sử dụng Maven Wrapper.

### SQL Server

Cần có Microsoft SQL Server đang chạy và cho phép kết nối TCP/IP tại:

```text
localhost:1433
```

---

## 6. Cài đặt cơ sở dữ liệu

File SQL nằm tại:

```text
DB/project_gundam.sql
```

### Bước 1: Mở SQL Server Management Studio

Kết nối đến SQL Server của máy.

### Bước 2: Mở file

```text
DB/project_gundam.sql
```

### Bước 3: Chạy toàn bộ script

Script sẽ:

1. Xóa database `project_gundam` nếu database đã tồn tại.
2. Tạo database `project_gundam`.
3. Tạo các bảng:
   - `Categories`
   - `Products`
   - `Staffs`
   - `Accounts`
   - `Invoices`
   - `InvoiceDetails`
4. Tạo khóa chính và khóa ngoại.
5. Thêm dữ liệu mẫu.

> **Cảnh báo:** Script có lệnh `DROP DATABASE project_gundam`. Khi chạy lại script, database cũ sẽ bị xóa và tạo lại. Hãy sao lưu dữ liệu nếu database đang chứa dữ liệu quan trọng.

---

## 7. Cấu hình kết nối SQL Server

Mở:

```text
src/main/resources/application.properties
```

Cấu hình hiện tại của project:

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=project_gundam;encrypt=true;trustServerCertificate=true;
spring.datasource.username=sa
spring.datasource.password=123
```

Nếu SQL Server trên máy có username/password khác, hãy sửa:

```properties
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

Ví dụ:

```properties
spring.datasource.username=sa
spring.datasource.password=your_password
```

Database phải có tên:

```text
project_gundam
```

---

## 8. Cấu hình thanh toán VietQR

Thông tin VietQR được cấu hình trong:

```text
src/main/resources/application.properties
```

Các thuộc tính hiện tại:

```properties
app.bank.name=BIDV
app.bank.account=5811768908
app.bank.holder=LE THANH HAI
app.bank.branch=CN PHU TAI PGD PHU MY
app.bank.qr-image=/images/bidv-payment-qr.png
```

Nếu triển khai cho môi trường thật, nên thay các thông tin thanh toán bằng thông tin của tài khoản thực tế.

---

## 9. Chạy project

### Cách 1 – VS Code

Mở thư mục project:

```text
gundamshop
```

Sau đó mở Terminal:

```powershell
.\mvnw.cmd spring-boot:run
```

### Cách 2 – IntelliJ IDEA

Mở project bằng IntelliJ IDEA và chạy class:

```text
poly.edu.GundamshopApplication
```

### Cách 3 – Build bằng Maven

Windows:

```powershell
.\mvnw.cmd clean package
```

Sau khi build thành công:

```powershell
java -jar target/gundamshop-0.0.1-SNAPSHOT.jar
```

Linux/macOS:

```bash
./mvnw clean package
java -jar target/gundamshop-0.0.1-SNAPSHOT.jar
```

---

## 10. Truy cập website

Mặc định server chạy tại:

```text
http://localhost:8080
```

Một số URL chính:

| Chức năng | URL |
|---|---|
| Trang chủ | `/` |
| Danh mục sản phẩm | `/catalog` |
| Giỏ hàng | `/cart` |
| Đăng nhập | `/auth/login` |
| Đăng ký | `/auth/register` |
| Thanh toán | `/checkout` |
| Danh sách đơn hàng | `/orders` |
| Tài khoản | `/account` |
| Quản trị sản phẩm | `/admin/products` |
| Quản trị danh mục | `/admin/categories` |
| Quản trị tài khoản | `/admin/accounts` |
| Quản trị hóa đơn | `/admin/invoices` |
| Báo cáo | `/admin/reports` |

---

## 11. Tài khoản mẫu

Dữ liệu mẫu trong `DB/project_gundam.sql` gồm:

### Admin

```text
Username: admin
Password: 123456
Role: ADMIN
Email: admin@devhobby.vn
```

### Customer

```text
Username: customer1
Password: 123456
Role: CUSTOMER
Email: customer1@devhobby.vn
```

### Tài khoản bị khóa

```text
Username: locked_user
Password: 123456
Role: CUSTOMER
Status: INACTIVE
```

> **Lưu ý bảo mật:** Đây là tài khoản phục vụ dữ liệu mẫu/development. Khi triển khai thực tế, cần đổi mật khẩu và không nên lưu mật khẩu dạng plain text.

---

## 12. Luồng đặt hàng

Luồng cơ bản:

```text
Trang chủ
   ↓
Danh mục sản phẩm
   ↓
Xem chi tiết sản phẩm
   ↓
Thêm vào giỏ hàng
   ↓
Cập nhật giỏ hàng
   ↓
Checkout
   ↓
Nhập thông tin giao hàng
   ↓
Chọn nhân viên / ngày / khung giờ
   ↓
Tạo hóa đơn
   ↓
Trừ tồn kho
   ↓
Theo dõi đơn hàng
```

Khi tạo hóa đơn, hệ thống kiểm tra số lượng tồn kho trước khi lưu.

Nếu tồn kho không đủ, hệ thống trả về thông báo lỗi và không hoàn tất đơn hàng.

Khi hủy hóa đơn hợp lệ, số lượng sản phẩm đã trừ sẽ được cộng lại vào tồn kho.

---

## 13. Mô hình dữ liệu

Các bảng chính:

```text
Categories
    │
    └── Products
            │
            └── InvoiceDetails ─── Invoices ─── Accounts
                                   │
                                   └── InvoiceDetails ─── Staffs
```

### Categories

Lưu danh mục sản phẩm.

### Products

Lưu thông tin sản phẩm:

- Tên sản phẩm.
- Hình ảnh.
- Giá.
- Tồn kho.
- Mô tả.
- Trạng thái.
- Danh mục.

### Accounts

Lưu tài khoản người dùng:

- Username.
- Password.
- Họ tên.
- Email.
- Số điện thoại.
- Role.
- Trạng thái hoạt động.

### Staffs

Lưu nhân viên xử lý đơn:

- Họ tên.
- Email.
- Chuyên môn.
- Trạng thái.

### Invoices

Lưu thông tin hóa đơn:

- Tài khoản đặt hàng.
- Username.
- Ngày lập.
- Trạng thái.
- Địa chỉ giao hàng.
- Ghi chú.

### InvoiceDetails

Lưu từng sản phẩm trong hóa đơn:

- Hóa đơn.
- Sản phẩm.
- Nhân viên.
- Giá.
- Số lượng.
- Ngày giao.
- Khung giờ giao.
- Trạng thái thanh toán.

---

## 14. Kiến trúc ứng dụng

Project được tổ chức theo mô hình MVC kết hợp Service và Repository:

```text
Browser
   │
   ▼
Controller
   │
   ▼
Service
   │
   ▼
Repository
   │
   ▼
SQL Server
```

### Controller

Xử lý request và điều hướng giao diện:

```text
AdminController
AuthAccountController
CartController
OrderCheckoutController
StorefrontController
```

### Service

Chứa nghiệp vụ:

```text
AuthService
CartService
InvoiceService
```

### Repository

Tương tác với database thông qua Spring Data JPA:

```text
AccountRepository
CategoryRepository
InvoiceRepository
InvoiceDetailRepository
ProductRepository
StaffRepository
```

### Entity

Đại diện cho dữ liệu database:

```text
Account
Category
Invoice
InvoiceDetail
Product
Staff
```

---

## 15. Interceptor và bảo mật truy cập

Project có:

```text
AuthInterceptor
LogInterceptor
```

### AuthInterceptor

Có nhiệm vụ:

- Kiểm tra người dùng đã đăng nhập.
- Bảo vệ `/orders`.
- Bảo vệ `/checkout`.
- Bảo vệ `/account`.
- Bảo vệ `/admin`.
- Kiểm tra role `ADMIN` khi truy cập `/admin`.

### LogInterceptor

Ghi log request với các thông tin:

```text
time
method
uri
user
role
status
```

Ví dụ:

```text
[REQ-LOG] time=... | method=GET | uri=/catalog | user=guest | role=GUEST | status=allowed
```

---

## 16. Upload hình ảnh sản phẩm

Project hỗ trợ upload hình ảnh sản phẩm.

Cấu hình:

```properties
app.upload.dir=uploads
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=10MB
```

Giới hạn:

- Một file tối đa: `5MB`
- Tổng request upload tối đa: `10MB`

---

## 17. Đa ngôn ngữ

Project có các file:

```text
messages.properties
messages_vi.properties
messages_en.properties
```

Các file này được sử dụng cho cơ chế message/i18n của Thymeleaf và Spring.

---

## 18. Một số cấu hình quan trọng

```properties
server.port=8080
spring.application.name=GundamShopStore
```

Hibernate:

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Điều này có nghĩa project kiểm tra schema database thay vì tự động tạo lại bảng bằng Hibernate.

---

## 19. Xử lý lỗi thường gặp

### Lỗi không kết nối được SQL Server

Kiểm tra:

1. SQL Server đang chạy.
2. TCP/IP đã được bật.
3. SQL Server đang sử dụng port `1433`.
4. Database `project_gundam` đã được tạo.
5. Username/password trong `application.properties` chính xác.

---

### Lỗi `Login failed for user`

Kiểm tra:

```properties
spring.datasource.username
spring.datasource.password
```

Đồng thời kiểm tra SQL Server có cho phép SQL Server Authentication hay không.

---

### Lỗi database schema

Project sử dụng:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

Do đó tên bảng/cột trong database phải khớp với entity.

Nếu database chưa được tạo, hãy chạy:

```text
DB/project_gundam.sql
```

---

### Lỗi port 8080 đã được sử dụng

Có thể đổi port trong:

```properties
server.port=8080
```

Ví dụ:

```properties
server.port=8081
```

Sau đó truy cập:

```text
http://localhost:8081
```

---

### Lỗi upload hình ảnh

Kiểm tra:

```text
app.upload.dir=uploads
```

và quyền ghi vào thư mục upload.

---

## 20. Build và kiểm tra project

Có thể kiểm tra project bằng:

```powershell
.\mvnw.cmd clean compile
```

Build:

```powershell
.\mvnw.cmd clean package
```

Chạy:

```powershell
.\mvnw.cmd spring-boot:run
```

---

## 21. Lưu ý khi triển khai thực tế

Project hiện tại phù hợp cho môi trường học tập/development.

Trước khi triển khai production nên:

- Đổi mật khẩu database.
- Không commit mật khẩu database vào Git.
- Không lưu mật khẩu tài khoản dưới dạng plain text.
- Sử dụng biến môi trường cho thông tin nhạy cảm.
- Kiểm tra quyền upload file.
- Giới hạn loại file được phép upload.
- Cấu hình HTTPS.
- Sao lưu database.
- Thay thông tin VietQR mẫu bằng thông tin thực tế.
- Kiểm tra lại tài khoản admin trước khi đưa hệ thống vào sử dụng.

---

## 22. Thông tin project

```text
Project name : gundamshop
Application   : GundamShopStore
Group ID      : poly.edu
Version       : 0.0.1-SNAPSHOT
Java          : 21
Spring Boot   : 4.2.0
Database      : project_gundam
Port          : 8080
```

---

## 23. Tác giả

**DEV HOBBY / GundamShop**

Project được xây dựng phục vụ mục đích học tập và phát triển ứng dụng web bán mô hình.
#   d e v h o b b y _ s e l e n i u m _ c i  
 