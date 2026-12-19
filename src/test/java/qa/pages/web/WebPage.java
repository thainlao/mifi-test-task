package qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.config.Config;

import java.time.Duration;

public abstract class WebPage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected WebPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(Config.seconds("web.waitSeconds")));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }
    protected String text(By locator) { return visible(locator).getText(); }
    public String heading() { return text(By.cssSelector("#content h3")); }
}
