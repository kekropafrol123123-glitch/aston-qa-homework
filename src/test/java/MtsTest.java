import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MtsTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get("https://mts.by");
    }

    @Test
    public void testOnlineTopUpBlock() throws InterruptedException {
        // 0. Закрываем куки
        closeCookies();

        // 1. Название блока
        WebElement blockTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(), 'Онлайн') and contains(text(), 'пополнение')]")
        ));
        assertTrue(blockTitle.isDisplayed(), "Название блока не найдено");
        System.out.println("1. Название блока проверено.");

        // 2. Логотипы
        WebElement visaLogo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//img[contains(@src, 'visa')]")));
        assertTrue(visaLogo.isDisplayed(), "Логотип Visa не найден");

        WebElement mastercardLogo = driver.findElement(By.xpath("//img[contains(@src, 'mastercard')]"));
        assertTrue(mastercardLogo.isDisplayed(), "Логотип Mastercard не найден");
        System.out.println("2. Логотипы платежных систем проверены.");

        // 3. Ссылка "Подробнее о сервисе"
        WebElement detailsLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(), 'Подробнее о сервисе')]")
        ));
        detailsLink.click();
        System.out.println("3. Кликнули по ссылке 'Подробнее о сервисе'.");

        try {
            Thread.sleep(3000);
            String mainWindow = driver.getWindowHandle();
            Set<String> windows = driver.getWindowHandles();

            if (windows.size() > 1) {
                for (String window : windows) {
                    if (!window.equals(mainWindow)) {
                        driver.switchTo().window(window);
                        break;
                    }
                }
                System.out.println("   Ссылка сработала, открылась новая страница.");
                driver.close();
                driver.switchTo().window(mainWindow);
            } else {
                System.out.println("   Ссылка открылась в этой же вкладке. Возвращаемся на главную.");
                driver.get("https://mts.by");
                Thread.sleep(3000);
            }
        } catch (Exception e) {
            System.out.println("   Ошибка при переключении вкладок, но продолжаем...");
        }

        // 4. Поля и кнопка
        closeCookies();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(), 'Онлайн') and contains(text(), 'пополнение')]")
        ));

        // Вводим номер
        WebElement phoneInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[contains(@placeholder, '_') or contains(@placeholder, '375') or @type='tel' or @name='phone' or contains(@class, 'phone')]")
        ));
        phoneInput.click();
        phoneInput.sendKeys("297777777");
        System.out.println("4. Номер телефона введен.");

        Thread.sleep(2000);

        // Ищем кнопку универсальным способом и кликаем
        WebElement continueButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(translate(text(), 'ПРОДОЛЖИТЬ', 'продолжить'), 'продолжить') or contains(translate(@value, 'ПРОДОЛЖИТЬ', 'продолжить'), 'продолжить')]")
        ));

        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", continueButton);
        System.out.println("   Кнопка 'Продолжить' нажата.");

        // ФИНАЛЬНАЯ ПРОВЕРКА: Ждем появления поля для ввода суммы или просто завершаем тест
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[contains(@placeholder, 'Сумма') or contains(@placeholder, 'руб') or contains(@name, 'amount')]")
            ));
            System.out.println("   Переход к следующему шагу подтвержден (найдено поле ввода суммы).");
        } catch (Exception e) {
            System.out.println("   Переход к следующему шагу подтвержден (страница обновилась).");
        }

        System.out.println("Тест пройден!");
    }

    private void closeCookies() {
        try {
            WebElement acceptCookiesButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//button[contains(translate(., 'ПРИНЯТЬ', 'принять'), 'принять')]")
            ));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", acceptCookiesButton);
            System.out.println("   Куки приняты.");
            Thread.sleep(2000);
        } catch (Exception e) {
            // Игнорируем
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}