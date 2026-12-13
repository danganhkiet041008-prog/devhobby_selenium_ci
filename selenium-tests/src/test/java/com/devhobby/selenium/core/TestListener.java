package com.devhobby.selenium.core;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Chụp ảnh màn hình khi test fail -> target/screenshots/ (CI upload làm artifact). */
public class TestListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver d = BaseTest.currentDriver();
        if (!(d instanceof TakesScreenshot)) return;
        try {
            Path dir = Paths.get("target", "screenshots");
            Files.createDirectories(dir);
            byte[] png = ((TakesScreenshot) d).getScreenshotAs(OutputType.BYTES);
            String name = result.getTestClass().getRealClass().getSimpleName() + "_" + result.getMethod().getMethodName() + ".png";
            Files.write(dir.resolve(name), png);
        } catch (Exception e) {
            System.err.println("Không chụp được screenshot: " + e.getMessage());
        }
    }
}
