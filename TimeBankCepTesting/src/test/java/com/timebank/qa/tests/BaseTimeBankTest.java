package com.timebank.qa.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;

/**
 * Base test class for TimeBank AI CEP localhost QA automation.
 * Opens Chrome once per test class, manages localhost URL configuration,
 * demo persona switching, console log inspection, and screenshot capture.
 */
public class BaseTimeBankTest {

    protected static String BASE_URL;

    protected WebDriver driver;
    protected WebDriverWait wait;

    static {
        Properties props = new Properties();
        try (InputStream is = BaseTimeBankTest.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException ignored) {
        }
        BASE_URL = System.getProperty("timebank.url",
                props.getProperty("base.url", "http://localhost:5174"));
    }

    @BeforeClass
    public void setupBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true);
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new", "--window-size=1440,900");
        }

        LoggingPreferences logPrefs = new LoggingPreferences();
        logPrefs.enable(LogType.BROWSER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logPrefs);

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    protected By byButtonContainsIgnoreCase(String text) {
        String lower = text.toLowerCase();
        return By.xpath("//button[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
                + lower + "')]");
    }

    protected By byLinkContainsIgnoreCase(String text) {
        String lower = text.toLowerCase();
        return By.xpath("//a[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
                + lower + "')]");
    }

    protected void logoutIfLoggedIn() {
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            List<WebElement> logoutBtns = driver.findElements(
                    By.xpath("//button[contains(.,'Logout')] | //aside//button[contains(.,'Log out')]"));
            if (!logoutBtns.isEmpty()) {
                scrollAndClickElement(logoutBtns.get(0));
                wait.until(d -> d.findElements(By.xpath("//button[contains(.,'Logout')]")).isEmpty());
            }
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        }
    }

    protected void switchToPersonaAndWait(String labelFragment, String expectedIdentityText) {
        By personaBtn = By.xpath("//button[contains(.,'" + labelFragment + "')]");
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(personaBtn));
        scrollAndClickElement(btn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[contains(.,'Logout')]")));
        if (expectedIdentityText != null && !expectedIdentityText.isBlank()) {
            wait.until(d -> d.findElement(By.tagName("body")).getText()
                    .toLowerCase().contains(expectedIdentityText.toLowerCase())
                    || !d.findElements(By.xpath("//button[contains(.,'Logout')]")).isEmpty());
        }
    }

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});",
                element);
    }

    protected void scrollAndClick(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollAndClickElement(element);
    }

    protected void scrollAndClickElement(WebElement element) {
        scrollToElement(element);
        try {
            element.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    protected List<String> drainSevereConsoleLogs() {
        List<String> severe = new ArrayList<>();
        try {
            LogEntries entries = driver.manage().logs().get(LogType.BROWSER);
            for (LogEntry entry : entries) {
                if (entry.getLevel().intValue() >= Level.SEVERE.intValue()) {
                    severe.add(entry.getMessage());
                }
            }
        } catch (Exception ignored) {
        }
        return severe;
    }

    protected void saveScreenshot(String fileName) {
        try {
            Path dir = Paths.get("screenshots");
            Files.createDirectories(dir);
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(dir.resolve(fileName), png);
        } catch (Exception ignored) {
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDownBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }
}
