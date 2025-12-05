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

import static org.junit.jupiter.api.Assertions.assertTrue;

public class InventoryPage extends BasePage {

    public static InventoryPage getInstance(WebDriver driver) {
        InventoryPage inventoryPage = new InventoryPage(driver);

        Repository repository = new Repository();

        // Header / menu
        repository.addComponent("burgerMenuButton", "//button[@id='react-burger-menu-btn']");
        repository.addComponent("logoutLink",       "//a[@id='logout_sidebar_link']");
        repository.addComponent("resetAppStateLink","//a[@id='reset_sidebar_link']");
        repository.addComponent("cartLink",         "//a[@data-test='shopping-cart-link']");

        // Titre de page
        repository.addComponent("inventoryTitle",   "//span[@data-test='title']");

        // Liste de tri
        repository.addComponent("sortDropDown",     "//select[@data-test='product-sort-container']");

        inventoryPage.setRepository(repository);
        return inventoryPage;
    }

    public InventoryPage(WebDriver driver) {
        super(driver);
        // On suppose qu'on arrive ici après un login réussi.
        // Pas de navigation directe comme dans LoginPage.
    }

    // =========================================================
    // Méthodes "vérification" de la page
    // =========================================================

    public void verifyOnInventoryPage() {
        String title = getTextComponent("inventoryTitle");
        assertTrue("Products".equals(title),
                "La page d'inventaire doit avoir le titre 'Products', trouvé : " + title);
    }

    // =========================================================
    // Présence produit par nom
    // =========================================================

    /**
     * Vérifie si un produit est affiché dans la grille par son nom exact.
     */
    public boolean isProductDisplayed(String productName) {
        String xpath = String.format(
                "//div[@data-test='inventory-item-name' and text()='%s']",
                productName
        );

        WebDriverWait wait = new WebDriverWait(_driver, Duration.ofSeconds(5));
        // On attend au moins la présence éventuelle de l'élément
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath(xpath)));

        List<WebElement> elements = _driver.findElements(By.xpath(xpath));
        return !elements.isEmpty();
    }

    /**
     * Version avec assertion JUnit intégrée (style de ton LoginPage).
     */
    public void verifyProductDisplayed(String productName) {
        assertTrue(
                isProductDisplayed(productName),
                "Le produit '" + productName + "' doit être affiché dans l'inventaire."
        );
    }

    // =========================================================
    // Tri par nom / prix
    // =========================================================

    public void sortByNameAscending() {
        // value = "az"
        selectListOptionByValue("sortDropDown", "az");
    }

    public void sortByNameDescending() {
        // value = "za"
        selectListOptionByValue("sortDropDown", "za");
    }

    public void sortByPriceLowToHigh() {
        // value = "lohi"
        selectListOptionByValue("sortDropDown", "lohi");
    }

    public void sortByPriceHighToLow() {
        // value = "hilo"
        selectListOptionByValue("sortDropDown", "hilo");
    }

    // =========================================================
    // Ajout / retrait du panier pour un produit donné
    // =========================================================

    /**
     * Ajoute au panier un produit identifié par son nom affiché.
     */
    public void addProductToCart(String productName) {
        String xpath = String.format(
                "//div[@data-test='inventory-item-name' and text()='%s']" +
                        "/ancestor::div[@data-test='inventory-item']" +
                        "//button[contains(@data-test,'add-to-cart')]",
                productName
        );

        WebDriverWait wait = new WebDriverWait(_driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));

        _driver.findElement(By.xpath(xpath)).click();
    }

    /**
     * Retire du panier un produit (bouton "Remove") sur la page d'inventaire.
     */
    public void removeProductFromCart(String productName) {
        String xpath = String.format(
                "//div[@data-test='inventory-item-name' and text()='%s']" +
                        "/ancestor::div[@data-test='inventory-item']" +
                        "//button[contains(@data-test,'remove')]",
                productName
        );

        WebDriverWait wait = new WebDriverWait(_driver, Duration.ofSeconds(5));
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));

        _driver.findElement(By.xpath(xpath)).click();
    }

    // =========================================================
    // Navigation : panier, logout (retour login)
    // =========================================================

    /**
     * Ouvre la page panier depuis l’icône de panier.
     */
    public void openCart() {
        click("cartLink");
    }

    /**
     * Logout via le menu burger → retour vers la page de login.
     * (Le test pourra ensuite vérifier qu’on voit bien LoginPage.)
     */
    public void logout() {
        click("burgerMenuButton");
        click("logoutLink");
    }

    /**
     * Optionnel : reset de l’état de l’application (utile pour chaîner des tests).
     */
    public void resetAppState() {
        click("burgerMenuButton");
        click("resetAppStateLink");
    }
}

