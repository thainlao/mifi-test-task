package qa.base;

import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import qa.driver.DriverFactory;
import qa.util.Evidence;

public abstract class WebTestBase {
    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        driver = DriverFactory.web();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult result) {
        if (driver != null) {
            try { Evidence.onFailure(driver, result); }
            finally {
                try { driver.quit(); } finally { driver = null; }
            }
        }
    }
}
