package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class BasePage {

    protected Repository _repository;
    protected WebDriver _driver;

    public BasePage( WebDriver driver ) {
        _driver = driver;
    }

    public void setRepository( Repository repository ) {
        _repository = repository;
    }

    public void click( String businessName ) {
        String xpath = _repository.getXPathComponent( businessName );
        WebDriverWait wait = new WebDriverWait( _driver , Duration.ofSeconds(5));
        wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath( xpath ))
        );
        _driver.findElement( By.xpath( xpath )).click();
    }

    public void type( String businessName, String text, boolean clearBefore ) {
        String xpath = _repository.getXPathComponent( businessName );
        WebDriverWait wait = new WebDriverWait( _driver , Duration.ofSeconds(5));
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath( xpath ))
        );
        WebElement inputField = _driver.findElement( By.xpath( xpath ));
        if ( clearBefore ) {
            inputField.clear();
        }
        inputField.sendKeys( text );
    }

    public void selectListOptionByValue( String businessName , String optionValue ) {
        String xpath = _repository.getXPathComponent( businessName );
        WebDriverWait wait = new WebDriverWait( _driver , Duration.ofSeconds(5));
        wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath( xpath ))
        );
        WebElement listElement = _driver.findElement(By.xpath( xpath ));
        Select list = new Select( listElement );
        list.selectByValue( optionValue );
    }

    public String getTextComponent( String businessName ) {
        String xpath = _repository.getXPathComponent( businessName );
        WebDriverWait wait = new WebDriverWait( _driver , Duration.ofSeconds(5));
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath( xpath ))
        );
        return _driver.findElement( By.xpath( xpath )).getText();
    }

    public void verifyThatCurrentUrlContainsText( String text ) {
        assertTrue( _driver.getCurrentUrl().contains( text ));
    }
}
