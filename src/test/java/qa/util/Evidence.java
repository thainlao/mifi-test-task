package qa.util;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

public final class Evidence {
    private Evidence() {}

    public static void onFailure(WebDriver driver, ITestResult result) {
        if (driver == null || result.getStatus() != ITestResult.FAILURE) return;
        String base = result.getMethod().getMethodName() + "-" + Instant.now().toEpochMilli();
        Path dir = Path.of("target", "evidence", result.getTestClass().getRealClass().getSimpleName());
        try {
            Files.createDirectories(dir);
            if (driver instanceof TakesScreenshot screenshot) {
                Files.write(dir.resolve(base + ".png"), screenshot.getScreenshotAs(OutputType.BYTES));
            }
        } catch (Exception e) {
            Reporter.log("Screenshot unavailable: " + e.getMessage(), true);
        }
        try {
            Files.writeString(dir.resolve(base + ".xml"), driver.getPageSource(), StandardCharsets.UTF_8);
            Reporter.log("Failure evidence: " + dir.toAbsolutePath(), true);
        } catch (Exception e) {
            Reporter.log("Page source unavailable: " + e.getMessage(), true);
        }
    }
}
