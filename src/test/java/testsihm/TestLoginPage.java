package testsihm;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import pages.LoginPage;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestLoginPage {

    WebDriver _driver;
    LoginPage _loginPage;

    @BeforeEach
    public void setUp() {
        WebDriverManager.firefoxdriver().setup();
        _driver = new FirefoxDriver();
        _loginPage = LoginPage.getInstance( _driver );
    }

    @Order(1)
    @Test
    public void testErrorMessageWhenEmptyCredentials() {
        _loginPage.login("","");
        _loginPage.verifyErrorMessage("Epic sadface: Username is required");
    }

    @Order(2)
    @Test
    public void whenLoginAsStandardUserThenUrlContainsInventory() {
        _loginPage.login("standard_user", "secret_sauce");
        _loginPage.verifyThatCurrentUrlContainsText("inventory.html");
    }


    @AfterEach
    public void tearDown() {
       _driver.quit();
    }
}
