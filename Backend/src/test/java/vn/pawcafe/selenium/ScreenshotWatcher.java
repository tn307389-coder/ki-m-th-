package vn.pawcafe.selenium;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.function.Supplier;

/**
 * Saves a PNG screenshot to target/selenium-screenshots when a Selenium test fails.
 * Implemented as a public top-level class so JUnit can access the callback method.
 */
public class ScreenshotWatcher implements TestWatcher {

    private final Supplier<WebDriver> driverSupplier;

    public ScreenshotWatcher(Supplier<WebDriver> driverSupplier) {
        this.driverSupplier = driverSupplier;
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        WebDriver driver = driverSupplier.get();
        if (driver == null) return;
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path dir = Paths.get("target", "selenium-screenshots");
            Files.createDirectories(dir);
            String safe = context.getDisplayName().replaceAll("[^a-zA-Z0-9-_]", "_");
            Files.write(dir.resolve(safe + ".png"), png);
        } catch (Exception ignored) {
            // screenshot is best-effort evidence only
        }
    }
}
