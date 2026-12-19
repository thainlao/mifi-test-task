package qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public final class WikipediaHomePage extends MobilePage {
    public WikipediaHomePage(AndroidDriver driver) { super(driver); }

    private By[] searchEntry() {
        return new By[] {
            id("search_container"), id("nav_tab_search"), id("search"),
            AppiumBy.accessibilityId("Search"), exactText("Search Wikipedia"), exactText("Search")
        };
    }

    private By[] onboardingActions() {
        return new By[] {
            id("fragment_onboarding_skip_button"), id("fragment_onboarding_done_button"),
            exactText("Skip"), exactText("SKIP"), exactText("Get started"),
            exactText("GET STARTED"), exactText("Not now"),
            id("fragment_onboarding_forward_button"), exactText("Continue"), exactText("CONTINUE")
        };
    }

    public void prepareHome() {
        // Manual first-run onboarding is documented; these fallbacks support common optional screens.
        for (int step = 0; step < 8; step++) {
            var element = visible(concat(onboardingActions(), searchEntry()));
            var action = findVisible(onboardingActions());
            if (action.isPresent()) {
                action.orElseThrow().click();
            } else if (element.isDisplayed()) {
                return;
            }
        }
        throw new IllegalStateException("Wikipedia onboarding did not finish. Complete it on the test emulator.");
    }

    private By[] concat(By[] first, By[] second) {
        By[] result = java.util.Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    public boolean searchAvailable() { return visible(searchEntry()).isDisplayed(); }

    public WikipediaSearchPage openSearch() {
        var search = new WikipediaSearchPage(driver);
        if (!search.inputVisible()) visible(searchEntry()).click();
        search.waitForInput();
        return search;
    }
}
