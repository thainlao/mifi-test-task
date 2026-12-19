package qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class DynamicLoadingPage extends WebPage {
    private static final By START = By.cssSelector("#start button");
    private static final By FINISH = By.cssSelector("#finish h4");
    public DynamicLoadingPage(WebDriver driver) { super(driver); }
    public void openExample(int number) {
        click(By.cssSelector("#content a[href$='/dynamic_loading/" + number + "']"));
    }
    public boolean resultVisible() {
        return driver.findElements(FINISH).stream().anyMatch(e -> e.isDisplayed());
    }
    public void start() { click(START); }
    public String result() { return text(FINISH); }
}
