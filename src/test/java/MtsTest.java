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
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MtsTest {

    private static final String BASE_URL = "https://www.mts.by/";
    private static final String PHONE = "297777777";
    private static final String AMOUNT = "1.00";
    private static final String EMAIL = "qa-test@example.com";

    private static final By BLOCK_TITLE =
            By.xpath("//*[contains(text(), 'Онлайн') and contains(text(), 'пополнение')]");
    private static final By DETAILS_LINK =
            By.xpath("//*[contains(text(), 'Подробнее о сервисе')]");
    private static final By PAYMENT_FRAME =
            By.cssSelector("iframe[src*='bepaid'], iframe[src*='checkout']");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(BASE_URL);
        closeCookies();
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void testOnlineTopUpBlock() {
        WebElement blockTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(BLOCK_TITLE));
        String titleText = blockTitle.getText().trim().replaceAll("\\s+", " ");
        assertAll(
                () -> assertTrue(blockTitle.isDisplayed(), "Заголовок блока не отображается"),
                () -> assertTrue(titleText.toLowerCase().contains("онлайн")
                                && titleText.toLowerCase().contains("пополнение"),
                        "Неожиданный заголовок блока: " + titleText)
        );
        System.out.println("1. Заголовок блока: " + titleText);

        List<String> missing = new ArrayList<>();
        for (String logo : List.of("visa", "mastercard")) {
            By locator = By.xpath("//img[contains(translate(@src,"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'), '" + logo + "')]");
            List<WebElement> logos = driver.findElements(locator);
            if (logos.isEmpty() || !logos.get(0).isDisplayed()) {
                missing.add(logo);
            }
        }
        assertTrue(missing.isEmpty(), "Не отображаются логотипы: " + missing);
        System.out.println("2. Логотипы платёжных систем отображаются.");

        String mainWindow = driver.getWindowHandle();
        Set<String> windowsBefore = driver.getWindowHandles();
        String urlBefore = driver.getCurrentUrl();

        wait.until(ExpectedConditions.elementToBeClickable(DETAILS_LINK)).click();
        wait.until(d -> d.getWindowHandles().size() > windowsBefore.size()
                || !d.getCurrentUrl().equals(urlBefore));

        if (driver.getWindowHandles().size() > windowsBefore.size()) {
            for (String handle : driver.getWindowHandles()) {
                if (!handle.equals(mainWindow)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }
            assertNotEquals(urlBefore, driver.getCurrentUrl(),
                    "Новая вкладка открылась на том же адресе");
            System.out.println("3. Ссылка открылась в новой вкладке: " + driver.getCurrentUrl());
            driver.close();
            driver.switchTo().window(mainWindow);
        } else {
            assertNotEquals(urlBefore, driver.getCurrentUrl(),
                    "Ссылка «Подробнее о сервисе» не привела к переходу");
            System.out.println("3. Ссылка открылась в текущей вкладке: " + driver.getCurrentUrl());
            driver.navigate().back();
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(BLOCK_TITLE));
        closeCookies();

        WebElement phoneInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("connection-phone")));
        phoneInput.clear();
        phoneInput.sendKeys(PHONE);

        WebElement amountInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("connection-sum")));
        amountInput.clear();
        amountInput.sendKeys(AMOUNT);

        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("connection-email")));
        emailInput.clear();
        emailInput.sendKeys(EMAIL);

        wait.until(ExpectedConditions.attributeContains(phoneInput, "value", "777-77-77"));

        assertAll(
                () -> assertTrue(phoneInput.getAttribute("value").replaceAll("\\D", "").contains(PHONE),
                        "Телефон не попал в поле: " + phoneInput.getAttribute("value")),
                () -> assertTrue(amountInput.getAttribute("value").trim().startsWith("1"),
                        "Сумма не попала в поле: " + amountInput.getAttribute("value")),
                () -> assertEquals(EMAIL, emailInput.getAttribute("value").trim(),
                        "E-mail не попал в поле")
        );
        System.out.println("4. Форма заполнена: " + phoneInput.getAttribute("value")
                + " / " + amountInput.getAttribute("value")
                + " / " + emailInput.getAttribute("value"));

        Set<String> handlesBefore = driver.getWindowHandles();
        assertTrue(clickContinue(), "Кнопка «Продолжить» не найдена");
        System.out.println("5. Кнопка «Продолжить» нажата.");

        assertTrue(paymentDialogOpened(handlesBefore), "Диалоговое окно оплаты не открылось");
        System.out.println("6. Диалоговое окно оплаты открыто и загружено.");
    }

    private boolean clickContinue() {
        List<By> candidates = List.of(
                By.cssSelector("#pay-connection button"),
                By.xpath("//*[@id='pay-connection']//button"),
                By.xpath("//button[contains(normalize-space(.), 'Продолжить')]")
        );
        for (By candidate : candidates) {
            for (WebElement button : driver.findElements(candidate)) {
                if (!button.isDisplayed()) {
                    continue;
                }
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block: 'center'});", button);
                try {
                    button.click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
                }
                return true;
            }
        }
        return false;
    }

    private boolean paymentDialogOpened(Set<String> handlesBefore) {
        try {
            wait.until(d -> d.getWindowHandles().size() > handlesBefore.size()
                    || !d.findElements(PAYMENT_FRAME).isEmpty());
        } catch (Exception e) {
            return false;
        }

        if (driver.getWindowHandles().size() > handlesBefore.size()) {
            for (String handle : driver.getWindowHandles()) {
                if (!handlesBefore.contains(handle)) {
                    driver.switchTo().window(handle);
                    break;
                }
            }
            return waitForControls();
        }

        driver.switchTo().frame(driver.findElement(PAYMENT_FRAME));
        boolean result = waitForControls();
        driver.switchTo().defaultContent();
        return result;
    }

    private boolean waitForControls() {
        try {
            return wait.until(d -> hasVisibleControls());
        } catch (Exception e) {
            return false;
        }
    }

    private boolean hasVisibleControls() {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "function walk(root) {" +
                        "  var nodes = root.querySelectorAll('button, input, textarea, select');" +
                        "  for (var i = 0; i < nodes.length; i++) {" +
                        "    var r = nodes[i].getBoundingClientRect();" +
                        "    if (r.width > 0 && r.height > 0) { return true; }" +
                        "  }" +
                        "  var all = root.querySelectorAll('*');" +
                        "  for (var j = 0; j < all.length; j++) {" +
                        "    if (all[j].shadowRoot && walk(all[j].shadowRoot)) { return true; }" +
                        "  }" +
                        "  return false;" +
                        "}" +
                        "return walk(document);");
        return Boolean.TRUE.equals(result);
    }

    private void closeCookies() {
        By cookieButton = By.xpath(
                "//button[contains(translate(normalize-space(.), 'ПРИНЯТЬ', 'принять'), 'принять')]");
        try {
            WebElement accept = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.presenceOfElementLocated(cookieButton));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", accept);
        } catch (Exception ignored) {
        }
    }
}