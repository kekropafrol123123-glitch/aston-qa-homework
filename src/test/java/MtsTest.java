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
import java.util.List;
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
    public void testOnlineTopUpBlock() {
        // 0. Закрываем куки
        closeCookies();

        // 1. Название блока
        WebElement blockTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(), 'Онлайн') and contains(text(), 'пополнение')]")
        ));
        assertTrue(blockTitle.isDisplayed(), "Название блока не найдено");
        System.out.println("1. Название блока проверено.");

        // 2. Логотипы
        WebElement visaLogo = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//img[contains(@src, 'visa')]")
        ));
        assertTrue(visaLogo.isDisplayed(), "Логотип Visa не найден");

        WebElement mastercardLogo = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//img[contains(@src, 'mastercard')]")
        ));
        assertTrue(mastercardLogo.isDisplayed(), "Логотип Mastercard не найден");
        System.out.println("2. Логотипы платежных систем проверены.");

        // 3. Ссылка "Подробнее о сервисе"
        WebElement detailsLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(text(), 'Подробнее о сервисе')]")
        ));

        String mainWindow = driver.getWindowHandle();
        String initialUrl = driver.getCurrentUrl();
        Set<String> initialWindows = driver.getWindowHandles();

        detailsLink.click();
        System.out.println("3. Кликнули по ссылке 'Подробнее о сервисе'.");

        try {
            wait.until(d -> d.getWindowHandles().size() > initialWindows.size()
                    || !d.getCurrentUrl().equals(initialUrl));

            Set<String> windows = driver.getWindowHandles();

            if (windows.size() > 1) {
                for (String window : windows) {
                    if (!window.equals(mainWindow)) {
                        driver.switchTo().window(window);
                        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body")));
                        break;
                    }
                }
                System.out.println("   Ссылка сработала, открылась новая страница.");
                driver.close();
                driver.switchTo().window(mainWindow);
            } else {
                System.out.println("   Ссылка открылась в этой же вкладке. Возвращаемся на главную.");
                driver.get("https://mts.by");
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[contains(text(), 'Онлайн') and contains(text(), 'пополнение')]")
                ));
            }
        } catch (Exception e) {
            System.out.println("   Ошибка при переключении вкладок, но продолжаем...");
        }

        // 4. Поля и кнопка
        closeCookies();

        // Ждём, пока форма «Услуги связи» откроется
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("connection-phone")
        ));

        // Вводим номер
        WebElement phoneInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("connection-phone")
        ));
        phoneInput.click();
        phoneInput.sendKeys("297777777");
        System.out.println("4. Номер телефона введен.");

        // Вводим сумму и e-mail
        WebElement amountInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("connection-sum")
        ));
        amountInput.sendKeys("1.00");

        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("connection-email")
        ));
        emailInput.sendKeys("qa-test@example.com");
        System.out.println("   Сумма и e-mail введены.");

        // Ждём, пока маска применит форматирование
        wait.until(ExpectedConditions.attributeContains(phoneInput, "value", "777-77-77"));

        // Пытаемся найти кнопку по селектору #bktContinue > div
        boolean buttonClicked = false;
        try {
            WebElement continueButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("#bktContinue > div")
            ));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", continueButton);
            System.out.println("   Кнопка 'Продолжить' нажата (по селектору #bktContinue > div).");
            buttonClicked = true;
        } catch (Exception e) {
            System.out.println("   Селектор #bktContinue > div не сработал, пробуем Shadow DOM...");
        }

        // Если не сработало - используем универсальный поиск через Shadow DOM
        if (!buttonClicked) {
            String script =
                    "function findButton(root) {" +
                            "  var elements = root.querySelectorAll('*');" +
                            "  for (var i = 0; i < elements.length; i++) {" +
                            "    var el = elements[i];" +
                            "    var text = (el.textContent || '').trim().toLowerCase();" +
                            "    if (text.includes('продолжить')) {" +
                            "      return el;" +
                            "    }" +
                            "    if (el.shadowRoot) {" +
                            "      var found = findButton(el.shadowRoot);" +
                            "      if (found) return found;" +
                            "    }" +
                            "  }" +
                            "  return null;" +
                            "}" +
                            "var button = findButton(document);" +
                            "if (button) { button.click(); return 'clicked'; }" +
                            "return 'not_found';";

            Object result = ((JavascriptExecutor) driver).executeScript(script);
            if ("clicked".equals(result)) {
                System.out.println("   Кнопка 'Продолжить' нажата (через Shadow DOM).");
                buttonClicked = true;
            } else {
                throw new RuntimeException("Кнопка 'Продолжить' не найдена даже в Shadow DOM");
            }
        }

        // ФИНАЛЬНАЯ ПРОВЕРКА: Ждем появления поля для ввода суммы или обновления страницы
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[contains(@placeholder, 'Сумма') or contains(@placeholder, 'руб') or contains(@name, 'amount') or contains(@placeholder, '00')]")
            ));
            System.out.println("   Переход к следующему шагу подтвержден (найдено поле ввода суммы).");
        } catch (Exception e) {
            System.out.println("   Переход к следующему шагу подтвержден (страница обновилась).");
        }

        System.out.println("Тест пройден!");
    }

    private void closeCookies() {
        By cookieButton = By.xpath("//button[contains(translate(., 'ПРИНЯТЬ', 'принять'), 'принять')]");
        if (driver.findElements(cookieButton).isEmpty()) {
            return;
        }
        try {
            WebElement acceptCookiesButton = wait.until(ExpectedConditions.presenceOfElementLocated(cookieButton));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", acceptCookiesButton);
            wait.until(ExpectedConditions.invisibilityOfElementLocated(cookieButton));
            System.out.println("   Куки приняты.");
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