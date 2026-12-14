package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;


import java.util.List;

public class StaffAndAdminExtendedTest extends BaseSeleniumTest {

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

    @Test(priority = 1, description = "TC_STAFF_01: Khách chưa đăng nhập bị chặn khỏi trang Staff")
    public void testGuestBlockedFromStaffRoutes() {
        open("/staff/inventory");
        String url = driver.getCurrentUrl();
        Assert.assertTrue(url.contains("/auth/login") || !url.contains("/staff/inventory"),
                "Khách chưa đăng nhập không được truy cập /staff/inventory");
    }

    @Test(priority = 2, description = "TC_STAFF_02: Customer bị chặn khỏi trang Staff")
    public void testCustomerBlockedFromStaffRoutes() {
        loginAs("customer1", "123456");
        open("/staff/orders");
        String body = driver.findElement(By.tagName("body")).getText();
        Assert.assertTrue(!driver.getCurrentUrl().contains("/staff/orders")
                        || body.contains("403")
                        || body.contains("Không có quyền")
                        || driver.getCurrentUrl().contains("/auth/login"),
                "Tài khoản CUSTOMER không được phép vào /staff/orders");
    }

    @Test(priority = 3, description = "TC_STAFF_03: Admin truy cập màn hình Kho & Đơn hàng Staff")
    public void testAdminAccessStaffInventoryAndOrders() {
        loginAs("admin", "123456");

        open("/staff/inventory");
        Assert.assertTrue(driver.getCurrentUrl().contains("/staff/inventory"),
                "Admin phải truy cập được /staff/inventory");
        List<WebElement> adjustForms = driver.findElements(By.cssSelector("form[action*='/staff/inventory/adjust']"));
        Assert.assertFalse(adjustForms.isEmpty(), "Trang kho phải có form điều chỉnh tồn kho");

        open("/staff/orders");
        Assert.assertTrue(driver.getCurrentUrl().contains("/staff/orders"),
                "Admin phải truy cập được /staff/orders");
    }

    @Test(priority = 4, description = "TC_ADMIN_PROMO_01: Tạo mới và bật/tắt mã khuyến mãi")
    public void testAdminCreateAndTogglePromotion() {
        loginAs("admin", "123456");
        open("/admin/promotions");

        String code = "TEST" + (System.currentTimeMillis() % 100000);
        WebElement saveForm = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/admin/promotions/save']")));

        saveForm.findElement(By.name("code")).sendKeys(code);
        List<WebElement> typeSelects = saveForm.findElements(By.name("type"));
        if (!typeSelects.isEmpty() && "select".equalsIgnoreCase(typeSelects.get(0).getTagName())) {
            new Select(typeSelects.get(0)).selectByIndex(0);
        }
        saveForm.findElement(By.name("discountLabel")).sendKeys("10%");
        saveForm.findElement(By.name("title")).sendKeys("Khuyến mãi test tự động " + code);

        List<WebElement> expiresInputs = saveForm.findElements(By.name("expiresAt"));
        if (!expiresInputs.isEmpty()) {
            expiresInputs.get(0).sendKeys("2027-12-31");
        }

        saveForm.findElement(By.cssSelector("button[type='submit']")).click();

        String bodyAfterSave = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertTrue(bodyAfterSave.contains(code),
                "Mã khuyến mãi vừa tạo (" + code + ") phải xuất hiện trong danh sách");

        List<WebElement> toggleForms = driver.findElements(By.cssSelector("form[action*='/admin/promotions/toggle']"));
        if (!toggleForms.isEmpty()) {
            toggleForms.get(0).findElement(By.cssSelector("button[type='submit']")).click();
            String bodyAfterToggle = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
            Assert.assertFalse(bodyAfterToggle.contains("Whitelabel Error Page"), "Toggle khuyến mãi không được lỗi");
        }
    }

    @Test(priority = 5, description = "TC_ADMIN_ART_01: Kiểm tra trang quản lý bài viết Admin")
    public void testAdminArticlesPage() {
        loginAs("admin", "123456");
        open("/admin/articles");

        WebElement form = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/admin/articles/save']")));
        Assert.assertTrue(form.findElements(By.name("title")).size() > 0, "Phải có ô nhập tiêu đề bài viết");
        Assert.assertTrue(form.findElements(By.name("category")).size() > 0, "Phải có ô nhập chuyên mục");
        Assert.assertTrue(form.findElements(By.name("content")).size() > 0, "Phải có ô nhập nội dung");
    }

    @Test(priority = 6, description = "TC_ADMIN_INV_01: Kiểm tra trang quản lý hóa đơn Admin")
    public void testAdminInvoicesPage() {
        loginAs("admin", "123456");
        open("/admin/invoices");

        String body = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertFalse(body.contains("Whitelabel Error Page"), "Trang /admin/invoices không được lỗi");
        List<WebElement> statusSelects = driver.findElements(
                By.cssSelector("form[action*='/admin/invoices/'] select[name='status']"));
        Assert.assertNotNull(statusSelects);
    }
}
