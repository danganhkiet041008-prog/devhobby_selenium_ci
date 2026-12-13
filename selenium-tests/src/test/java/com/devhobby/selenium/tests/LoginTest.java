package com.devhobby.selenium.tests;

import com.devhobby.selenium.config.Config;
import com.devhobby.selenium.core.BaseTest;
import com.devhobby.selenium.pages.HomePage;
import com.devhobby.selenium.pages.LoginPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(groups = {"smoke"}, description = "TC_AUTH_01 - Mở trang đăng nhập từ navbar")
    public void loginPageOpensFromNavbar() {
        LoginPage login = new HomePage(driver()).open().goToLoginViaNav();
        Assert.assertTrue(login.formDisplayed(), "Form đăng nhập không hiển thị");
    }

    @Test(groups = {"regression"}, description = "TC_AUTH_02 - Đăng nhập để trống thông tin bị chặn")
    public void emptyCredentialsAreRejected() {
        LoginPage login = new LoginPage(driver()).open();
        login.submit(null, null);
        Assert.assertTrue(login.currentUrl().contains("login") || login.errorShown(),
                "Để trống thông tin nhưng vẫn rời khỏi trang đăng nhập");
        Assert.assertFalse(login.loggedIn(), "Không được đăng nhập khi để trống thông tin");
    }

    @Test(groups = {"regression"}, description = "TC_AUTH_03 - Sai mật khẩu bị từ chối")
    public void wrongPasswordIsRejected() {
        LoginPage login = new LoginPage(driver()).open();
        login.submit("khong_ton_tai@example.com", "SaiMatKhau!123");
        Assert.assertFalse(login.loggedIn(), "Không được đăng nhập với thông tin sai");
        Assert.assertTrue(login.errorShown() || login.currentUrl().contains("login"),
                "Phải báo lỗi hoặc ở lại trang đăng nhập");
    }

    @Test(groups = {"regression"}, description = "TC_AUTH_04 - Đăng nhập thành công với tài khoản hợp lệ")
    public void validLoginSucceeds() {
        String user = Config.get("test.user");
        String pass = Config.get("test.pass");
        if (user.isEmpty() || pass.isEmpty()) {
            throw new SkipException("Chưa cấu hình test.user / test.pass");
        }
        LoginPage login = new LoginPage(driver()).open();
        login.submit(user, pass);
        Assert.assertTrue(login.loggedIn(), "Đăng nhập hợp lệ nhưng không thấy nút 'Đăng xuất'");
    }
}
