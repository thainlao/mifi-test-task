package qa.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

public final class WikipediaArticlePage extends MobilePage {
    public WikipediaArticlePage(AndroidDriver driver) { super(driver); }

    public String title(String expected) {
        // Article headings may be native widgets or accessibility nodes in the article WebView.
        // Look only in the article, never accept a result from the prior search screen.
        By[] headings = new By[]{
            id("view_page_title_text"), id("view_page_title"), id("page_title"),
            By.xpath("//android.webkit.WebView//*[@text='" + expected + "' or @content-desc='" + expected + "']"),
            By.xpath("//*[@resource-id='pcs-edit-section-title-description' and @text='" + expected + "']")
        };
        return wait.withMessage("Article heading not found: " + expected).until(d -> {
            if (findVisible(id("search_src_text")).isPresent()) return null;
            for (By locator : headings) {
                for (WebElement e : driver.findElements(locator)) {
                    try {
                        if (!e.isDisplayed()) continue;
                        String value = displayedText(e);
                        if (expected.equals(value)) return value;
                        if (expected.equals(e.getAttribute("content-desc"))) return expected;
                    } catch (StaleElementReferenceException ignored) { }
                }
            }
            return null;
        });
    }

    public boolean articleContentVisible() {
        return visible(By.className("android.webkit.WebView"), id("page_web_view")).isDisplayed();
    }
}
