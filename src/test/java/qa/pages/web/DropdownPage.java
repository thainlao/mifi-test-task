package qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public final class DropdownPage extends WebPage {
    private static final By SELECT = By.id("dropdown");
    public DropdownPage(WebDriver driver) { super(driver); }
    public void choose(String option) { new Select(visible(SELECT)).selectByVisibleText(option); }
    public String selected() { return new Select(visible(SELECT)).getFirstSelectedOption().getText(); }
}
