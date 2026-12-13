package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class PaymentPage extends BasePage {

    public PaymentPage(WebDriver driver) {
        super(driver);
    }

    public boolean isPaymentDetailsDisplayed() {
        try {
            // Проверяем наличие элементов окна оплаты (Сумма, Номер карты, Оплата)
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(text(), 'Оплата') or contains(text(), 'Сумма') or contains(text(), 'Номер карты') or contains(text(), 'Карта')]")
            ));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isPhoneNumberDisplayed(String phone) {
        try {
            WebElement phoneElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(text(), '" + phone + "')]")
            ));
            return phoneElement.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isCardFieldDisplayed() {
        try {
            WebElement cardField = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//input[contains(@placeholder, 'омер карты') or @name='cardNumber' or @id='cardNumber' or contains(@class, 'card')]")
            ));
            return cardField.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}