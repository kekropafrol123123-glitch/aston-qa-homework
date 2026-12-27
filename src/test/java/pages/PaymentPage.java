package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PaymentPage extends BasePage {

    private static final String JS_TREE =
            "function walk(root, nodes) {" +
                    "  var list = root.querySelectorAll('input, textarea, select, button');" +
                    "  for (var i = 0; i < list.length; i++) { nodes.push(list[i]); }" +
                    "  var all = root.querySelectorAll('*');" +
                    "  for (var j = 0; j < all.length; j++) {" +
                    "    if (all[j].shadowRoot) { walk(all[j].shadowRoot, nodes); }" +
                    "  }" +
                    "}" +
                    "var nodes = [];" +
                    "walk(document, nodes);" +
                    "var out = [];" +
                    "for (var k = 0; k < nodes.length; k++) {" +
                    "  var el = nodes[k];" +
                    "  var r = el.getBoundingClientRect();" +
                    "  out.push(el.tagName.toLowerCase() + '|type=' + (el.getAttribute('type') || '-')" +
                    "    + '|name=' + (el.getAttribute('name') || '-')" +
                    "    + '|id=' + (el.getAttribute('id') || '-')" +
                    "    + '|ph=' + (el.getAttribute('placeholder') || '-')" +
                    "    + '|vis=' + (r.width > 0 && r.height > 0));" +
                    "}" +
                    "return out;";

    private static final String JS_TEXT =
            "function walk(root, out) {" +
                    "  var all = root.querySelectorAll('*');" +
                    "  for (var i = 0; i < all.length; i++) {" +
                    "    var el = all[i];" +
                    "    if (el.shadowRoot) {" +
                    "      var t = (el.shadowRoot.textContent || '').replace(/\\s+/g, ' ').trim();" +
                    "      if (t) { out.push(t); }" +
                    "      walk(el.shadowRoot, out);" +
                    "    }" +
                    "  }" +
                    "}" +
                    "var out = [];" +
                    "var body = (document.body ? document.body.textContent : '').replace(/\\s+/g, ' ').trim();" +
                    "if (body) { out.push(body); }" +
                    "walk(document, out);" +
                    "return out.join(' ');";

    private boolean opened;

    public PaymentPage(WebDriver driver) {
        super(driver);
    }

    public void openPaymentDialog(Set<String> handlesBefore) {
        if (newTabAppeared(handlesBefore)) {
            log("Окно оплаты открылось в новой вкладке: " + safeUrl());
        } else if (enterPaymentFrame()) {
            log("Переключились во фрейм оплаты");
        } else {
            log("Платёжный фрейм не найден");
        }

        opened = awaitContent(25);
        log("Содержимое окна оплаты отрисовано: " + opened);
        logElementDescriptions();
        logWidgetText();
    }

    public boolean isDialogOpened() {
        return opened;
    }

    public boolean hasVisibleControls() {
        for (String item : elementDescriptions()) {
            if (item.endsWith("vis=true")) {
                return true;
            }
        }
        return false;
    }

    public boolean hasCardFields() {
        for (String item : elementDescriptions()) {
            if (item.contains("карт")) {
                return true;
            }
        }
        return false;
    }

    public boolean isTextPresent(String value) {
        String text = widgetText();
        if (text.contains(value)) {
            return true;
        }
        String digits = value.replaceAll("\\D", "");
        if (digits.isEmpty()) {
            return false;
        }
        return text.replaceAll("\\D", "").contains(digits);
    }

    public List<String> elementDescriptions() {
        List<?> raw = (List<?>) js().executeScript(JS_TREE);
        List<String> result = new ArrayList<>();
        if (raw != null) {
            for (Object item : raw) {
                result.add(String.valueOf(item));
            }
        }
        return result;
    }

    public String widgetText() {
        String text = String.valueOf(js().executeScript(JS_TEXT));
        return text.replaceAll("\\s+", " ").trim();
    }

    private boolean newTabAppeared(Set<String> handlesBefore) {
        Set<String> now = driver.getWindowHandles();
        if (now.size() <= handlesBefore.size()) {
            return false;
        }
        for (String handle : now) {
            if (!handlesBefore.contains(handle)) {
                driver.switchTo().window(handle);
                return true;
            }
        }
        return false;
    }

    private boolean enterPaymentFrame() {
        for (int attempt = 0; attempt < 30; attempt++) {
            driver.switchTo().defaultContent();
            for (WebElement frame : driver.findElements(By.tagName("iframe"))) {
                String marker = (safeAttr(frame, "src") + " " + safeAttr(frame, "id") + " "
                        + safeAttr(frame, "name")).toLowerCase();
                if (marker.contains("bepaid") || marker.contains("checkout")) {
                    try {
                        driver.switchTo().frame(frame);
                        return true;
                    } catch (Exception e) {
                        log("Попытка входа во фрейм: " + e.getClass().getSimpleName());
                    }
                }
            }
            pause(1000);
        }
        return false;
    }

    private boolean awaitContent(int seconds) {
        long deadline = System.currentTimeMillis() + seconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            if (!elementDescriptions().isEmpty()) {
                return true;
            }
            pause(700);
        }
        return false;
    }

    private void logElementDescriptions() {
        List<String> items = elementDescriptions();
        log("Элементы окна оплаты (" + items.size() + "):");
        for (String item : items) {
            log("    " + item);
        }
    }

    private void logWidgetText() {
        String text = widgetText();
        log("Текст окна оплаты: " + (text.length() > 700 ? text.substring(0, 700) + "..." : text));
    }

    private String safeUrl() {
        try {
            return driver.getCurrentUrl();
        } catch (Exception e) {
            return "n/a";
        }
    }

    private String safeAttr(WebElement element, String name) {
        try {
            return String.valueOf(element.getAttribute(name));
        } catch (Exception e) {
            return "";
        }
    }

    public void returnToMainContent() {
        driver.switchTo().defaultContent();
    }
}