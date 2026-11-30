package vn.pawcafe.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the admin dashboard (tabs, pet CRUD, menu CRUD).
 */
public class AdminPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public AdminPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void openTab(String label) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(@class,'side-link') and normalize-space()='" + label + "']"))).click();
    }

    // ---------------- PET CRUD ----------------

    private By petCard(String name) {
        return By.xpath("//article[contains(@class,'manage-card')][.//h3[normalize-space()='" + name + "']]");
    }

    public void addPet(String name, String breed) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Thêm thú cưng']"))).click();
        type(By.id("pet-name"), name);
        type(By.id("pet-breed"), breed);
        driver.findElement(By.cssSelector(".admin-modal .submit-btn")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(petCard(name)));
    }

    public void editPet(String oldName, String newName) {
        WebElement card = wait.until(ExpectedConditions.visibilityOfElementLocated(petCard(oldName)));
        card.findElement(By.xpath(".//button[@title='Chỉnh sửa']")).click();
        type(By.id("pet-name"), newName);
        driver.findElement(By.cssSelector(".admin-modal .submit-btn")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(petCard(newName)));
    }

    public void deletePet(String name) {
        By card = petCard(name);
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(card));
        el.findElement(By.xpath(".//button[@title='Xóa']")).click();
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(card));
    }

    // ---------------- MENU CRUD ----------------

    private By menuRow(String name) {
        return By.xpath("//tr[.//b[contains(@class,'menu-admin-name')][contains(normalize-space(.),'" + name + "')]]");
    }

    public void addMenu(String name, String price) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Thêm món']"))).click();
        type(By.id("menu-name"), name);
        setNumber(By.id("menu-price"), price);
        driver.findElement(By.cssSelector(".admin-modal .submit-btn")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(menuRow(name)));
    }

    public void editMenu(String oldName, String newName, String price) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(menuRow(oldName)));
        row.findElement(By.xpath("(.//button[contains(@class,'icon-action')])[1]")).click();
        type(By.id("menu-name"), newName);
        setNumber(By.id("menu-price"), price);
        driver.findElement(By.cssSelector(".admin-modal .submit-btn")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(menuRow(newName)));
    }

    public void deleteMenu(String name) {
        By row = menuRow(name);
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(row));
        el.findElement(By.xpath("(.//button[contains(@class,'icon-action')])[2]")).click();
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(row));
    }

    private void type(By by, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(by));
        el.clear();
        el.sendKeys(value);
    }

    private void setNumber(By by, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(by));
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        el.sendKeys(value);
    }
}
