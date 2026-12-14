package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;
import poly.edu.gundamshop.LoginPage;
import poly.edu.gundamshop.RegisterPage;

public class AuthAndRoleTest extends BaseSeleniumTest {

    @Test(groups = {"smoke", "auth"}, description = "TC-ROLE-001..004: Guest xem được các trang công khai")
    public void guestCanViewPublicPages() {
        String[] publicPaths = {"/", "/catalog", "/product/1", "/news", "/contact", "/preorder"};
        for (String path : publicPaths) {
            open(path);
            String title = driver.getTitle();
            Assert.assertNotNull(title);
            Assert.assertFalse(driver.getPageSource().contains("Whitelabel Error Page"), "Lỗi trang tại " + path);
        }
    }

    @DataProvider(name = "protectedRoutes")
    public Object[][] protectedRoutes() {
        return new Object[][]{{"/checkout"}, {"/orders"}, {"/account/profile"}, {"/admin/products"}, {"/admin/reports"}};
    }

    @Test(dataProvider = "protectedRoutes", groups = {"auth", "security"}, description = "TC-ROLE-005..008: Guest bị chặn và chuyển về /auth/login")
    public void guestRedirectedToLoginOnProtectedRoutes(String route) {
        open(route);
        waitUrlContains("/auth/login");
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"));
    }

    @Test(groups = {"smoke", "auth"}, description = "TC-AUTH-001: Đăng nhập ADMIN thành công")
    public void adminLoginSuccess() {
        new LoginPage(driver).login(baseUrl, "admin", "123456");
        wait.until(d -> !d.getCurrentUrl().contains("/auth/login"));
        open("/admin/products");
        Assert.assertTrue(driver.getCurrentUrl().contains("/admin/products"));
    }

    @Test(groups = {"auth"}, description = "TC-AUTH-002: Đăng nhập bằng Email (không phân biệt hoa thường)")
    public void loginWithEmailCaseInsensitive() {
        new LoginPage(driver).login(baseUrl, "ADMIN@DEVHOBBY.VN", "123456");
        wait.until(d -> !d.getCurrentUrl().contains("/auth/login"));
        open("/account/profile");
        Assert.assertTrue(driver.getCurrentUrl().contains("/account/profile"));
    }

    @Test(groups = {"auth"}, description = "TC-AUTH-005 & TC-AUTH-007: Sai mật khẩu hoặc tài khoản bị khóa bị từ chối")
    public void invalidAndLockedLoginRejected() {
        LoginPage lp = new LoginPage(driver);
        lp.login(baseUrl, "admin", "sai-mat-khau");
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"));

        lp.login(baseUrl, "locked_user", "123456");
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"));
    }

    @Test(groups = {"auth"}, description = "TC-AUTH-010: Đăng ký tài khoản CUSTOMER mới và đăng nhập được")
    public void registerNewCustomerAndLogin() {
        String uname = "seluser" + System.currentTimeMillis();
        new RegisterPage(driver).register(baseUrl, uname, "123456", "Selenium Tester", uname + "@test.vn", "0584477051");
        waitUrlContains("/auth/login");

        new LoginPage(driver).login(baseUrl, uname, "123456");
        wait.until(d -> !d.getCurrentUrl().contains("/auth/login"));
        open("/account/profile");
        Assert.assertTrue(driver.getPageSource().contains(uname));
    }

    @Test(groups = {"auth", "security"}, description = "TC-ROLE-012: CUSTOMER bị chặn khi truy cập khu vực /admin")
    public void customerBlockedFromAdminRoutes() {
        new LoginPage(driver).login(baseUrl, "customer1", "123456");
        wait.until(d -> !d.getCurrentUrl().contains("/auth/login"));

        open("/admin/reports");
        waitUrlContains("/auth/access-denied");
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/access-denied"));
    }

    @Test(groups = {"auth"}, description = "TC-ROLE-017: Đăng xuất xóa session và chặn lại /orders")
    public void logoutClearsSession() {
        new LoginPage(driver).login(baseUrl, "customer1", "123456");
        wait.until(d -> !d.getCurrentUrl().contains("/auth/login"));
        open("/auth/logout");
        open("/orders");
        waitUrlContains("/auth/login");
        Assert.assertTrue(driver.getCurrentUrl().contains("/auth/login"));
    }
}