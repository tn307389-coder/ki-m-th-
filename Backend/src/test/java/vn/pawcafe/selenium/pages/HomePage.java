package vn.pawcafe.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the public PawCafé home page (header, auth modal, admin entry).
 */
public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl);
    }

    private By authLink(String label) {
        return By.xpath("//a[contains(@class,'auth-nav-link') and normalize-space()='" + label + "']");
    }

    public void openAuth(String mode) {
        String label = "register".equals(mode) ? "Đăng ký" : "Đăng nhập";
        wait.until(ExpectedConditions.elementToBeClickable(authLink(label))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".auth-modal")));
    }

    public void fillCredentials(String username, String password) {
        type(By.id("auth-username"), username);
        type(By.id("auth-password"), password);
    }

    public void submitAuth() {
        driver.findElement(By.id("auth-submit")).click();
    }

    public void login(String username, String password) {
        openAuth("login");
        fillCredentials(username, password);
        submitAuth();
    }

    public void register(String username, String password) {
        openAuth("register");
        type(By.id("auth-username"), username);
        type(By.id("auth-password"), password);
        type(By.id("auth-confirm"), password);
        submitAuth();
    }

    public String authError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".auth-error"))).getText();
    }

    public boolean isLoggedInAs(String username) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//span[contains(@class,'account-chip')]//b[normalize-space()='" + username + "']")));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".logout-link"))).click();
    }

    public boolean isAdminLinkVisible() {
        return !driver.findElements(
                By.xpath("//a[contains(@class,'admin-nav-link') and normalize-space()='Quản lý']")).isEmpty();
    }

    public void openAdmin() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@class,'admin-nav-link') and normalize-space()='Quản lý']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".admin-shell")));
    }

    private void type(By by, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(by));
        el.clear();
        el.sendKeys(value);
    }
}
