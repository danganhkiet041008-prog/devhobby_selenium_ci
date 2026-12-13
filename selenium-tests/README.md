# Y4 – Kiểm thử UI tự động bằng Selenium (DEVHOBBY Gundam Store)

Selenium 4 + TestNG + Page Object Model + Maven. 17 test case tự động, chia nhóm `smoke` / `regression`.

## Cấu trúc
```
pom.xml                      # selenium-java 4.27.0, testng 7.10.2, surefire
testng.xml                   # suite + listener chụp ảnh khi fail
src/test/resources/config.properties   # base.url, browser, đường dẫn các trang
src/test/java/com/devhobby/selenium/
  config/Config.java         # đọc cấu hình (-D ghi đè file)
  core/DriverFactory.java    # chrome | firefox | edge, headless
  core/BaseTest.java         # mở/đóng trình duyệt cho mỗi test
  core/TestListener.java     # screenshot -> target/screenshots/
  pages/                     # BasePage, HomePage, CatalogPage, ProductDetailPage, CartPage, LoginPage
  tests/                     # HomePageTest(3) CatalogTest(7) CartTest(3) LoginTest(4)
```

## Chạy
Yêu cầu: JDK 17+, Maven 3.9+, Chrome. App đang chạy (mặc định http://localhost:8080) với dữ liệu mẫu trên SQL Server.
```bash
cd selenium-tests
mvn test                                   # chạy tất cả, headless
mvn test -Dgroups=smoke                    # chỉ smoke
mvn test -Dheadless=false                  # xem trình duyệt chạy
mvn test -Dbase.url=http://localhost:8081 -Dbrowser=firefox
mvn test -Dtest.user=abc@x.com -Dtest.pass=Matkhau123   # bật TC_AUTH_04
```
Kết quả: `target/surefire-reports/` (HTML/XML), ảnh lỗi: `target/screenshots/`.

## Danh sách test
| ID | Mô tả | Nhóm |
|---|---|---|
| TC_HOME_01 | Trang chủ có hero + navbar | smoke |
| TC_HOME_02 | Có "Sản phẩm nổi bật" và khối cam kết | regression |
| TC_HOME_03 | Navbar -> Danh mục | smoke |
| TC_CAT_01 | Danh mục có sản phẩm, tối đa 6/trang | smoke |
| TC_CAT_02 | Từ khóa không tồn tại -> thông báo rỗng | regression |
| TC_CAT_03 | Từ khóa "Gundam" có kết quả | regression |
| TC_CAT_04 | Lọc khoảng giá cực lớn -> rỗng | regression |
| TC_CAT_05 | "Đặt lại" khôi phục danh sách | regression |
| TC_CAT_06 | Phân trang Sau/Trước (skip nếu chỉ 1 trang) | regression |
| TC_CAT_07 | Xem chi tiết sản phẩm | regression |
| TC_CART_01 | Giỏ mới trống | smoke |
| TC_CART_02 | Thêm sản phẩm vào giỏ | smoke |
| TC_CART_03 | Xóa toàn bộ giỏ | regression |
| TC_AUTH_01 | Mở trang đăng nhập từ navbar | smoke |
| TC_AUTH_02 | Để trống thông tin bị chặn | regression |
| TC_AUTH_03 | Sai mật khẩu bị từ chối | regression |
| TC_AUTH_04 | Đăng nhập hợp lệ (skip nếu chưa cấu hình tài khoản) | regression |

## Lưu ý: cần đối chiếu với app thật
Locator được viết dựa trên **chuỗi hiển thị trong `messages_vi.properties`** (nhãn nút, placeholder, thông báo),
nên không phụ thuộc id/class. Các điểm đánh dấu `[ASSUMED]` trong Page Object là phỏng đoán và cần kiểm tra bằng DevTools:
- Đường dẫn trang trong `config.properties` (`/products`, `/cart`, `/login`).
- `name` của ô lọc giá / danh mục / sắp xếp (`CatalogPage`), ô đăng nhập (`LoginPage`).
- Class thẻ sản phẩm (nếu không khớp, code đếm theo nút "Thêm giỏ").
- Mã test `TC_*` là mã riêng của bộ này; đổi cho khớp mã trong 250 test case của báo cáo nếu cần.
Mọi locator nằm ở đầu mỗi Page Object nên chỉ sửa một chỗ.
