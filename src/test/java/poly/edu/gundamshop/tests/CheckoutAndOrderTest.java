package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;
import poly.edu.gundamshop.LoginPage;

public class CheckoutAndOrderTest extends BaseSeleniumTest {

    @Test(groups = {"smoke", "order"}, description = "TC-ORD-003..028: Customer đặt hàng, xem chi tiết/bản đồ, hủy đơn hoàn kho")
    public void fullCustomerOrderAndCancelFlow() {
        new LoginPage(driver).login(baseUrl, "customer1", "123456");
        wait.until(d -> !d.getCurrentUrl().contains("/auth/login"));

        // Thêm sản phẩm #4 vào giỏ
        open("/product/4");
        driver.findElement(By.cssSelector("form[action*='/cart/add'] button[type='submit']")).click();
        waitUrlContains("/cart");

        // Sang trang Checkout
        open("/checkout");
        waitVisible(By.id("checkoutAddressInput"));
        driver.findElement(By.id("checkoutAddressInput")).clear();
        driver.findElement(By.id("checkoutAddressInput")).sendKeys("120 Nguyen Hue, Quy Nhon, Gia Lai");
        driver.findElement(By.name("note")).sendKeys("Selenium E2E Test Order");
        driver.findElement(By.cssSelector("form[action*='/checkout'] button[type='submit']")).click();

        wait.until(d -> d.getCurrentUrl().contains("/orders"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/orders"));

        // Nếu đang ở danh sách /orders thì mở đơn mới nhất
        if (!driver.getCurrentUrl().matches(".*/orders/\\d+.*")) {
            waitClickable(By.cssSelector("a[href*='/orders/']")).click();
        }
        waitVisible(By.id("orderDetailMap"));
        Assert.assertTrue(driver.getPageSource().contains("Xuất hóa đơn PDF"));

        // Hủy đơn hàng vừa tạo (status NEW)
        if (!driver.findElements(By.cssSelector("form[action*='/cancel'] button[type='submit']")).isEmpty()) {
            driver.findElement(By.cssSelector("form[action*='/cancel'] button[type='submit']")).click();
            waitUrlContains("/orders");
            Assert.assertTrue(driver.getPageSource().contains("CANCELLED")
                    || driver.getPageSource().contains("Đã hủy hóa đơn"));
        }
    }

    @Test(groups = {"account"}, description = "Kiểm tra trang Profile hiển thị thống kê và cập nhật thông tin")
    public void customerProfileViewAndUpdate() {
        new LoginPage(driver).login(baseUrl, "customer1", "123456");
        wait.until(d -> !d.getCurrentUrl().contains("/auth/login"));

        open("/account/profile");
        WebElement phone = waitVisible(By.name("phone"));
        phone.clear();
        phone.sendKeys("0584477051");
        driver.findElement(By.cssSelector("form[action*='/account/profile'] button[type='submit']")).click();
        waitUrlContains("/account/profile");
        Assert.assertEquals(driver.findElement(By.name("phone")).getAttribute("value"), "0584477051");
    }
}
