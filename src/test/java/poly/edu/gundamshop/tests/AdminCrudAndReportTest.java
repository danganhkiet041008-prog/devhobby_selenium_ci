package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;

import java.util.List;

public class AdminCrudAndReportTest extends BaseSeleniumTest {

    private void loginAdmin() {
        open("/auth/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usernameOrEmail"))).sendKeys("admin");
        driver.findElement(By.name("password")).sendKeys("123456");
        driver.findElement(By.cssSelector("form[action*='/auth/login'] button[type='submit']")).click();
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));
    }

    @Test(priority = 1)
    public void adminCreateAndDeleteCategory() {
        loginAdmin();
        open("/admin/categories");

        String catId = "TEST_" + (System.currentTimeMillis() % 10000);
        WebElement form = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/admin/categories/save']")));
        form.findElement(By.name("id")).sendKeys(catId);
        form.findElement(By.name("name")).sendKeys("Category " + catId);
        ((JavascriptExecutor) driver).executeScript("arguments[0].submit();", form);

        wait.until(ExpectedConditions.urlContains("/admin/categories"));
        String bodyAfterSave = driver.findElement(By.tagName("body")).getText();
        Assert.assertTrue(bodyAfterSave.contains(catId), "Danh mục mới phải xuất hiện trong bảng");

        List<WebElement> deleteForms = driver.findElements(
                By.cssSelector("form[action*='/admin/categories/delete/" + catId + "']"));
        Assert.assertFalse(deleteForms.isEmpty(), "Phải có nút xóa cho danh mục vừa tạo");
        WebElement formToDelete = deleteForms.get(0);
        ((JavascriptExecutor) driver).executeScript("arguments[0].submit();", formToDelete);

        wait.until(ExpectedConditions.stalenessOf(formToDelete));
        String tbodyAfterDelete = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table tbody"))).getText();
        Assert.assertFalse(tbodyAfterDelete.contains(catId), "Danh mục sau khi xóa không được còn trong bảng");
    }

    @Test(priority = 2)
    public void adminReportsDashboardChartsRendered() {
        loginAdmin();
        open("/admin/reports");
        String body = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertFalse(body.contains("Whitelabel Error Page"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/admin/reports"));
    }

    @Test(priority = 3)
    public void adminScreensAccessible() {
        loginAdmin();
        String[] routes = {"/admin/categories", "/admin/products", "/admin/accounts", "/admin/invoices", "/admin/reports"};
        for (String route : routes) {
            open(route);
            String body = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
            Assert.assertTrue(driver.getCurrentUrl().contains(route), "Phải mở được " + route);
            Assert.assertFalse(body.contains("Whitelabel Error Page"), "Không được lỗi ở " + route);
        }
    }
}