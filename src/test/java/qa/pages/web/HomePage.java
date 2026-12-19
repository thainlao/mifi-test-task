package qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import qa.config.Config;

public final class HomePage extends WebPage {
    public HomePage(WebDriver driver) { super(driver); }

    public HomePage open() {
        driver.get(Config.get("web.baseUrl"));
        visible(By.cssSelector("#content h1"));
        return this;
    }
    @Override public String heading() { return text(By.cssSelector("#content h1")); }
    private void navigate(String link) { click(By.linkText(link)); }
    public CheckboxesPage checkboxes() { navigate("Checkboxes"); return new CheckboxesPage(driver); }
    public DropdownPage dropdown() { navigate("Dropdown"); return new DropdownPage(driver); }
    public ElementsPage elements() { navigate("Add/Remove Elements"); return new ElementsPage(driver); }
    public InputsPage inputs() { navigate("Inputs"); return new InputsPage(driver); }
    public DynamicLoadingPage dynamicLoading() { navigate("Dynamic Loading"); return new DynamicLoadingPage(driver); }
    public AlertsPage alerts() { navigate("JavaScript Alerts"); return new AlertsPage(driver); }
}
