package com.devhobby.selenium.core;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/** Mỗi test method dùng một trình duyệt mới -> các test độc lập nhau. */
public abstract class BaseTest {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    protected WebDriver driver() {
        return DRIVER.get();
    }

    public static WebDriver currentDriver() {
        return DRIVER.get();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        WebDriver d = DriverFactory.create();
        d.manage().timeouts().implicitlyWait(Duration.ZERO); // chỉ dùng explicit wait
        DRIVER.set(d);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        WebDriver d = DRIVER.get();
        if (d != null) d.quit();
        DRIVER.remove();
    }
}
