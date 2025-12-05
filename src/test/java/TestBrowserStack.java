

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TestBrowserStack {

    private WebDriver driver;

    @BeforeEach
    void setUp() throws Exception {
        // Récupération des identifiants BrowserStack depuis les variables d'environnement
        String username  = "........."; // User name compte browser stack
        String accessKey = ".........."; // accessKey compte browser stack

        if (username == null || accessKey == null) {
            throw new IllegalStateException(
                    "Veuillez définir les variables d'environnement " +
                            "BROWSERSTACK_USERNAME et BROWSERSTACK_ACCESS_KEY."
            );
        }

        // Capabilities W3C pour BrowserStack (Safari sur Mac OS Monterey)
        SafariOptions options = new SafariOptions();
        // version de Safari (ou "latest" si vous préférez)
        options.setBrowserVersion("15.6");

        Map<String, Object> bstackOptions = new HashMap<>();
        bstackOptions.put("osVersion", "Monterey"); // Version de macOS:contentReference[oaicite:0]{index=0}
        bstackOptions.put("platformName", "Mac");  // Plateforme Mac:contentReference[oaicite:1]{index=1}
        bstackOptions.put("projectName", "Demo JUnit5 Selenium");
        bstackOptions.put("buildName", "Mac OS Monterey Build");
        bstackOptions.put("sessionName", "Test login saucedemo");

        // On attache les options BrowserStack sous la clé bstack:options (Selenium 4 W3C):contentReference[oaicite:2]{index=2}
        options.setCapability("bstack:options", bstackOptions);

        // URL du hub BrowserStack avec authentification
        URL hubUrl = new URL("https://" + username + ":" + accessKey + "@hub.browserstack.com/wd/hub");

        driver = new RemoteWebDriver(hubUrl, options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @Disabled // Permet de ne pas tenir compte du test
    @Test
    public void testLoginSauceDemoAsStandardUser( )  {
        driver.get("http://www.saucedemo.com");
        WebElement champUsername = driver.findElement(By.id("user-name"));
        champUsername.clear();
        champUsername.sendKeys("standard_user" );

        WebElement champPassword = driver.findElement(By.id("password"));
        champPassword.clear();
        champPassword.sendKeys("secret_sauce" );

        WebElement boutonLogin = driver.findElement(By.id("login-button"));
        boutonLogin.click();

        // Assertion : détermine si le test est OK ou KO
        assertTrue(driver.getCurrentUrl().contains( "inventory.html"));

        // On se déconnecte
        WebElement menuBurger = driver.findElement(By.id("react-burger-menu-btn"));
        menuBurger.click();

        // IMPORTANT : Selenium impose la synchronisation quand on va trop vite
        //Thread.sleep(1000);
        // Attente explicite
        WebDriverWait attente = new WebDriverWait( driver , Duration.ofSeconds(10));
        attente.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));

        WebElement logoutLink = driver.findElement(By.id("logout_sidebar_link"));
        logoutLink.click();

        // Assertion : détermine si on est revenu sur la page de login
        assertTrue(driver.getCurrentUrl().contains("saucedemo.com"));

    }





    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

