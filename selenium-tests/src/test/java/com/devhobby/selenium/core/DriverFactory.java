package com.devhobby.selenium.core;

import com.devhobby.selenium.config.Config;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/** Tạo WebDriver theo cấu hình. Selenium Manager (có sẵn từ Selenium 4.6) tự tải driver. */
public final class DriverFactory {
    private DriverFactory() {}

    public static WebDriver create() {
        boolean headless = Config.headless();
        switch (Config.browser()) {
            case "firefox": {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) o.addArguments("-headless");
                return new FirefoxDriver(o);
            }
            case "edge": {
                EdgeOptions o = new EdgeOptions();
                if (headless) o.addArguments("--headless=new");
                o.addArguments("--window-size=1366,900");
                return new EdgeDriver(o);
            }
            case "chrome":
            default: {
                ChromeOptions o = new ChromeOptions();
                if (headless) o.addArguments("--headless=new");
                // Cần cho môi trường CI (GitHub Actions / Docker)
                o.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1366,900", "--lang=vi");
                return new ChromeDriver(o);
            }
        }
    }
}
