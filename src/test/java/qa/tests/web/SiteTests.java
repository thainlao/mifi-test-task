package qa.tests.web;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import qa.base.WebTestBase;
import qa.pages.web.HomePage;

import static org.testng.Assert.*;

public final class SiteTests extends WebTestBase {
    private HomePage home() { return new HomePage(driver).open(); }

    @Test(description = "WEB-01: home and navigation to Checkboxes")
    public void navigation() {
        var home = home();
        assertEquals(home.heading(), "Welcome to the-internet");
        assertEquals(home.checkboxes().heading(), "Checkboxes");
    }

    @Test(description = "WEB-02: independent checkbox toggling")
    public void checkboxState() {
        var page = home().checkboxes();
        boolean secondInitial = page.selected(1);
        page.setSelected(0, true);
        assertTrue(page.selected(0));
        assertEquals(page.selected(1), secondInitial, "Checkboxes must be independent");
        page.setSelected(0, false);
        assertFalse(page.selected(0));
        page.setSelected(1, !secondInitial);
        assertEquals(page.selected(1), !secondInitial);
    }

    @DataProvider public Object[][] options() {
        return new Object[][] {{"Option 1"}, {"Option 2"}};
    }
    @Test(dataProvider = "options", description = "WEB-03: choose dropdown option")
    public void dropdownSelection(String option) {
        var page = home().dropdown();
        page.choose(option);
        assertEquals(page.selected(), option);
    }

    @Test(description = "WEB-04: create and delete dynamic elements")
    public void addAndRemove() {
        var page = home().elements();
        assertEquals(page.count(), 0);
        page.add(); page.add();
        assertEquals(page.count(), 2);
        page.removeFirst();
        assertEquals(page.count(), 1);
        page.removeFirst();
        assertEquals(page.count(), 0);
    }

    @DataProvider public Object[][] numbers() {
        return new Object[][] {{"0"}, {"42"}, {"-17"}};
    }
    @Test(dataProvider = "numbers", description = "WEB-05: numeric input")
    public void numericInput(String number) {
        var page = home().inputs();
        page.enter(number);
        assertEquals(page.value(), number);
    }

    @DataProvider public Object[][] dynamicExamples() {
        return new Object[][] {{1}, {2}};
    }
    @Test(dataProvider = "dynamicExamples", description = "WEB-06: explicit wait for asynchronous content")
    public void dynamicLoading(int example) {
        var page = home().dynamicLoading();
        page.openExample(example);
        assertFalse(page.resultVisible(), "Result must initially be hidden or missing");
        page.start();
        assertEquals(page.result(), "Hello World!");
    }

    @DataProvider public Object[][] confirmCases() {
        return new Object[][] {{true, "You clicked: Ok"}, {false, "You clicked: Cancel"}};
    }
    @Test(dataProvider = "confirmCases", description = "WEB-07: confirmation and cancellation")
    public void confirmDialog(boolean accept, String expected) {
        var page = home().alerts();
        page.confirm(accept);
        assertEquals(page.result(), expected);
    }
}
