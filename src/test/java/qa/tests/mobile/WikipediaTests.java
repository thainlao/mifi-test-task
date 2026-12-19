package qa.tests.mobile;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import qa.base.MobileTestBase;

import static org.testng.Assert.*;

public final class WikipediaTests extends MobileTestBase {
    @Test(description = "MOB-01: home screen and search field")
    public void homeSearchEntry() {
        assertTrue(home.searchAvailable(), "Search must be available from home");
        assertTrue(home.openSearch().inputVisible(), "Search field must be visible");
    }

    @DataProvider public Object[][] queries() {
        // Prefix queries deliberately differ from the expected full title.
        return new Object[][] {{"Solar Syst", "Solar System"}, {"Eiffel Tow", "Eiffel Tower"}};
    }
    @Test(dataProvider = "queries", description = "MOB-02: search returns expected result")
    public void searchResults(String query, String expected) {
        var search = home.openSearch().searchFor(query);
        assertEquals(search.query(), query);
        assertEquals(search.resultTitle(expected), expected);
    }

    @DataProvider public Object[][] articles() {
        return new Object[][] {{"Eiffel Tower"}, {"Mount Everest"}};
    }
    @Test(dataProvider = "articles", description = "MOB-03: open article, validate header and content")
    public void openArticle(String expected) {
        var article = home.openSearch().searchFor(expected).openArticle(expected);
        assertEquals(article.title(expected), expected);
        assertTrue(article.articleContentVisible(), "The article WebView must be visible");
    }

    @Test(description = "MOB-04: replace search query and receive updated result")
    public void replaceQuery() {
        var search = home.openSearch().searchFor("Eiffel Tow");
        assertEquals(search.resultTitle("Eiffel Tower"), "Eiffel Tower");
        search.searchFor("Mount Ever");
        assertEquals(search.query(), "Mount Ever");
        assertEquals(search.resultTitle("Mount Everest"), "Mount Everest");
    }
}
