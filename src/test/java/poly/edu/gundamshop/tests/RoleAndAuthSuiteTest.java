package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;

import java.net.HttpURLConnection;
import java.net.URL;

public class RoleAndAuthSuiteTest extends BaseSeleniumTest {

    private void loginAs(String username, String password) {
        open("/auth/login");
        WebElement userInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usernameOrEmail")));
        userInput.clear();
        userInput.sendKeys(username);
        WebElement passInput = driver.findElement(By.name("password"));
        passInput.clear();
        passInput.sendKeys(password);
        driver.findElement(By.cssSelector("form[action*='/auth/login'] button[type='submit']")).click();
    }

    @DataProvider(name = "guestPublicRoutes")
    public Object[][] guestPublicRoutes() {
        return new Object[][]{
                {"TC-ROLE-001", "/", "Gundam"},
                {"TC-ROLE-002", "/catalog", ""},
                {"TC-ROLE-003", "/catalog?keyword=Gundam", "Gundam"},
                {"TC-ROLE-004", "/product/3", ""},
                {"TC-SHOP-001", "/", ""},
                {"TC-SHOP-002", "/catalog", ""}
        };
    }

    @Test(dataProvider = "guestPublicRoutes")
    public void testGuestCanViewPublicPages(String tcId, String path, String expectedKeyword) {
        open(path);
        String url = driver.getCurrentUrl();
        String body = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();

        Assert.assertFalse(url.contains("/auth/login"), tcId + ": Guest không bị ép login khi mở " + path);
        Assert.assertFalse(body.contains("Whitelabel Error Page"), tcId + ": Trang không được lỗi 500/404");
        if (!expectedKeyword.isEmpty()) {
            Assert.assertTrue(body.toLowerCase().contains(expectedKeyword.toLowerCase()),
                    tcId + ": Nội dung trang phải chứa '" + expectedKeyword + "'");
        }
    }

    @DataProvider(name = "guestProtectedRoutes")
    public Object[][] guestProtectedRoutes() {
        return new Object[][]{
                {"TC-ROLE-005", "/checkout"},
                {"TC-ROLE-006", "/orders"},
                {"TC-ROLE-007", "/account/profile"},
                {"TC-ROLE-008", "/admin/products"},
                {"TC-SEC-001", "/admin/categories"},
                {"TC-SEC-004", "/admin/accounts"},
                {"TC-SEC-005", "/admin/invoices"},
                {"TC-SEC-006", "/admin/reports"}
        };
    }

