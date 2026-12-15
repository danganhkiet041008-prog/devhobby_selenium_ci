DEVHOBBY Gundam Store — Automation Testing & CI/CD (SOF309)

Hệ thống thương mại điện tử DEVHOBBY Gundam Store xây dựng bằng Spring Boot (Java 21), SQL Server và Thymeleaf, tích hợp bộ kiểm thử tự động JUnit / Selenium WebDriver / TestNG theo mô hình Page Object Model (POM) và GitHub Actions CI/CD.

1. Cài đặt môi trường

Đảm bảo máy tính đã cài đặt đầy đủ các công cụ sau:

Thành phần

Phiên bản khuyến nghị

Ghi chú

JDK

Java 21 (Temurin / Oracle)

Khai báo JAVA_HOME và thêm vào PATH

Apache Maven

3.9+

Hoặc dùng ./mvnw có sẵn trong project

SQL Server

SQL Server 2019 / 2022

Bật cổng TCP/IP 1433 và xác thực Mixed Mode (sa)

Trình duyệt

Google Chrome (bản mới nhất)

Selenium Manager / WebDriverManager tự tải ChromeDriver

Git

2.40+

Clone và đẩy mã nguồn lên GitHub

Clone dự án về máy:

git clone https://github.com/danganhkiet041008-prog/devhobby_selenium_ci.git
cd devhobby_selenium_ci


2. Cấu hình Database

Mở SQL Server Management Studio (SSMS) hoặc dùng sqlcmd, tạo và nạp dữ liệu từ file script:

Đường dẫn file: DB/project_gundam.sql

Tên database: project_gundam

Kiểm tra thông tin kết nối trong file src/main/resources/application.properties:

server.port=8080
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=project_gundam;encrypt=true;trustServerCertificate=true;
spring.datasource.username=sa
spring.datasource.password=Kietcute2008@
spring.jpa.hibernate.ddl-auto=validate


Lưu ý: Nếu mật khẩu tài khoản sa trên máy bạn khác với Kietcute2008@, hãy cập nhật lại spring.datasource.password trong application.properties hoặc truyền qua biến môi trường SPRING_DATASOURCE_PASSWORD.

3. Chạy Website

Tại thư mục gốc của project (gundamshop), khởi chạy ứng dụng Spring Boot:

# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run


Sau khi ứng dụng khởi động thành công, truy cập trình duyệt tại:

Trang chủ cửa hàng: http://localhost:8080

Trang đăng nhập: http://localhost:8080/auth/login

4. Chạy JUnit

Kiểm tra khả năng nạp Spring Context và các bài test JUnit (GundamshopApplicationTests):

mvn test -Dtest=GundamshopApplicationTests


5. Chạy Selenium (Full E2E Suite — 94 Test Cases)

Đảm bảo website đang chạy ở http://localhost:8080 (ở một cửa sổ terminal khác), sau đó chạy toàn bộ suite TestNG trong src/test/resources/testng.xml:

# Chạy có giao diện trình duyệt (Chrome UI)
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/testng.xml -Dbase.url=http://localhost:8080

# Chạy chế độ ẩn trình duyệt (Headless — giống GitHub Actions CI)
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/testng.xml -Dheadless=true -Dbase.url=http://localhost:8080


6. Chạy Smoke Test

Chạy nhanh các kịch bản kiểm thử trọng yếu được gắn nhóm @Test(groups = "smoke") (AuthAndRoleTest, StorefrontAndCartTest, AdminCrudAndReportTest):

mvn test -Dgroups=smoke -Dheadless=true -Dbase.url=http://localhost:8080


7. Xem báo cáo kiểm thử

Sau khi chạy xong kiểm thử, kết quả được tự động xuất tại các đường dẫn sau:

Báo cáo CSV tổng hợp PASS/FAIL: target/test-results.csv (sinh bởi PassFailReportListener)

Ảnh chụp màn hình khi có test FAIL: target/screenshots/*.png

Báo cáo HTML chi tiết (TestNG / Surefire):

target/surefire-reports/index.html

target/surefire-reports/emailable-report.html

Trên GitHub Actions CI: Truy cập tab Actions trên repository $\rightarrow$ chọn lần chạy workflow DEVHOBBY Selenium CI $\rightarrow$ tải mục Artifacts (selenium-ci-artifacts) để xem test-results.csv, surefire-reports, screenshots và app.log.
