package poly.edu.gundamshop;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class CatalogPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public CatalogPage(WebDriver driver, WebDriverWait wait, String baseUrl) {
        this.driver = driver;
        this.wait = wait;
        this.baseUrl = baseUrl;
    }

    public CatalogPage open() {
        driver.get(baseUrl + "/catalog");
        return this;
    }

    public CatalogPage filter(String keyword, String categoryId) {
        String kw = keyword != null ? URLEncoder.encode(keyword, StandardCharsets.UTF_8) : "";
        String cat = categoryId != null ? URLEncoder.encode(categoryId, StandardCharsets.UTF_8) : "";
        driver.get(baseUrl + "/catalog?keyword=" + kw + "&categoryId=" + cat);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body")));
        return this;
    }

    public String bodyText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body"))).getText();
    }
}