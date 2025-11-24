package orga.rega.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import orga.rega.core.BasePage;
import orga.rega.utils.TestDataReader;

import java.util.Map;

public class LoginPage extends BasePage {

    private final Map<String, TestDataReader.Locator> locators;
    private final Map<String, Object> data;

    public LoginPage(WebDriver driver, TestDataReader reader) {
        super(driver);
        this.locators = reader.getPageLocators("LoginPage");
        this.data = reader.getPageData("LoginPage");
    }

    private By by(String key) {
        TestDataReader.Locator loc = locators.get(key);
        if (loc == null) throw new RuntimeException("Missing locator: " + key);
        switch (loc.type.toLowerCase()) {
            case "id": return By.id(loc.value);
            case "name": return By.name(loc.value);
            case "css": return By.cssSelector(loc.value);
            case "xpath": return By.xpath(loc.value);
            default: throw new RuntimeException("Unknown locator type: " + loc.type);
        }
    }

    private String getStringData(String key, String fallback) {
        Object o = data.get(key);
        if (o == null) return fallback;
        if (o instanceof java.util.List) {
            java.util.List<?> l = (java.util.List<?>) o;
            return l.isEmpty() ? fallback : String.valueOf(l.get(0));
        }
        return String.valueOf(o);
    }

    // simple actions that read data from the sheet automatically
    public void enterUsername() {
        String v = getStringData("username", "");
        WebElement e = find(by("username"));
        e.clear();
        e.sendKeys(v);
    }

    public void enterPassword() {
        String v = getStringData("password", "");
        WebElement e = find(by("password"));
        e.clear();
        e.sendKeys(v);
    }

    public void clickLogin() {
        click(by("loginBtn"));
    }
}
