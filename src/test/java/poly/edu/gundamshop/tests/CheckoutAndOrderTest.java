package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;

import java.util.List;

public class CheckoutAndOrderTest extends BaseSeleniumTest {

    private void loginCustomer() {
        open("/auth/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usernameOrEmail"))).sendKeys("customer1");
        driver.findElement(By.name("password")).sendKeys("123456");
        driver.findElement(By.cssSelector("form[action*='/auth/login'] button[type='submit']")).click();
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));
    }

    @Test(priority = 1)
    public void fullCustomerOrderAndCancelFlow() {
        loginCustomer();
        open("/product/4");

        WebElement addForm = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("form[action*='/cart/add']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].submit();", addForm);

        wait.until(ExpectedConditions.urlContains("/cart"));
        open("/checkout");
        wait.until(ExpectedConditions.urlContains("/checkout"));

        WebElement checkoutForm = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/checkout']")));

        WebElement nameInput = checkoutForm.findElement(By.name("receiverName"));
        nameInput.clear();
        nameInput.sendKeys("Nguyen Van Test");

        WebElement phoneInput = checkoutForm.findElement(By.name("receiverPhone"));
        phoneInput.clear();
        phoneInput.sendKeys("0912345678");

        WebElement addr = checkoutForm.findElement(By.name("shippingAddress"));
        addr.clear();
        addr.sendKeys("Quy Nhon, Gia Lai");

        ((JavascriptExecutor) driver).executeScript("arguments[0].submit();", checkoutForm);

        wait.until(ExpectedConditions.urlContains("/orders"));
        String body = driver.findElement(By.tagName("body")).getText();
        Assert.assertFalse(body.contains("Whitelabel Error Page"));

        List<WebElement> cancelForms = driver.findElements(By.cssSelector("form[action*='/cancel']"));
        if (!cancelForms.isEmpty()) {
            WebElement cancelForm = cancelForms.get(0);
            ((JavascriptExecutor) driver).executeScript("arguments[0].submit();", cancelForm);
            wait.until(ExpectedConditions.stalenessOf(cancelForm));
        }
    }

    @Test(priority = 2)
    public void customerProfileViewAndUpdate() {
        loginCustomer();
        open("/account/profile");

        WebElement form = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/account/profile']")));
        WebElement phoneInput = form.findElement(By.name("phone"));
        phoneInput.clear();
        phoneInput.sendKeys("0912345678");
        ((JavascriptExecutor) driver).executeScript("arguments[0].submit();", form);

        wait.until(ExpectedConditions.stalenessOf(form));
        WebElement reloadedPhone = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("phone")));
        Assert.assertEquals(reloadedPhone.getAttribute("value"), "0912345678");
    }
}