package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainPage extends BasePage {

    private static final By PAY_SELECT = By.id("pay");
    private static final By PAYMENT_BLOCK = By.cssSelector(".pay__wrapper");
    private static final By PHONE_INPUT = By.id("connection-phone");
    private static final By AMOUNT_INPUT = By.id("connection-sum");
    private static final By EMAIL_INPUT = By.id("connection-email");

    private static final String JS_SELECT_OPTION =
            "var s = arguments[0], t = arguments[1];" +
                    "var opt = Array.from(s.options).find(function(o){ return o.text.trim() === t; });" +
                    "if (!opt) { return 'no_option'; }" +
                    "var setter = Object.getOwnPropertyDescriptor(HTMLSelectElement.prototype, 'value').set;" +
                    "setter.call(s, opt.value);" +
                    "s.dispatchEvent(new Event('input', {bubbles: true}));" +
                    "s.dispatchEvent(new Event('change', {bubbles: true}));" +
                    "return 'ok';";

    private static final String JS_PLACEHOLDERS =
            "function walk(root, out) {" +
                    "  var inputs = root.querySelectorAll('input[placeholder]');" +
                    "  for (var i = 0; i < inputs.length; i++) {" +
                    "    var el = inputs[i];" +
                    "    var r = el.getBoundingClientRect();" +
                    "    if (r.width === 0 || r.height === 0) { continue; }" +
                    "    var box = el.closest('[id^=pay]');" +
                    "    if (!box) { continue; }" +
                    "    out.push(box.id + '|' + el.getAttribute('placeholder'));" +
                    "  }" +
                    "  var all = root.querySelectorAll('*');" +
                    "  for (var j = 0; j < all.length; j++) {" +
                    "    if (all[j].shadowRoot) { walk(all[j].shadowRoot, out); }" +
                    "  }" +
                    "}" +
                    "var out = [];" +
                    "walk(document, out);" +
                    "return out;";

    private static final String JS_VALUES =
            "function walk(root, out) {" +
                    "  var inputs = root.querySelectorAll('input');" +
                    "  for (var i = 0; i < inputs.length; i++) {" +
                    "    var el = inputs[i];" +
                    "    var r = el.getBoundingClientRect();" +
                    "    if (r.width === 0 || r.height === 0) { continue; }" +
                    "    var box = el.closest('[id^=pay]');" +
                    "    if (!box) { continue; }" +
                    "    out.push(box.id + '|' + (el.value || ''));" +
                    "  }" +
                    "}" +
                    "var out = [];" +
                    "walk(document, out);" +
                    "return out;";

    public MainPage(WebDriver driver) {
        super(driver);
    }

    public void openPaymentBlock() {
        WebElement anchor;
        List<WebElement> blocks = driver.findElements(PAYMENT_BLOCK);
        if (blocks.isEmpty()) {
            anchor = wait.until(ExpectedConditions.presenceOfElementLocated(PAY_SELECT));
        } else {
            anchor = blocks.get(0);
        }
        js().executeScript("arguments[0].scrollIntoView({block: 'center'});", anchor);
        pause(800);
    }

    public String getBlockTitle() {
        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(), 'пополнение')]")));
        return title.getText().trim().replaceAll("\\s+", " ");
    }

    public boolean selectPaymentType(String optionText) {
        WebElement selectElement = wait.until(ExpectedConditions.presenceOfElementLocated(PAY_SELECT));
        Object result;
        try {
            result = js().executeScript(JS_SELECT_OPTION, selectElement, optionText);
        } catch (Exception e) {
            log("Переключение на «" + optionText + "» не удалось: " + e.getMessage());
            return false;
        }
        log("Переключение на «" + optionText + "»: " + result);
        pause(1000);
        return "ok".equals(result);
    }

    public Map<String, List<String>> getActivePlaceholders() {
        Map<String, List<String>> result = new LinkedHashMap<>();
        List<?> raw = (List<?>) js().executeScript(JS_PLACEHOLDERS);
        if (raw == null) {
            return result;
        }
        for (Object item : raw) {
            String[] parts = String.valueOf(item).split("\\|", 2);
            result.computeIfAbsent(parts[0], key -> new ArrayList<>())
                    .add(parts.length > 1 ? parts[1] : "");
        }
        return result;
    }

    public void fillCommunicationForm(String phone, String amount, String email) {
        typeInto(PHONE_INPUT, phone);
        typeInto(AMOUNT_INPUT, amount);
        typeInto(EMAIL_INPUT, email);
    }

    private void typeInto(By locator, String value) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        field.clear();
        field.sendKeys(value);
        js().executeScript("arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));", field);
    }

    public String getPhoneValue() {
        return valueOf(PHONE_INPUT);
    }

    public String getAmountValue() {
        return valueOf(AMOUNT_INPUT);
    }

    public String getEmailValue() {
        return valueOf(EMAIL_INPUT);
    }

    private String valueOf(By locator) {
        WebElement field = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        String value = field.getAttribute("value");
        return value == null ? "" : value;
    }

    public void clickContinue() {
        By[] candidates = new By[]{
                By.cssSelector("#pay-connection button"),
                By.xpath("//*[@id='pay-connection']//button"),
                By.xpath("//button[contains(normalize-space(.), 'Продолжить')]")
        };
        for (By candidate : candidates) {
            for (WebElement button : driver.findElements(candidate)) {
                if (!button.isDisplayed()) {
                    continue;
                }
                js().executeScript("arguments[0].scrollIntoView({block: 'center'});", button);
                try {
                    button.click();
                } catch (Exception e) {
                    js().executeScript("arguments[0].click();", button);
                }
                log("Кнопка «Продолжить» нажата: " + candidate);
                pause(2500);
                return;
            }
        }
        throw new IllegalStateException("Кнопка «Продолжить» не найдена");
    }
}