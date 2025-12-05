package pages;

import org.openqa.selenium.WebDriver;
import utils.BasePage;
import utils.Repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LoginPage extends BasePage {

    public static LoginPage getInstance( WebDriver driver) {
        LoginPage loginPage = new LoginPage( driver );
        Repository repository = new Repository();
        repository.addComponent("username","//input[@id='user-name']");
        repository.addComponent("password","//input[@id='password']");
        repository.addComponent("loginButton","//input[@id='login-button']");
        repository.addComponent("errormessage","//h3[@data-test='error']");
        loginPage.setRepository( repository );
        return loginPage;
    }

    public static String TEST_SITE_URL = "http://www.saucedemo.com";

    public LoginPage(WebDriver driver) {
        super(driver);
        _driver.get( TEST_SITE_URL );
    }

    public void login( String user, String password ) {
        type("username", user, true );
        type( "password", password, true );
        click( "loginButton");
    }

    public void verifyErrorMessage( String expectedErrorMessage ) {
        String actualMessage = getTextComponent( "errormessage");
        assertEquals( expectedErrorMessage , actualMessage );
    }


}
