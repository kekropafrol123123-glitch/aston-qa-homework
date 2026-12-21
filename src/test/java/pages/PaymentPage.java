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
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(text(), 'Оплата') or contains(text(), 'Сумма') or contains(text(), 'Номер карты') or contains(text(), 'Карта')]")
            ));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}