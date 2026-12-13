package com.devhobby.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductDetailPage extends BasePage {
    // product.stock = "Kho", product.category = "Danh mục", product.buy_now, product.related
    private static final By STOCK    = By.xpath("//*[contains(normalize-space(),'Kho')]");
    private static final By CATEGORY = By.xpath("//*[contains(normalize-space(),'Danh mục')]");
    private static final By BUY_NOW  = By.xpath("//button[contains(normalize-space(),'Mua ngay')] | //a[contains(normalize-space(),'Mua ngay')]");
    private static final By RELATED  = By.xpath("//*[contains(normalize-space(),'Sản phẩm cùng danh mục')]");
    private static final By HEADING  = By.cssSelector("h1");

    public ProductDetailPage(WebDriver driver) { super(driver); }

    public String productName()          { return find(HEADING).getText().trim(); }
    public boolean stockInfoShown()      { return isPresent(STOCK); }
    public boolean categoryShown()       { return isPresent(CATEGORY); }
    public boolean buyNowAvailable()     { return isPresent(BUY_NOW); }
    public boolean relatedSectionShown() { return isPresent(RELATED); }
}
