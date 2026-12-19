package qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.config.Config;

import java.time.Duration;
import java.util.Optional;

public abstract class MobilePage {
    protected final AndroidDriver driver;
    protected final WebDriverWait wait;

    protected MobilePage(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(Config.seconds("mobile.waitSeconds")));
        wait.ignoring(StaleElementReferenceException.class);
    }
    protected By id(String resource) {
        return AppiumBy.id(Config.get("mobile.appPackage") + ":id/" + resource);
    }
    protected By exactText(String text) {
        // Test data are fixed English titles without quote characters.
        return By.xpath("//*[@text='" + text + "']");
    }
    protected Optional<WebElement> findVisible(By... locators) {
        for (By locator : locators) {
            for (WebElement element : driver.findElements(locator)) {
                try { if (element.isDisplayed()) return Optional.of(element); }
                catch (StaleElementReferenceException ignored) { /* Reactivity: poll again. */ }
            }
        }
        return Optional.empty();
    }
    protected WebElement visible(By... locators) {
        return wait.withMessage("Visible element not found: " + java.util.Arrays.toString(locators))
            .until(d -> findVisible(locators).orElse(null));
    }
    protected static String displayedText(WebElement e) {
        String text = e.getText();
        return text == null ? "" : text.trim();
    }
}
