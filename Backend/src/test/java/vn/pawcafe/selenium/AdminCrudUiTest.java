package vn.pawcafe.selenium;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import vn.pawcafe.selenium.pages.AdminPage;
import vn.pawcafe.selenium.pages.HomePage;

/**
 * Y4 — Selenium UI tests for CRUD on the admin dashboard (pets + menu).
 */
@EnabledIfSystemProperty(named = "selenium.enabled", matches = "true")
class AdminCrudUiTest extends BaseSeleniumTest {

    private void loginAsAdmin() {
        HomePage home = new HomePage(driver);
        home.open(BASE_URL);
        home.login("admin", "admin123");
        home.openAdmin();
    }

    @Test @Tag("smoke")
    void petCrud_viaAdminUi() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver);
        admin.openTab("Thú cưng");

        String name = "AutoPet" + System.currentTimeMillis();
        admin.addPet(name, "Mèo ta");

        String updated = name + "X";
        admin.editPet(name, updated);
        admin.deletePet(updated);
    }

    @Test @Tag("smoke")
    void menuCrud_viaAdminUi() {
        loginAsAdmin();
        AdminPage admin = new AdminPage(driver);
        admin.openTab("Thực đơn");

        String name = "AutoDrink" + System.currentTimeMillis();
        admin.addMenu(name, "45000");

        String updated = name + "X";
        admin.editMenu(name, updated, "50000");
        admin.deleteMenu(updated);
    }
}
