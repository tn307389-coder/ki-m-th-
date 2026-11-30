package vn.pawcafe.selenium;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import vn.pawcafe.selenium.pages.HomePage;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Y4 — Selenium UI tests for register / login / logout (real auth added in Y1).
 */
@EnabledIfSystemProperty(named = "selenium.enabled", matches = "true")
class AuthUiTest extends BaseSeleniumTest {

    @Test @Tag("smoke")
    void registerNewUser_headerShowsUsername() {
        HomePage home = new HomePage(driver);
        home.open(BASE_URL);
        String user = "ui_" + System.currentTimeMillis();
        home.register(user, "secret123");
        assertTrue(home.isLoggedInAs(user), "Sau khi đăng ký, header phải hiển thị tên người dùng");
    }

    @Test @Tag("smoke")
    void loginSeededAdmin_showsAdminEntry() {
        HomePage home = new HomePage(driver);
        home.open(BASE_URL);
        home.login("admin", "admin123");
        assertTrue(home.isLoggedInAs("admin"), "Header phải hiển thị admin");
        assertTrue(home.isAdminLinkVisible(), "Admin phải thấy link Quản lý");
    }

    @Test
    void loginWrongPassword_showsError() {
        HomePage home = new HomePage(driver);
        home.open(BASE_URL);
        home.openAuth("login");
        home.fillCredentials("admin", "wrong-pass");
        home.submitAuth();
        assertTrue(home.authError().contains("Sai tên đăng nhập"), "Phải báo lỗi sai thông tin đăng nhập");
    }

    @Test
    void logout_hidesAccountChip() {
        HomePage home = new HomePage(driver);
        home.open(BASE_URL);
        home.login("admin", "admin123");
        assertTrue(home.isLoggedInAs("admin"));
        home.logout();
        assertFalse(home.isLoggedInAs("admin"), "Sau khi đăng xuất không còn hiển thị tài khoản");
    }
}
