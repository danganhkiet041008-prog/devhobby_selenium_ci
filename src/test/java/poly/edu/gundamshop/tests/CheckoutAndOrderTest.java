package poly.edu.gundamshop.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;
import poly.edu.gundamshop.BaseSeleniumTest;

import java.util.List;
import java.util.stream.Collectors;

public class CheckoutAndOrderTest extends BaseSeleniumTest {

    private void loginCustomer() {
        open("/auth/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("usernameOrEmail"))).sendKeys("customer1");
        driver.findElement(By.name("password")).sendKeys("123456");
        driver.findElement(By.cssSelector("form[action*='/auth/login'] button[type='submit']")).click();
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/auth/login")));
    }

    private void setInputValue(WebElement el, String value) {
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        el.sendKeys(value);
    }

    @Test(priority = 1)
    public void fullCustomerOrderAndCancelFlow() {
        loginCustomer();
        open("/product/4");

        WebElement addBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("form[action*='/cart/add'] button[type='submit']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addBtn);

        wait.until(ExpectedConditions.urlContains("/cart"));
        open("/checkout");
        wait.until(ExpectedConditions.urlContains("/checkout"));

        WebElement checkoutForm = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/checkout']")));

        setInputValue(checkoutForm.findElement(By.name("receiverName")), "Nguyen Van Test");
        setInputValue(checkoutForm.findElement(By.name("receiverPhone")), "0912345678");
        List<WebElement> emailInputs = checkoutForm.findElements(By.name("receiverEmail"));
        if (!emailInputs.isEmpty()) {
            setInputValue(emailInputs.get(0), "customer1@devhobby.vn");
        }
        setInputValue(checkoutForm.findElement(By.name("shippingAddress")), "Quy Nhon, Gia Lai");

        WebElement submitBtn = checkoutForm.findElement(By.cssSelector("button[type='submit']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);

        try {
            wait.until(ExpectedConditions.urlContains("/orders"));
        } catch (Exception e) {
            String errors = driver.findElements(By.cssSelector(".text-red-600, .bg-red-50, [role='alert']"))
                    .stream().map(WebElement::getText).collect(Collectors.joining(" | "));
            Assert.fail("Không chuyển sang /orders sau checkout. URL=" + driver.getCurrentUrl() + " | Errors=" + errors);
        }

        List<WebElement> cancelBtns = driver.findElements(By.cssSelector("form[action*='/cancel'] button[type='submit']"));
        if (!cancelBtns.isEmpty()) {
            WebElement cancelBtn = cancelBtns.get(0);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cancelBtn);
            wait.until(ExpectedConditions.stalenessOf(cancelBtn));
        }
    }

    @Test(priority = 2)
    public void customerProfileViewAndUpdate() {
        loginCustomer();
        open("/account/profile");

        WebElement form = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action*='/account/profile']")));
        WebElement phoneInput = form.findElement(By.name("phone"));
        setInputValue(phoneInput, "0912345678");
        Assert.assertEquals(phoneInput.getAttribute("value"), "0912345678");

        WebElement submitBtn = form.findElement(By.cssSelector("button[type='submit']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);

        wait.until(ExpectedConditions.stalenessOf(form));
        WebElement reloadedPhone = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("phone")));
        Assert.assertEquals(reloadedPhone.getAttribute("value"), "0912345678");
    }
}