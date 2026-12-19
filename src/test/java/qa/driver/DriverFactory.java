package qa.driver;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import qa.config.Config;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public final class DriverFactory {
    private DriverFactory() {}

    public static WebDriver web() {
        String browser = Config.get("web.browser");
        String binary = Config.get("web.binary");
        String executable = Config.get("web.driverPath");
        WebDriver driver;
        switch (browser.toLowerCase(java.util.Locale.ROOT)) {
            case "chrome" -> {
                if (!executable.isBlank()) System.setProperty("webdriver.chrome.driver", executable);
                ChromeOptions options = new ChromeOptions();
                if (Config.flag("web.headless")) options.addArguments("--headless=new");
                options.addArguments("--window-size=1440,1000", "--disable-dev-shm-usage");
                if (!binary.isBlank()) options.setBinary(binary);
                driver = new ChromeDriver(options); // Selenium Manager resolves driver if no explicit path.
            }
            case "firefox" -> {
                if (!executable.isBlank()) System.setProperty("webdriver.gecko.driver", executable);
                FirefoxOptions options = new FirefoxOptions();
                if (Config.flag("web.headless")) options.addArguments("-headless");
                if (!binary.isBlank()) options.setBinary(binary);
                driver = new FirefoxDriver(options);
            }
            default -> throw new IllegalArgumentException("Unsupported web.browser: " + browser);
        }
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Config.seconds("web.pageLoadSeconds")));
            return driver;
        } catch (RuntimeException e) {
            driver.quit();
            throw e;
        }
    }

    public static AndroidDriver android() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options()
            .setDeviceName(Config.get("mobile.deviceName"))
            .setAppPackage(Config.get("mobile.appPackage"))
            .setAppActivity(Config.get("mobile.appActivity"))
            .setNoReset(true)
            .setAutoGrantPermissions(true)
            .setNewCommandTimeout(Duration.ofSeconds(120));
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);
        options.setCapability("appium:appWaitActivity", "*");
        if (!Config.get("mobile.udid").isBlank()) options.setUdid(Config.get("mobile.udid"));
        String apk = Config.get("mobile.apk");
        if (!apk.isBlank()) {
            Path file = Path.of(apk).toAbsolutePath();
            if (!Files.isRegularFile(file)) throw new IllegalArgumentException("APK not found: " + file);
            options.setApp(file.toString());
        }
        AndroidDriver driver = new AndroidDriver(URI.create(Config.get("mobile.serverUrl")).toURL(), options);
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            return driver;
        } catch (RuntimeException e) {
            driver.quit();
            throw e;
        }
    }
}
