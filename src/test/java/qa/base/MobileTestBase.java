package qa.base;

import io.appium.java_client.android.AndroidDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import qa.driver.DriverFactory;
import qa.pages.mobile.WikipediaHomePage;
import qa.util.Evidence;

public abstract class MobileTestBase {
    protected AndroidDriver driver;
    protected WikipediaHomePage home;

    @BeforeMethod(alwaysRun = true)
    public void startApp() throws Exception {
        driver = DriverFactory.android();
        home = new WikipediaHomePage(driver);
        home.prepareHome();
    }

    @AfterMethod(alwaysRun = true)
    public void closeApp(ITestResult result) {
        if (driver != null) {
            try { Evidence.onFailure(driver, result); }
            finally {
                try { driver.quit(); } finally { driver = null; }
            }
        }
    }
}
