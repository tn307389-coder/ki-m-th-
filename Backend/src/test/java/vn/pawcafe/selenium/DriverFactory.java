package vn.pawcafe.selenium;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/**
 * Creates a Chrome WebDriver. Headless by default (CI friendly); pass
 * -Dselenium.headed=true to watch the browser locally.
 */
public final class DriverFactory {
    private DriverFactory() {}

    public static WebDriver create() {
        ChromeOptions options = new ChromeOptions();
        if (!Boolean.getBoolean("selenium.headed")) {
            options.addArguments("--headless=new");
        }
        // Fresh profile per driver: isolates localStorage/session between tests.
        // Use the JVM temp dir so the same code works on Windows and Linux CI.
        String tmp = System.getProperty("java.io.tmpdir", ".");
        String profileDir = new java.io.File(tmp, "selenium-profile-p"
                + System.nanoTime() + "-" + (int) (Math.random() * 100000)).getAbsolutePath();
        String cacheDir = new java.io.File(tmp, "selenium-chrome-cache").getAbsolutePath();
        options.addArguments(
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1440,1000",
                "--blink-settings=imagesEnabled=false",
                "--user-data-dir=" + profileDir,
                "--disk-cache-dir=" + cacheDir
        );
        // Selenium Manager (built into Selenium 4.6+) resolves/downloads the matching driver.
        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        return driver;
    }
}
