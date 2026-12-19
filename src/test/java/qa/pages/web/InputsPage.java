package qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class InputsPage extends WebPage {
    private static final By INPUT = By.cssSelector("#content input[type='number']");
    public InputsPage(WebDriver driver) { super(driver); }
    public void enter(String number) {
        var input = visible(INPUT);
        input.clear();
        input.sendKeys(number);
        wait.until(ExpectedConditions.domPropertyToBe(input, "value", number));
    }
    public String value() { return visible(INPUT).getDomProperty("value"); }
}
