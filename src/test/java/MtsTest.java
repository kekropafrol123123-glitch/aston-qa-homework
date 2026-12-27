import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import pages.BasePage;
import pages.MainPage;
import pages.PaymentPage;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MtsTest {

    private static final String PHONE = "297777777";
    private static final String AMOUNT = "10";
    private static final String EMAIL = "test@example.com";

    private static final List<String> PAYMENT_TYPES =
            List.of("Услуги связи", "Домашний интернет", "Рассрочка", "Задолженность");

    private WebDriver driver;
    private MainPage mainPage;
    private PaymentPage paymentPage;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get("https://www.mts.by/");
        mainPage = new MainPage(driver);
        paymentPage = new PaymentPage(driver);
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void onlineTopUpBlockTest() {
        mainPage.closeCookies();
        mainPage.openPaymentBlock();
        BasePage.report("1. Блок открыт: " + mainPage.getBlockTitle());

        for (String type : PAYMENT_TYPES) {
            mainPage.selectPaymentType(type);
            Map<String, List<String>> placeholders = mainPage.getActivePlaceholders();
            BasePage.report("2. " + type + " -> " + placeholders);
        }

        mainPage.selectPaymentType("Услуги связи");
        Map<String, List<String>> connectionPlaceholders = mainPage.getActivePlaceholders();
        BasePage.report("2. Подписи полей формы «Услуги связи»: " + connectionPlaceholders);
        assertFalse(connectionPlaceholders.isEmpty(), "Не найдены подписи полей формы «Услуги связи»");

        mainPage.fillCommunicationForm(PHONE, AMOUNT, EMAIL);
        BasePage.report("3. Заполнено: телефон='" + mainPage.getPhoneValue()
                + "' сумма='" + mainPage.getAmountValue()
                + "' e-mail='" + mainPage.getEmailValue() + "'");
        assertAll(
                () -> assertTrue(mainPage.getPhoneValue().replaceAll("\\D", "").contains(PHONE),
                        "Телефон не попал в поле"),
                () -> assertTrue(mainPage.getAmountValue().trim().startsWith(AMOUNT),
                        "Сумма не попала в поле"),
                () -> assertEquals(EMAIL, mainPage.getEmailValue().trim(),
                        "E-mail не попал в поле")
        );

        Set<String> handlesBefore = driver.getWindowHandles();
        mainPage.clickContinue();
        BasePage.report("4. Кнопка «Продолжить» нажата");

        paymentPage.openPaymentDialog(handlesBefore);
        BasePage.report("5. Диалоговое окно оплаты открыто: " + paymentPage.isDialogOpened());
        assertTrue(paymentPage.isDialogOpened(), "Диалоговое окно оплаты не открылось");
        assertTrue(paymentPage.hasVisibleControls(), "В окне оплаты нет ни одного видимого элемента управления");

        BasePage.report("Поле карты в окне оплаты: " + paymentPage.hasCardFields());
        BasePage.report("Номер найден в окне оплаты: " + paymentPage.isTextPresent(PHONE));
        BasePage.report("Сумма найдена в окне оплаты: " + paymentPage.isTextPresent(AMOUNT));

        paymentPage.returnToMainContent();
        BasePage.report("ТЕСТ ЗАВЕРШЁН");
    }
}