package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class MainPage extends BasePage {

    public MainPage(WebDriver driver) {
        super(driver);
    }

    public void scrollToBlock() {
        try {
            WebElement block = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), 'Онлайн пополнение')]")
            ));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", block);
            Thread.sleep(1500);
        } catch (Exception e) {
            System.out.println("Блок 'Онлайн пополнение' не найден");
        }
    }

    public void clickPaymentTab(String tabName) {
        try {
            WebElement tab = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), '" + tabName + "')]")
            ));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", tab);
            Thread.sleep(1000);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", tab);
            Thread.sleep(1000);
        } catch (Exception e) {
            System.out.println("Ошибка переключения вкладки: " + tabName);
        }
    }

    public String getInputPlaceholder() {
        try {
            // Ищем все поля ввода на странице
            List<WebElement> inputs = driver.findElements(By.xpath("//input"));
            for (WebElement input : inputs) {
                if (input.isDisplayed()) {
                    String placeholder = input.getAttribute("placeholder");
                    if (placeholder != null && !placeholder.isEmpty()) {
                        return placeholder;
                    }
                }
            }
            return "Поле найдено (без подсказки)";
        } catch (Exception e) {
            return "Поле не найдено";
        }
    }

    public void enterPhoneNumber(String phone) throws InterruptedException {
        Thread.sleep(1000);
        List<WebElement> inputs = driver.findElements(By.xpath("//input"));
        for (WebElement input : inputs) {
            if (input.isDisplayed()) {
                // Вводим текст через JS, чтобы React/Vue сайта МТС это "увидел"
                ((JavascriptExecutor) driver).executeScript("arguments[0].focus();", input);
                ((JavascriptExecutor) driver).executeScript("arguments[0].value = '" + phone + "';", input);
                ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", input);
                ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", input);
                System.out.println("Номер телефона введен.");
                return;
            }
        }
    }

    public void clickContinueButton() throws InterruptedException {
        Thread.sleep(1000);
        try {
            // Ищем кнопку по тексту или атрибуту value, так как тег может быть разным
            WebElement continueButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(translate(text(), 'ПРОДОЛЖИТЬ', 'продолжить'), 'продолжить') or contains(translate(@value, 'ПРОДОЛЖИТЬ', 'продолжить'), 'продолжить')]")
            ));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", continueButton);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", continueButton);
            System.out.println("Кнопка 'Продолжить' нажата.");
        } catch (Exception e) {
            System.out.println("Кнопка 'Продолжить' не найдена.");
        }
    }
}