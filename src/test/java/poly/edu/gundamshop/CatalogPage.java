package poly.edu.gundamshop;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class CatalogPage {
    private final WebDriver driver;

    public CatalogPage(WebDriver driver) {
        this.driver = driver;
    }

    public void filter(String baseUrl, String categoryId, String keyword, String minPrice, String maxPrice) {
        driver.get(baseUrl + "/catalog");
        if (categoryId != null && !categoryId.isEmpty()) {
            new Select(driver.findElement(By.name("categoryId"))).selectByValue(categoryId);
        }
        if (keyword != null) {
            driver.findElement(By.name("keyword")).clear();
            driver.findElement(By.name("keyword")).sendKeys(keyword);
        }
        if (minPrice != null) {
            driver.findElement(By.name("minPrice")).clear();
            driver.findElement(By.name("minPrice")).sendKeys(minPrice);
        }
        if (maxPrice != null) {
            driver.findElement(By.name("maxPrice")).clear();
            driver.findElement(By.name("maxPrice")).sendKeys(maxPrice);
        }
        driver.findElement(By.cssSelector("form[action*='/catalog'] button[type='submit']")).click();
    }
}