    @Test(dataProvider = "guestProtectedRoutes")
    public void testGuestRedirectedToLogin(String tcId, String path) {
        open(path);
        wait.until(ExpectedConditions.urlContains("/auth/login"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                tcId + ": Guest truy cập " + path + " phải bị chuyển về /auth/login");
    }

    @Test(description = "TC-ROLE-009: Kiểm tra Guest gọi POST /cart/add có bị chặn hay không")
    public void testGuestPostCartAddBlocked() throws Exception {
        URL url = new URL(baseUrl + "/cart/add?productId=3&quantity=1");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setInstanceFollowRedirects(false);
        int status = conn.getResponseCode();
        String location = conn.getHeaderField("Location");

        boolean blocked = (status == 401 || status == 403)
                || (status >= 300 && status < 400 && location != null && location.contains("/auth/login"));

        Assert.assertTrue(blocked,
                "TC-ROLE-009: Theo yêu cầu Guest chỉ xem, POST /cart/add phải bị chặn hoặc redirect /auth/login (thực tế HTTP "
                        + status + ", Location=" + location + ")");
    }

    @DataProvider(name = "loginScenarios")
    public Object[][] loginScenarios() {
        return new Object[][]{
                {"TC-AUTH-001", "admin", "123456", true},
                {"TC-AUTH-002", "admin@devhobby.vn", "123456", true},
                {"TC-AUTH-003", "ADMIN@DEVHOBBY.VN", "123456", true},
                {"TC-AUTH-005", "admin", "wrong_pass", false},
                {"TC-AUTH-006", "ghost_user_999", "123456", false},
                {"TC-AUTH-007", "locked_user", "123456", false},
                {"TC-ROLE-016", "locked_user", "123456", false}
        };
    }

    @Test(dataProvider = "loginScenarios")
    public void testLoginMatrix(String tcId, String user, String pass, boolean shouldSuccess) {
        loginAs(user, pass);
        if (shouldSuccess) {
            wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));
            Assert.assertFalse(driver.getCurrentUrl().contains("/auth/login"),
                    tcId + ": Đăng nhập hợp lệ phải rời trang login");
        } else {
            Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                    tcId + ": Tài khoản sai/bị khóa phải ở lại trang /auth/login");
        }
    }

    @DataProvider(name = "customerBlockedAdminRoutes")
    public Object[][] customerBlockedAdminRoutes() {
        return new Object[][]{
                {"TC-ROLE-012", "/admin/accounts"},
                {"TC-PROD-002", "/admin/products"},
                {"TC-CAT-002", "/admin/categories"},
                {"TC-INV-002", "/admin/invoices"},
                {"TC-REP-002", "/admin/reports"}
        };
    }

    @Test(dataProvider = "customerBlockedAdminRoutes")
    public void testCustomerBlockedFromAdmin(String tcId, String adminPath) {
        loginAs("customer1", "123456");
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));

        open(adminPath);
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/auth/access-denied") || currentUrl.contains("/auth/login")
                        || !currentUrl.contains(adminPath),
                tcId + ": CUSTOMER không được phép truy cập " + adminPath + " (URL hiện tại: " + currentUrl + ")");
    }

    @DataProvider(name = "adminAllowedRoutes")
    public Object[][] adminAllowedRoutes() {
        return new Object[][]{
                {"TC-ROLE-013", "/admin/products"},
                {"TC-ROLE-014-CAT", "/admin/categories"},
                {"TC-ROLE-014-ACC", "/admin/accounts"},
                {"TC-ROLE-014-INV", "/admin/invoices"},
                {"TC-ROLE-014-REP", "/admin/reports"}
        };
    }

    @Test(dataProvider = "adminAllowedRoutes")
    public void testAdminAccessAllowed(String tcId, String adminPath) {
        loginAs("admin", "123456");
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));

        open(adminPath);
        Assert.assertTrue(driver.getCurrentUrl().contains(adminPath),
                tcId + ": ADMIN phải truy cập được " + adminPath);
        String body = driver.findElement(By.tagName("body")).getText();
        Assert.assertFalse(body.contains("Whitelabel Error Page"), tcId + ": Không được lỗi server");
    }

    @Test(description = "TC-ROLE-017: Đăng xuất xóa session và chặn truy cập lại trang bảo vệ")
    public void testLogoutClearsSession() {
        loginAs("customer1", "123456");
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));

        open("/auth/logout");
        open("/orders");
        wait.until(ExpectedConditions.urlContains("/auth/login"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"),
                "TC-ROLE-017: Sau khi logout mở /orders phải chuyển về /auth/login");
    }

    @Test(description = "TC-ROLE-011: CUSTOMER không xem được hóa đơn không thuộc về mình")
    public void testCustomerCannotViewOthersOrder() {
        loginAs("customer1", "123456");
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));

        open("/orders/999999");
        String url = driver.getCurrentUrl();
        String body = driver.findElement(By.tagName("body")).getText();
        Assert.assertTrue(url.contains("/auth/access-denied") || url.contains("/orders")
                        || body.contains("Không tìm thấy") || body.contains("từ chối"),
                "TC-ROLE-011: Không được lộ chi tiết đơn hàng lạ");
    }

    @Test(description = "TC-REP-PDF: Kiểm tra endpoint xuất PDF báo cáo doanh thu trả về application/pdf")
    public void testAdminExportReportPdf() throws Exception {
        loginAs("admin", "123456");
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));

        Cookie jsession = driver.manage().getCookieNamed("JSESSIONID");
        URL url = new URL(baseUrl + "/admin/reports/export/pdf");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        if (jsession != null) {
            conn.setRequestProperty("Cookie", "JSESSIONID=" + jsession.getValue());
        }
        Assert.assertEquals(conn.getResponseCode(), 200, "HTTP status xuất PDF phải là 200");
        Assert.assertTrue(conn.getContentType() != null && conn.getContentType().contains("application/pdf"),
                "Content-Type phải là application/pdf");
    }
}