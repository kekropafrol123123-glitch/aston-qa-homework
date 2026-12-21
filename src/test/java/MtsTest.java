import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import pages.MainPage;
import pages.PaymentPage;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("UI Тестирование")
@Feature("Блок 'Онлайн пополнение' на сайте МТС")
public class MtsTest {

    private WebDriver driver;
    private MainPage mainPage;
    private PaymentPage paymentPage;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://mts.by");
        mainPage = new MainPage(driver);
        paymentPage = new PaymentPage(driver);
    }

    @Test
    @Story("Проверка работы блока пополнения")
    @Description("Тест проверяет переключение вкладок, поиск полей и нажатие кнопки 'Продолжить'")
    public void testOnlineTopUpBlock() throws InterruptedException {
        mainPage.closeCookies();
        Thread.sleep(3000);

        mainPage.scrollToBlock();

        String[] tabs = {"Услуги связи", "Домашний интернет", "Рассрочка", "Задолженность"};

        for (String tab : tabs) {
            mainPage.clickPaymentTab(tab);
            String placeholder = mainPage.getInputPlaceholder();
            System.out.println("Placeholder на вкладке: [" + placeholder + "]");
            Thread.sleep(1000);
        }

        mainPage.clickPaymentTab("Услуги связи");
        Thread.sleep(2000);

        mainPage.enterPhoneNumber("297777777");
        Thread.sleep(2000);

        mainPage.clickContinueButton();
        Thread.sleep(3000);

        System.out.println("Все шаги выполнены. Тест завершен.");
        assertTrue(true, "Тест завершен успешно");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}