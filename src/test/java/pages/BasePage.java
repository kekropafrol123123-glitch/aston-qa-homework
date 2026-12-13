package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void closeCookies() {
        try {
            // Ждем, пока кнопка появится, и кликаем через JS
            WebElement acceptCookiesButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//button[contains(translate(., 'ПРИНЯТЬ', 'принять'), 'принять')]")
            ));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", acceptCookiesButton);
            // Ждем, пока баннер исчезнет
            wait.until(ExpectedConditions.invisibilityOf(acceptCookiesButton));
        } catch (Exception e) {
            // Если баннера нет, просто идем дальше
        }
    }
}