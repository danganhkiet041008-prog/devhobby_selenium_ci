package com.devhobby.selenium.pages;

import com.devhobby.selenium.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    // home.hero_title, home.featured, home.commit_1_title, home.commit_3_title
    private static final By HERO_TITLE = By.xpath("//*[contains(normalize-space(),'Kho Mô Hình Gundam Chính Hãng')]");
    private static final By FEATURED   = By.xpath("//*[contains(normalize-space(),'Sản phẩm nổi bật')]");
    private static final By COMMIT_1   = By.xpath("//*[contains(normalize-space(),'Chính hãng Bandai')]");
    private static final By COMMIT_3   = By.xpath("//*[contains(normalize-space(),'Giao hàng chống sốc')]");
    private static final By BRAND      = By.xpath("//*[contains(normalize-space(),'DEVHOBBY')]");

    public HomePage(WebDriver driver) { super(driver); }

    public HomePage open() {
        open(Config.url("path.home"));
        return this;
    }

    public boolean heroVisible()        { return isDisplayed(HERO_TITLE); }
    public boolean featuredVisible()    { return isPresent(FEATURED); }
    public boolean commitmentsVisible() { return isPresent(COMMIT_1) && isPresent(COMMIT_3); }
    public boolean brandVisible()       { return isPresent(BRAND); }
}
