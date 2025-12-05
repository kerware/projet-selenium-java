import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.sikuli.script.FindFailed;
import org.sikuli.script.Screen;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.openqa.selenium.support.locators.RelativeLocator.with;

// Une classe
public class TestHelloworld {

    WebDriver monDriver;

    @BeforeEach
    public void preparationTest() throws MalformedURLException {
        //System.setProperty("webdriver.chrome.driver","c:\\selenium\\chromedriver.exe");

        WebDriverManager.chromedriver().setup();
        //monDriver = new FirefoxDriver();
        ChromeOptions options = new ChromeOptions();
        // Préférences pour désactiver le gestionnaire de password
        /*Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("password_leak_detection_enabled", false);*/
        //options.setExperimentalOption("prefs", prefs);
        options.addArguments("--incognito");

        monDriver = new ChromeDriver( options );
        //monDriver = new RemoteWebDriver( new URL("http://192.168.14.100:4444/wd/hub"),
          //      new ChromeOptions());

        // On ordonne à selenium d'attendre 30 secondes avant de dire
        // qu'il n'a pas trouvé un élement : attente implicite
        monDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
        monDriver.get("http://www.saucedemo.com");

    }
    // Une méthode de la classe TestHelloWorld sans paramètre
    // @Test indique à JUnit que la méthode est un test
    // JUnit se chargera de la lancer tout seul
    @ParameterizedTest
    @CsvFileSource( resources = "/login-data.csv" , numLinesToSkip = 1 )
    public void testLoginSauceDemo( String username, String password, String expectedPage, String expectedCheapestProduct  ) throws InterruptedException, FindFailed {
        WebElement champUsername = monDriver.findElement(By.id("user-name"));
        champUsername.clear();
        champUsername.sendKeys(username );

        WebElement champPassword = monDriver.findElement(By.id("password"));
        champPassword.clear();
        champPassword.sendKeys(password );

        // Methode traditionnelle
        // WebElement boutonLogin = monDriver.findElement(By.id("login-button"));
        // Methode avec localisateur relatif
        WebElement boutonLogin = monDriver.findElement(
                with(By.tagName("input")).below( champPassword ));
        boutonLogin.click();

        /* SIKULI : Methode avec reconnaissance d'image
        /*Screen ecran = new Screen();
        ecran.wait( "C:\\Users\\orsys\\IdeaProjects\\SeleniumJava\\login.png");
        ecran.click("C:\\Users\\orsys\\IdeaProjects\\SeleniumJava\\login.png");*/

        // Assertion : détermine si le test est OK ou KO
        assertTrue(monDriver.getCurrentUrl().contains( expectedPage));
        


        if ( ! username.equals("problem_user")) {
            WebDriverWait attenteListe = new WebDriverWait(monDriver, Duration.ofSeconds(10));
            attenteListe.until(ExpectedConditions.elementToBeClickable(By.xpath("//select[@data-test='product-sort-container']")));
            // On veut trier par prix decroissant
            WebElement listeTris = monDriver.findElement(By.xpath("//select[@data-test='product-sort-container']"));
            Select tris = new Select(listeTris);
            // tris.selectByIndex(3);
            tris.selectByValue("hilo");
            //tris.selectByVisibleText("Price (High to low)");

            // Vérification du dernier produits
            List<WebElement> lesProduits =
                    monDriver.findElements(By.xpath("//*[ @data-test='inventory-item-name']"));
            WebElement dernierProduit = lesProduits.get(lesProduits.size() - 1);
            assertEquals(expectedCheapestProduct, dernierProduit.getText());
        }

        WebElement menuBurger = monDriver.findElement(By.id("react-burger-menu-btn"));
        menuBurger.click();
        // IMPORTANT : Selenium impose la synchronisation quand on va trop vite
        // Attente explicite
        WebDriverWait attente = new WebDriverWait( monDriver , Duration.ofSeconds(10));
        attente.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
        WebElement logoutLink = monDriver.findElement(By.id("logout_sidebar_link"));
        logoutLink.click();

        // Assertion : détermine si on est revenu sur la page de login
        assertTrue(monDriver.getCurrentUrl().contains("saucedemo.com"));

    }

    @AfterEach
    public void terminaisonTest() {
        monDriver.quit();
    }

}
