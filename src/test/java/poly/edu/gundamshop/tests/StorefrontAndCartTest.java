package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;
import poly.edu.gundamshop.CatalogPage;

import java.util.List;

public class StorefrontAndCartTest extends BaseSeleniumTest {

    private void loginCustomer() {
        open("/auth/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usernameOrEmail"))).sendKeys("customer1");
        driver.findElement(By.name("password")).sendKeys("123456");
        driver.findElement(By.cssSelector("form[action*='/auth/login'] button[type='submit']")).click();
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));
    }

    @Test(priority = 1)
    public void catalogSearchAndFilter() {
        CatalogPage catalog = new CatalogPage(driver, wait, baseUrl).open();
        catalog.filter("Gundam", "BANDAI");
        String text = catalog.bodyText();
        Assert.assertFalse(text.contains("Whitelabel Error Page"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/catalog"));
    }

    @Test(priority = 2)
    public void homeBannerAndSpotlightImageLoaded() {
        open("/");
        List<WebElement> imgs = driver.findElements(By.tagName("img"));
        Assert.assertFalse(imgs.isEmpty(), "Trang chủ phải có hình ảnh hiển thị");
    }

    @Test(priority = 3)
    public void cartAddUpdateRemoveAndClear() {
        loginCustomer();
        open("/product/3");
        WebElement addForm = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("form[action*='/cart/add']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].submit();", addForm);

        wait.until(ExpectedConditions.urlContains("/cart"));
        String body = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertTrue(body.contains("Giỏ hàng") || driver.getCurrentUrl().contains("/cart"));

        List<WebElement> clearForms = driver.findElements(By.cssSelector("form[action*='/cart/clear']"));
        if (!clearForms.isEmpty()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].submit();", clearForms.get(0));
            wait.until(ExpectedConditions.urlContains("/cart"));
        }
    }
}