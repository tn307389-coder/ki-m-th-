package vn.pawcafe.selenium;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.WebDriver;

/**
 * Base class for Selenium UI tests. Only runs when -Dselenium.enabled=true so a
 * normal `mvn test` (without a running app) never fails on UI tests.
 * A screenshot is saved to target/selenium-screenshots on failure.
 */
@EnabledIfSystemProperty(named = "selenium.enabled", matches = "true")
public abstract class BaseSeleniumTest {

    protected static final String BASE_URL = System.getProperty("app.baseUrl", "http://localhost:5173");
    protected WebDriver driver;

    @RegisterExtension
    TestWatcher screenshotWatcher = new ScreenshotWatcher(() -> this.driver);

    @BeforeEach
    void setUp() {
        driver = DriverFactory.create();
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
