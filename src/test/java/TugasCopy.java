import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class TugasCopy {
    static WebDriver driver;
    static WebDriverWait wait;

    @BeforeAll
    public static void openBrowser() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void NoSuchElementException() {
        driver.get("https://practicetestautomation.com/practice-test-exceptions/");

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        WebElement btnAdd = driver.findElement(By.id("add_btn"));
        btnAdd.click();

        // Using explicit wait for the new input field
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#row2 input.input-field")));
    }

    @Test
    public void ElementNotInteractableException() {
        driver.get("https://practicetestautomation.com/practice-test-exceptions/");

        // Small delay after page load (demonstration only - better to use explicit waits)
        try {
            Thread.sleep(500); // 0.5 second delay
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Step 2: Click Add button
        WebElement btnAdd = driver.findElement(By.id("add_btn"));
        btnAdd.click();

        // Step 3: Wait for input field to be interactable with polling
        WebElement secondRowInput = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("#row2 input.input-field")));

        // Step 4: Fill input with small delay between actions
        secondRowInput.sendKeys("B");
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        secondRowInput.sendKeys("akso");

        // Step 5: Click Save button with explicit wait
        WebElement btnSave = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@id='row2']//button[@name='Save']")));
        btnSave.click();

        // Step 6: Verify confirmation appears with fluent wait
        Wait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class);

        WebElement confirmationMsg = fluentWait.until(driver -> {
            WebElement element = driver.findElement(By.id("confirmation"));
            return element.isDisplayed() ? element : null;
        });

        assertTrue(confirmationMsg.getText().contains("Row 2 was saved"));
    }

    @Test
    public void InvalidElementStateException() {
        driver.get("https://practicetestautomation.com/practice-test-exceptions/");

        // 1. Click Edit button with explicit wait
        WebElement editBtn = wait.until((ExpectedConditions.elementToBeClickable(By.id("edit_btn"))));
        editBtn.click();

        // 2. Wait for input field to be enabled with custom condition
        WebElement inputField = wait.until(driver -> {
            WebElement element = driver.findElement(By.className("input-field"));
            return element.isEnabled() ? element : null;
        });

        // 3. Clear input field with small delay
        inputField.clear();
        try {
            Thread.sleep(300); // Small delay after clear
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // 4. Type new text with character-by-character delay (simulation)
        String text = "Mie Ayam";
        for (char c : text.toCharArray()) {
            inputField.sendKeys(String.valueOf(c));
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // 5. Click Save button
        WebElement saveBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("save_btn")));
        saveBtn.click();

        // 6. Wait for input to become disabled again
        wait.until(driver -> {
            WebElement element = driver.findElement(By.className("input-field"));
            return !element.isEnabled();
        });

        // Verify saved value
        WebElement disabledInput = driver.findElement(By.className("input-field"));
        assertEquals("Mie Ayam", disabledInput.getAttribute("value"), "Text tidak sesuai dengan yang diinput");
    }

    @Test
    public void StaleElementReferenceExceptionTest() {
        driver.get("https://practicetestautomation.com/practice-test-exceptions/");

        // 1. Find instruction element with wait
        WebElement instructionText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("instructions")));

        // 2. Verify element is displayed
        assertTrue(instructionText.isDisplayed(), "Push \"Add\" button to add another row");

        // Small delay before clicking (demonstration)
        try {
            Thread.sleep(800);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // 3. Click Add button
        WebElement addButton = driver.findElement(By.id("add_btn"));
        addButton.click();

        // 4. Wait for element to become stale with explicit wait
        wait.until(ExpectedConditions.stalenessOf(instructionText));

        // Additional verification
        assertThrows(StaleElementReferenceException.class, () -> {
            instructionText.getText();
        }, "Should throw StaleElementReferenceException when interacting with removed element");
    }

    @Test
    public void TimeoutExceptionTest() {
        driver.get("https://practicetestautomation.com/practice-test-exceptions/");

        // Small delay after navigation
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // 1. Click Add button
        WebElement addButton = driver.findElement(By.id("add_btn"));
        addButton.click();

        // 2. Setup short wait (3 seconds)
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

        // 3. Verify TimeoutException occurs
        assertThrows(TimeoutException.class, () -> {
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("#row2 input.input-field")));
        }, "Should throw TimeoutException because 3 seconds is not enough");

        // 4. Verify with sufficient wait (10 seconds)
        WebElement secondInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#row2 input.input-field")));
        assertTrue(secondInput.isDisplayed(), "Second input field should be visible with sufficient wait time");
    }

    @AfterAll
    public static void closeBrowser() {
        try {
            Thread.sleep(1000); // Small delay before quitting
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        driver.quit();
    }
}
