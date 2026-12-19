package qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class CheckboxesPage extends WebPage {
    private static final By BOXES = By.cssSelector("#checkboxes input[type='checkbox']");
    public CheckboxesPage(WebDriver driver) { super(driver); }
    private WebElement box(int index) {
        return wait.until(ExpectedConditions.numberOfElementsToBe(BOXES, 2)).get(index);
    }
    public boolean selected(int index) { return box(index).isSelected(); }
    public void setSelected(int index, boolean value) {
        WebElement element = box(index);
        if (element.isSelected() != value) element.click();
        wait.until(d -> box(index).isSelected() == value);
    }
}
