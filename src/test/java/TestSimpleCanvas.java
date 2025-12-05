import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;

import java.io.File;
import java.io.IOException;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestSimpleCanvas {

    public final String url = "https://www.williammalone.com/articles/create-html5-canvas-javascript-drawing-app/";
    WebDriver driver;


    @BeforeEach
    public void setUp() {
         WebDriverManager.chromedriver().setup();
         driver = new ChromeDriver();
         driver.manage().window().maximize();
         driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
         driver.get( url );


         driver.switchTo().newWindow( WindowType.TAB );
         driver.switchTo().newWindow( WindowType.TAB );

        for( String id : driver.getWindowHandles()) {
             driver.switchTo( ).window( id );
             System.out.println("Titre fenetre : " + driver.getTitle());
         }

         String[] leshandles = driver.getWindowHandles().toArray(new String[0]);
         driver.switchTo().window( leshandles[0]);

    }

    @Test
    public void testDrawingASquareAndTakeScreenshot() throws IOException {
        // Trouver le canvas

        WebElement canvas = driver.findElement(By.xpath("//canvas[@id='canvasSimple']"));
        // Créer un objet Action
        Actions drawingSquare = new Actions( driver );
        // Faire une chaine d'actions

        drawingSquare.moveToElement( canvas , -100 , -100 )
                .click( canvas)
          // pointer en 10,10 et rester bouton appuyé
                .clickAndHold( canvas )
          // bouger vers la droite de 200 pixels
                .moveByOffset(100,0)
          // bouger vers le bas de 200 pixels
                .moveByOffset( 0, 100 )
          // bouger vers la gauche de 200 pixels
                .moveByOffset( -100, 0)
          // bouger vers le haut de 200 pixels
                .moveByOffset( 0 , -100 )
                .release( canvas );
        // Déclencher la chaine d'actions
        drawingSquare.build().perform();
        // Faire une copie d'écran vers c:\selenium\square.png
        screenCopy( "c:\\selenium\\square.png");

        String html = driver.getPageSource();
        assertTrue( html.contains("William Malone"));

    }

    public void screenCopy( String path ) throws IOException {
        File scrFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        FileUtils.copyFile(scrFile, new File( path ));
    }



    @AfterEach
    public void tearDown() {

        driver.quit();
    }


}
