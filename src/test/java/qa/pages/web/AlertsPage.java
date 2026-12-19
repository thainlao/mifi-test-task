package qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class AlertsPage extends WebPage {
    private static final By CONFIRM = By.xpath("//button[normalize-space()='Click for JS Confirm']");
    private static final By RESULT = By.id("result");
    public AlertsPage(WebDriver driver) { super(driver); }
    public void confirm(boolean accept) {
        click(CONFIRM);
        var alert = wait.until(ExpectedConditions.alertIsPresent());
        if (accept) alert.accept(); else alert.dismiss();
    }
    public String result() { return text(RESULT); }
}
