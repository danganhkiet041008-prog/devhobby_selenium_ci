package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;

public class ShopCartAndOrderSuiteTest extends BaseSeleniumTest {

    @DataProvider(name = "catalogSearchFilterCases")
    public Object[][] catalogSearchFilterCases() {
        return new Object[][]{
                {"TC-SHOP-006", "/catalog?keyword=Gundam", true},
                {"TC-SHOP-008", "/catalog?keyword=gUnDaM", true},
                {"TC-SHOP-009", "/catalog?keyword=xyz-no-product-999", false},
                {"TC-SHOP-011", "/catalog?category=BANDAI", true},
                {"TC-SHOP-012", "/catalog?category=3RD_PARTY", true},
                {"TC-SHOP-013", "/catalog?category=TOKUSATSU", true},
                {"TC-SHOP-014", "/catalog?category=TOOLS", true},
                {"TC-SHOP-016", "/catalog?minPrice=400000&maxPrice=1000000", true},
                {"TC-SHOP-020", "/catalog?minPrice=2000000&maxPrice=500000", false},
                {"TC-SHOP-028", "/catalog?page=0", true},
                {"TC-SHOP-030", "/catalog?page=9999", false}
        };
    }

    @Test(dataProvider = "catalogSearchFilterCases")
    public void testCatalogSearchAndFilter(String tcId, String queryUrl, boolean expectNonError) {
        open(queryUrl);
        String body = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
        Assert.assertFalse(body.contains("Whitelabel Error Page"),
                tcId + ": Trang catalog không được lỗi server với query " + queryUrl);
        if (expectNonError) {
            Assert.assertTrue(driver.getCurrentUrl().contains("/catalog"), tcId + ": Phải ở trang /catalog");
        }
    }
}