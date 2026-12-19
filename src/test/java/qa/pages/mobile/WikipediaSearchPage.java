package qa.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

public final class WikipediaSearchPage extends MobilePage {
    public WikipediaSearchPage(AndroidDriver driver) { super(driver); }

    private By[] inputLocators() {
        return new By[]{id("search_src_text"), By.className("android.widget.EditText")};
    }

    public boolean inputVisible() { return findVisible(inputLocators()).isPresent(); }
    public void waitForInput() { visible(inputLocators()); }

    public WikipediaSearchPage searchFor(String query) {
        var input = visible(inputLocators());
        input.click();
        input.clear();
        // Reacquire after clear because search may rebuild the toolbar.
        visible(inputLocators()).sendKeys(query);
        wait.until(d -> displayedText(visible(inputLocators())).equals(query));
        return this;
    }

    public String query() { return displayedText(visible(inputLocators())); }

    private WebElement exactResult(String title) {
        return wait.withMessage("Expected search result: " + title).until(d -> {
            for (WebElement result : driver.findElements(id("page_list_item_title"))) {
                try { if (result.isDisplayed() && displayedText(result).equals(title)) return result; }
                catch (StaleElementReferenceException ignored) { /* Search updates in real time. */ }
            }
            return null;
        });
    }

    public String resultTitle(String expected) { return displayedText(exactResult(expected)); }

    public WikipediaArticlePage openArticle(String title) {
        exactResult(title).click();
        return new WikipediaArticlePage(driver);
    }
}
