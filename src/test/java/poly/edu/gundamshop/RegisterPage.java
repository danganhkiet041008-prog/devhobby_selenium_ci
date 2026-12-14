package poly.edu.gundamshop;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage {
    private final WebDriver driver;

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
    }

    public void register(String baseUrl, String username, String password, String fullname, String email, String phone) {
        driver.get(baseUrl + "/auth/register");
        driver.findElement(By.name("username")).sendKeys(username);
        driver.findElement(By.name("password")).sendKeys(password);
        driver.findElement(By.name("fullname")).sendKeys(fullname);
        driver.findElement(By.name("email")).sendKeys(email);
        driver.findElement(By.name("phone")).sendKeys(phone);
        driver.findElement(By.cssSelector("form[action*='/auth/register'] button[type='submit']")).click();
    }
}