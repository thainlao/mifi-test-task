package qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class ElementsPage extends WebPage {
    private static final By ADD = By.xpath("//button[normalize-space()='Add Element']");
    private static final By DELETE = By.cssSelector("#elements button.added-manually");
    public ElementsPage(WebDriver driver) { super(driver); }
    public int count() { return driver.findElements(DELETE).size(); }
    public void add() {
        int before = count();
        click(ADD);
        wait.until(ExpectedConditions.numberOfElementsToBe(DELETE, before + 1));
    }
    public void removeFirst() {
        int before = count();
        click(DELETE);
        wait.until(ExpectedConditions.numberOfElementsToBe(DELETE, before - 1));
    }
}
