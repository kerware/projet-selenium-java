package testsihm;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import pages.CartPage;
import pages.InventoryPage;
import pages.LoginPage;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestE2ESauceLabs {

    WebDriver _driver;
    LoginPage _loginPage;
    InventoryPage _inventoryPage;
    CartPage _cartPage;

    @BeforeEach
    public void setUp() {
        WebDriverManager.firefoxdriver().setup();
        _driver = new FirefoxDriver();
        _loginPage = LoginPage.getInstance( _driver );
        _inventoryPage = InventoryPage.getInstance( _driver );
        _cartPage = CartPage.getInstance( _driver );
    }

    @Order(1)
    @Test
    @DisplayName("Test de login, choix d'un produit et vérification dans le panier")
    public void testLoginAddBackPackInCartAndGoToCart() throws InterruptedException {
        _loginPage.login("standard_user","secret_sauce");
        _inventoryPage.sortByPriceHighToLow();
        _inventoryPage.addProductToCart("Sauce Labs Backpack");
        _inventoryPage.openCart();
        _cartPage.verifyProductInCart("Sauce Labs Backpack");
        _cartPage.verifyProductPrice("Sauce Labs Backpack", 29.99);
        _cartPage.verifyTotalCartProductsPrice(29.99);
        _cartPage.goBackToInventory();
        _inventoryPage.addProductToCart("Sauce Labs Bike Light");
        _inventoryPage.openCart();
        _cartPage.verifyProductInCart("Sauce Labs Backpack");
        _cartPage.verifyProductInCart("Sauce Labs Bike Light");
        _cartPage.verifyTotalCartProductsPrice(39.98);
    }




    @AfterEach
    public void tearDown() {
        _driver.quit();
    }
}