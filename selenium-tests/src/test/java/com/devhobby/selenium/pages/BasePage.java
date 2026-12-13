package com.devhobby.selenium.pages;

import com.devhobby.selenium.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Lớp cha cho mọi Page Object: thao tác dùng chung + locator thanh điều hướng.
 * Nhãn lấy từ messages_vi.properties (nav.*, auth.*).
 */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected static final By NAV_HOME    = By.xpath("//nav//a[normalize-space()='Trang chủ']");
    protected static final By NAV_CATALOG = By.xpath("//nav//a[normalize-space()='Sản phẩm']");
    protected static final By NAV_CART    = By.xpath("//nav//a[contains(normalize-space(),'Giỏ hàng')]");
    protected static final By NAV_LOGIN   = By.xpath("//nav//a[normalize-space()='Đăng nhập']");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeout()));
    }

    protected void open(String url) {
        driver.get(url);
    }

    protected WebElement find(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected List<WebElement> findAll(By by) {
        return driver.findElements(by);
    }

    protected void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    protected void type(By by, String text) {
        WebElement e = find(by);
        e.clear();
        e.sendKeys(text);
    }

    public boolean isPresent(By by) {
        return !driver.findElements(by).isEmpty();
    }

    public boolean isDisplayed(By by) {
        try {
            return driver.findElement(by).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean pageContainsText(String text) {
        try {
            return wait.until(d -> d.getPageSource().contains(text));
        } catch (Exception e) {
            return false;
        }
    }

    public String currentUrl() { return driver.getCurrentUrl(); }
    public String title()      { return driver.getTitle(); }

    public CatalogPage goToCatalogViaNav() { click(NAV_CATALOG); return new CatalogPage(driver); }
    public CartPage goToCartViaNav()       { click(NAV_CART);    return new CartPage(driver); }
    public LoginPage goToLoginViaNav()     { click(NAV_LOGIN);   return new LoginPage(driver); }
    public HomePage goToHomeViaNav()       { click(NAV_HOME);    return new HomePage(driver); }

    public boolean navbarIsComplete() {
        return isPresent(NAV_HOME) && isPresent(NAV_CATALOG) && isPresent(NAV_CART);
    }
}
