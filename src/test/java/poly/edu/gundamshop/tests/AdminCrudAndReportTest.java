package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;
import poly.edu.gundamshop.LoginPage;

public class AdminCrudAndReportTest extends BaseSeleniumTest {

    @BeforeMethod(alwaysRun = true)
    public void loginAsAdmin() {
        new LoginPage(driver).login(baseUrl, "admin", "123456");
        wait.until(d -> !d.getCurrentUrl().contains("/auth/login"));
    }

    @Test(groups = {"admin"}, description = "TC-CAT-003 & TC-CAT-014: Admin thêm và xóa danh mục thử nghiệm")
    public void adminCreateAndDeleteCategory() {
        String catId = "SEL_" + (System.currentTimeMillis() % 100000);
        open("/admin/categories");
        waitVisible(By.name("id")).sendKeys(catId);
        driver.findElement(By.name("name")).sendKeys("Danh Muc Selenium");
        driver.findElement(By.name("description")).sendKeys("Test tu dong bang TestNG");
        driver.findElement(By.cssSelector("form[action*='/admin/categories/save'] button[type='submit']")).click();

        waitUrlContains("/admin/categories");
        Assert.assertTrue(driver.getPageSource().contains(catId));

        driver.findElement(By.cssSelector("form[action*='/admin/categories/delete/" + catId + "'] button[type='submit']")).click();
        waitUrlContains("/admin/categories");
        Assert.assertFalse(driver.getPageSource().contains("Danh Muc Selenium"));
    }

    @Test(groups = {"admin"}, description = "TC-PROD-001 & TC-ACC-001 & TC-INV-001: Kiểm tra các màn hình quản trị")
    public void adminScreensAccessible() {
        open("/admin/products");
        Assert.assertTrue(driver.getPageSource().contains("PG Unleashed"));

        open("/admin/accounts");
        Assert.assertTrue(driver.getPageSource().contains("customer1"));

        open("/admin/invoices");
        Assert.assertTrue(driver.getCurrentUrl().contains("/admin/invoices"));
    }

    @Test(groups = {"smoke", "admin"}, description = "TC-REP-001: Kiểm tra Dashboard biểu đồ thống kê & nút Export PDF")
    public void adminReportsDashboardChartsRendered() {
        open("/admin/reports");
        waitVisible(By.id("revenueCategoryChart"));
        waitVisible(By.id("orderStatusChart"));
        Assert.assertTrue(driver.getPageSource().contains("/admin/reports/export/pdf"));
    }
}