package com.devhobby.selenium.pages;

import com.devhobby.selenium.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    // [ASSUMED] name/id các ô nhập - chỉnh theo HTML thật
    private static final By USERNAME = By.cssSelector("input[name='username'], input[name='email'], input[type='email'], #username, #email");
    private static final By PASSWORD = By.cssSelector("input[type='password']");
    private static final By SUBMIT   = By.cssSelector("button[type='submit'], input[type='submit']");
    private static final By ERROR    = By.cssSelector(".alert-danger, .error, .text-danger, [role='alert']");
    // auth.logout = "Đăng xuất"
    private static final By LOGOUT   = By.xpath("//a[normalize-space()='Đăng xuất'] | //button[normalize-space()='Đăng xuất']");

    public LoginPage(WebDriver driver) { super(driver); }

    public LoginPage open() {
        open(Config.url("path.login"));
        return this;
    }

    public boolean formDisplayed() { return isDisplayed(PASSWORD) && isPresent(SUBMIT); }

    public LoginPage submit(String user, String pass) {
        if (user != null) type(USERNAME, user);
        if (pass != null) type(PASSWORD, pass);
        click(SUBMIT);
        return this;
    }

    public boolean errorShown() { return isPresent(ERROR); }
    public boolean loggedIn()   { return isPresent(LOGOUT); }
}
