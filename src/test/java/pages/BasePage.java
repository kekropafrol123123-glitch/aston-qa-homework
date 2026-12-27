package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;

public class BasePage {

    private static PrintStream report;

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    protected JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    public static void report(String message) {
        System.out.println(message);
        try {
            if (report == null) {
                Path dir = Path.of("target");
                Files.createDirectories(dir);
                report = new PrintStream(Files.newOutputStream(dir.resolve("test-report.txt"),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING,
                        StandardOpenOption.WRITE), true, StandardCharsets.UTF_8);
            }
            report.println(message);
            report.flush();
        } catch (IOException e) {
            System.out.println("report error: " + e.getMessage());
        }
    }

    protected void log(String message) {
        report(message);
    }

    public void closeCookies() {
        By accept = By.xpath("//button[contains(translate(normalize-space(.), 'ПРИНЯТЬ', 'принять'), 'принять')]");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(accept))
                    .click();
            log("Cookie-баннер закрыт");
        } catch (Exception ignored) {
            log("Cookie-баннер не найден");
        }
    }

    protected void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}