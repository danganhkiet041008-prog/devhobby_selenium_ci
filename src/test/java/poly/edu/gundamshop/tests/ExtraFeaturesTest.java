package poly.edu.gundamshop.tests;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;

import java.util.List;

public class ExtraFeaturesTest extends BaseSeleniumTest {

    private void loginAs(String username, String password) {
        open("/auth/login");
        WebElement userInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usernameOrEmail")));
        userInput.clear();
        userInput.sendKeys(username);

        WebElement passInput = driver.findElement(By.name("password"));
        passInput.clear();
        passInput.sendKeys(password);

        driver.findElement(By.cssSelector("form[action*='/auth/login'] button[type='submit']")).click();
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));
    }

    @Test(priority = 1, description = "TC_I18N_01: Chuyển đổi ngôn ngữ Tiếng Anh và Tiếng Việt")
    public void testSwitchLanguageEnAndVi() {
        open("/?lang=en");
        String bodyEn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertTrue(bodyEn.contains("Explore All Kits"),
                "Trang chủ tiếng Anh phải hiển thị 'Explore All Kits'");

        open("/?lang=vi");
        String bodyVi = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertTrue(bodyVi.contains("Khám phá kho kit"),
                "Trang chủ tiếng Việt phải hiển thị 'Khám phá kho kit'");
    }

    @Test(priority = 2, description = "TC_SEARCH_01: Tìm kiếm nhanh từ thanh header")
    public void testHeaderSearchKeyword() {
        open("/");
        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/catalog'] input[name='keyword']")));
        searchInput.clear();
        searchInput.sendKeys("Gundam");
        searchInput.submit();

        wait.until(ExpectedConditions.urlContains("/catalog"));
        Assert.assertTrue(driver.getCurrentUrl().contains("keyword=Gundam"),
                "URL sau khi tìm kiếm phải chứa keyword=Gundam");
    }

    @Test(priority = 3, description = "TC_NEWS_01: Xem danh sách tin tức và chi tiết bài viết")
    public void testNewsAndArticleDetail() {
        open("/news");
        String newsBody = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertFalse(newsBody.contains("Whitelabel Error Page"), "Trang /news không được lỗi");

        open("/news/article?id=pg-unleashed");
        String articleBody = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertFalse(articleBody.contains("Whitelabel Error Page"), "Trang chi tiết bài viết không được lỗi");
        Assert.assertTrue(articleBody.length() > 100, "Nội dung bài viết phải được hiển thị");
    }

    @Test(priority = 4, description = "TC_CONTACT_01: Gửi form Liên hệ hợp lệ")
    public void testSubmitContactForm() {
        open("/contact");
        WebElement form = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/contact']")));

        form.findElement(By.name("fullName")).sendKeys("Nguyen Van Test");
        form.findElement(By.name("phone")).sendKeys("0909123456");
        form.findElement(By.name("email")).sendKeys("testcontact@example.com");
        form.findElement(By.name("subject")).sendKeys("Hỏi thông tin mô hình PG");
        form.findElement(By.name("message")).sendKeys("Shop cho mình hỏi mẫu PG Unleashed còn hàng không ạ?");

        form.findElement(By.cssSelector("button[type='submit']")).click();

        String body = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertFalse(body.contains("Whitelabel Error Page"), "Gửi form liên hệ không được lỗi server");
    }

    @Test(priority = 5, description = "TC_PREORDER_01: Gửi yêu cầu Đặt trước (Pre-order)")
    public void testSubmitPreorderForm() {
        open("/preorder");
        WebElement form = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/preorder']")));

        form.findElement(By.name("productTitle")).sendKeys("MGEX Strike Freedom Gundam");
        form.findElement(By.name("fullName")).sendKeys("Tran Thi Test");

        WebElement qty = form.findElement(By.name("quantity"));
        qty.clear();
        qty.sendKeys("2");

        form.findElement(By.name("phone")).sendKeys("0912345678");
        form.findElement(By.name("email")).sendKeys("preorder@example.com");
        form.findElement(By.name("note")).sendKeys("Giao hàng giờ hành chính");

        form.findElement(By.cssSelector("button[type='submit']")).click();

        String body = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertFalse(body.contains("Whitelabel Error Page"), "Gửi form pre-order không được lỗi server");
    }

    @Test(priority = 6, description = "TC_FORGOT_01: Kiểm tra giao diện Quên mật khẩu / OTP")
    public void testForgotPasswordUiElements() {
        open("/auth/forgot-password");
        String url = driver.getCurrentUrl();
        if (url.contains("/auth/forgot-password")) {
            Assert.assertTrue(driver.findElements(By.id("fpUsername")).size() > 0
                            || driver.findElements(By.id("otpUsername")).size() > 0,
                    "Trang quên mật khẩu phải có ô nhập tài khoản");
        } else {
            open("/auth/login");
            Assert.assertTrue(driver.findElements(By.id("loginCard")).size() > 0,
                    "Trang đăng nhập phải hiển thị loginCard");
        }
    }

    @Test(priority = 7, description = "TC_PWD_01: Đổi mật khẩu với xác nhận mật khẩu không khớp")
    public void testChangePasswordMismatchValidation() {
        loginAs("customer1", "123456");
        open("/account/change-password");

        WebElement form = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/account/change-password']")));

        form.findElement(By.name("currentPassword")).sendKeys("123456");
        form.findElement(By.name("newPassword")).sendKeys("NewPass@123");
        form.findElement(By.name("confirmPassword")).sendKeys("KhacPass@123");
        form.findElement(By.cssSelector("button[type='submit']")).click();

        String body = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertTrue(driver.getCurrentUrl().contains("/account/change-password"),
                "Khi mật khẩu xác nhận không khớp phải giữ lại ở trang đổi mật khẩu");
        Assert.assertFalse(body.contains("Whitelabel Error Page"), "Không được văng lỗi 500");
    }

    @Test(priority = 8, description = "TC_VOUCHER_01: Kiểm tra ô nhập mã giảm giá tại trang Checkout")
    public void testCheckoutVoucherUiVisible() {
        loginAs("customer1", "123456");
        open("/catalog");

        List<WebElement> addButtons = driver.findElements(By.cssSelector("form[action*='/cart/add'] button[type='submit']"));
        if (!addButtons.isEmpty()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addButtons.get(0));
            open("/checkout");

            if (driver.getCurrentUrl().contains("/checkout")) {
                List<WebElement> voucherInputs = driver.findElements(By.id("checkoutVoucherInput"));
                Assert.assertFalse(voucherInputs.isEmpty(),
                        "Trang /checkout phải hiển thị ô nhập mã giảm giá #checkoutVoucherInput");
            }
        }
    }
}