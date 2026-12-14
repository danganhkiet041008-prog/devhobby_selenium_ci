package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;
import poly.edu.gundamshop.CatalogPage;

public class StorefrontAndCartTest extends BaseSeleniumTest {

    @Test(groups = {"smoke", "shop"}, description = "TC-SHOP-001 & Banner: Trang chủ không lỗi i18n và ảnh Spotlight load thành công")
    public void homeBannerAndSpotlightImageLoaded() {
        open("/");
        String src = driver.getPageSource();
        Assert.assertFalse(src.contains("??home.explore"), "Lỗi thiếu key i18n ??home.explore??");

        WebElement img = waitVisible(By.id("heroSpotlightImg"));
        Boolean loaded = (Boolean) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].complete && arguments[0].naturalWidth > 0;", img);
        Assert.assertTrue(Boolean.TRUE.equals(loaded), "Ảnh Spotlight banner chưa load được");
    }

    @Test(groups = {"shop"}, description = "TC-SHOP-006..016: Tìm kiếm và lọc danh mục/giá trên Catalog")
    public void catalogSearchAndFilter() {
        CatalogPage cp = new CatalogPage(driver);
        cp.filter(baseUrl, "BANDAI", "Gundam", "400000", "7000000");
        Assert.assertTrue(driver.getCurrentUrl().contains("categoryId=BANDAI"));
        Assert.assertTrue(driver.getPageSource().contains("Gundam"));

        cp.filter(baseUrl, "", "xyz-khong-ton-tai", "", "");
        Assert.assertFalse(driver.getPageSource().contains("Whitelabel Error Page"));
    }

    @Test(groups = {"shop", "cart"}, description = "TC-CART-001..023: Thêm sản phẩm, cập nhật số lượng, xóa và dọn giỏ hàng")
    public void cartAddUpdateRemoveAndClear() {
        open("/product/3");
        WebElement qtyInput = waitVisible(By.id("detailQtyInput"));
        qtyInput.clear();
        qtyInput.sendKeys("2");
        driver.findElement(By.cssSelector("form[action*='/cart/add'] button[type='submit']")).click();

        waitUrlContains("/cart");
        Assert.assertTrue(driver.getPageSource().contains("RG 1/144 Star Build Strike Gundam")
                || driver.getPageSource().contains("Star Build Strike"));

        // Cập nhật số lượng lên 3
        WebElement cartQty = waitVisible(By.cssSelector("form[action*='/cart/update'] input[name='quantity']"));
        cartQty.clear();
        cartQty.sendKeys("3");
        driver.findElement(By.cssSelector("form[action*='/cart/update'] button[type='submit']")).click();
        waitUrlContains("/cart");
        Assert.assertEquals(driver.findElement(By.cssSelector("form[action*='/cart/update'] input[name='quantity']")).getAttribute("value"), "3");

        // Xóa toàn bộ giỏ hàng
        driver.findElement(By.cssSelector("form[action*='/cart/clear'] button[type='submit']")).click();
        waitUrlContains("/cart");
        Assert.assertTrue(driver.findElements(By.cssSelector("form[action*='/cart/update']")).isEmpty());
    }
}