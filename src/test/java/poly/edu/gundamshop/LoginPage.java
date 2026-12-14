package poly.edu.gundamshop;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {
    private final WebDriver driver;

    private final By usernameInput = By.name("usernameOrEmail");
    private final By passwordInput = By.name("password");
    private final By submitBtn = By.cssSelector("#loginCard button[type='submit']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void login(String baseUrl, String usernameOrEmail, String password) {
        driver.get(baseUrl + "/auth/login");
        driver.findElement(usernameInput).clear();
        driver.findElement(usernameInput).sendKeys(usernameOrEmail);
        driver.findElement(passwordInput).clear();
        driver.findElement(passwordInput).sendKeys(password);
        driver.findElement(submitBtn).click();
    }
}