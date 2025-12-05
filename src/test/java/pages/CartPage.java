package pages;


import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.BasePage;
import utils.Repository;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CartPage extends BasePage {

    public static CartPage getInstance(WebDriver driver) {
        CartPage cartPage = new CartPage(driver);

        Repository repository = new Repository();

        // Header / menu (mêmes clés que InventoryPage pour rester cohérent)
        repository.addComponent("burgerMenuButton", "//button[@id='react-burger-menu-btn']");
        repository.addComponent("logoutLink",       "//a[@id='logout_sidebar_link']");
        repository.addComponent("resetAppStateLink","//a[@id='reset_sidebar_link']");
        repository.addComponent("cartLink",         "//a[@data-test='shopping-cart-link']");

        // Titre de page
        repository.addComponent("cartTitle",        "//span[@data-test='title']");

        // Contenu du panier
        repository.addComponent("cartList",         "//div[@data-test='cart-list']");

        // Footer / boutons
        repository.addComponent("continueShoppingButton", "//button[@data-test='continue-shopping']");
        repository.addComponent("checkoutButton",         "//button[@data-test='checkout']");

        cartPage.setRepository(repository);
        return cartPage;
    }

    public CartPage(WebDriver driver) {
        super(driver);
        // On suppose qu'on arrive ici via InventoryPage.openCart()
    }

    // =========================================================
    // Vérifications générales de la page
    // =========================================================

    public void verifyOnCartPage() {
        String title = getTextComponent("cartTitle");
        assertEquals("Your Cart", title, "La page panier doit avoir pour titre 'Your Cart'");
    }

    // =========================================================
    // Présence / absence de produit dans le panier
    // =========================================================

    private void waitForCartList() {
        WebDriverWait wait = new WebDriverWait(_driver, Duration.ofSeconds(5));
        String cartListXPath = _repository.getXPathComponent("cartList");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(cartListXPath)));
    }

    /**
     * Retourne true si le produit est présent dans le panier (par son nom).
     */
    public boolean isProductInCart(String productName) {
        waitForCartList();

        String xpath = String.format(
                "//div[@data-test='cart-list']" +
                        "//div[@data-test='inventory-item-name' and text()='%s']",
                productName
        );

        List<WebElement> elements = _driver.findElements(By.xpath(xpath));
        return !elements.isEmpty();
    }

    public void verifyProductInCart(String productName) {
        assertTrue(
                isProductInCart(productName),
                "Le produit '" + productName + "' doit être présent dans le panier."
        );
    }

    public void verifyProductNotInCart(String productName) {
        waitForCartList();

        String xpath = String.format(
                "//div[@data-test='cart-list']" +
                        "//div[@data-test='inventory-item-name' and text()='%s']",
                productName
        );

        List<WebElement> elements = _driver.findElements(By.xpath(xpath));
        assertTrue(
                elements.isEmpty(),
                "Le produit '" + productName + "' ne doit PAS être présent dans le panier."
        );
    }

    // =========================================================
    // Suppression d'un produit du panier
    // =========================================================

    /**
     * Clique sur le bouton Remove du produit (dans la page panier).
     */
    public void removeProductFromCart(String productName) {
        waitForCartList();

        String xpath = String.format(
                "//div[@data-test='cart-list']" +
                        "//div[@data-test='inventory-item-name' and text()='%s']" +
                        "/ancestor::div[@data-test='inventory-item']" +
                        "//button[contains(@data-test,'remove-')]",
                productName
        );

        WebDriverWait wait = new WebDriverWait(_driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));

        _driver.findElement(By.xpath(xpath)).click();
    }

    // =========================================================
    // Prix par produit
    // =========================================================

    private double parsePrice(String priceText) {
        // Ex: "$29.99" -> 29.99
        String normalized = priceText.replace("$", "").trim();
        return Double.parseDouble(normalized);
    }

    /**
     * Retourne le prix d'un produit dans le panier (en double).
     */
    public double getProductPrice(String productName) {
        waitForCartList();

        String xpath = String.format(
                "//div[@data-test='cart-list']" +
                        "//div[@data-test='inventory-item-name' and text()='%s']" +
                        "/ancestor::div[@data-test='inventory-item']" +
                        "//div[@data-test='inventory-item-price']",
                productName
        );

        WebElement priceElement = _driver.findElement(By.xpath(xpath));
        String priceText = priceElement.getText(); // ex: "$29.99"
        return parsePrice(priceText);
    }

    public void verifyProductPrice(String productName, double expectedPrice) {
        double actual = getProductPrice(productName);
        assertEquals(expectedPrice, actual, 0.001,
                "Le prix du produit '" + productName + "' doit être " + expectedPrice + " mais vaut " + actual);
    }

    // =========================================================
    // Somme des prix du panier
    // =========================================================

    /**
     * Calcule la somme des prix de tous les produits du panier.
     */
    public double getTotalCartProductsPrice() {
        waitForCartList();

        String xpath = "//div[@data-test='cart-list']//div[@data-test='inventory-item-price']";
        List<WebElement> priceElements = _driver.findElements(By.xpath(xpath));

        double sum = 0.0;
        for (WebElement priceElement : priceElements) {
            sum += parsePrice(priceElement.getText());
        }
        return sum;
    }

    public void verifyTotalCartProductsPrice(double expectedTotal) {
        double actual = getTotalCartProductsPrice();
        assertEquals(expectedTotal, actual, 0.001,
                "La somme des prix dans le panier doit être " + expectedTotal + " mais vaut " + actual);
    }

    // =========================================================
    // Quantité (optionnel mais utile)
    // =========================================================

    /**
     * Récupère la quantité pour un produit donné (par son nom).
     */
    public int getProductQuantity(String productName) {
        waitForCartList();

        String xpath = String.format(
                "//div[@data-test='cart-list']" +
                        "//div[@data-test='inventory-item-name' and text()='%s']" +
                        "/ancestor::div[@data-test='inventory-item']" +
                        "//div[@data-test='item-quantity']",
                productName
        );

        WebElement qtyElement = _driver.findElement(By.xpath(xpath));
        String qtyText = qtyElement.getText().trim();
        return Integer.parseInt(qtyText);
    }

    public void verifyProductQuantity(String productName, int expectedQuantity) {
        int actual = getProductQuantity(productName);
        assertEquals(expectedQuantity, actual,
                "La quantité du produit '" + productName + "' doit être " + expectedQuantity + " mais vaut " + actual);
    }

    // =========================================================
    // Navigation : retour à l’inventaire, checkout, logout
    // =========================================================

    /**
     * Retour à la page d’inventaire via le bouton "Continue Shopping".
     */
    public void goBackToInventory() {
        click("continueShoppingButton");
    }

    /**
     * Lancement du checkout.
     */
    public void goToCheckout() {
        click("checkoutButton");
    }

    /**
     * Logout via le menu burger → retour LoginPage.
     */
    public void logout() {
        click("burgerMenuButton");
        click("logoutLink");
    }

    /**
     * Reset de l’état de l’application depuis le panier.
     */
    public void resetAppState() {
        click("burgerMenuButton");
        click("resetAppStateLink");
    }
}

