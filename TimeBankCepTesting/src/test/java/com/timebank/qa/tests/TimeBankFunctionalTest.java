package com.timebank.qa.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Functional Regression Suite for TimeBank AI CEP Project (http://localhost:5174).
 * Covers landing page, multiplier calculator, legal pages, invalid login handling,
 * member/admin persona switching, category filtering, role guard, and perks/pool views.
 */
public class TimeBankFunctionalTest extends BaseTimeBankTest {

    @Test(priority = 1, description = "TC-FN-01: Verify landing page loads with images and Fair Credit Multiplier Calculator")
    public void verifyLandingPageAndMultiplierCalculator() {
        driver.get(BASE_URL + "/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main")));

        String bodyText = driver.findElement(By.tagName("body")).getText();
        Assert.assertTrue(bodyText.contains("TimeBank AI"), "Landing page should display TimeBank AI branding");

        Boolean allImagesLoaded = (Boolean) ((JavascriptExecutor) driver).executeScript(
                "return Array.from(document.images).every(img => img.complete && img.naturalWidth > 0);");
        Assert.assertTrue(Boolean.TRUE.equals(allImagesLoaded), "All landing page images should load");

        scrollAndClick(By.xpath("//button[contains(.,'1.5× Rate')]"));
        String updatedText = driver.findElement(By.tagName("main")).getText();
        Assert.assertTrue(updatedText.contains("1.5"), "Calculator should reflect 1.5x multiplier tier");
    }

    @Test(priority = 2, description = "TC-FN-02: Verify Terms of Service and Privacy Policy pages load")
    public void verifyLegalPagesLoad() {
        driver.get(BASE_URL + "/terms");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main")));
        Assert.assertTrue(driver.findElement(By.tagName("main")).getText().toLowerCase().contains("terms"),
                "Terms page should render charter text");

        driver.get(BASE_URL + "/privacy");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main")));
        Assert.assertTrue(driver.findElement(By.tagName("main")).getText().toLowerCase().contains("privacy"),
                "Privacy page should render policy text");
    }

    @Test(priority = 3, description = "TC-FN-03: Verify invalid login credentials show error alert")
    public void verifyInvalidLoginShowsError() {
        driver.get(BASE_URL + "/");
        logoutIfLoggedIn();
        driver.get(BASE_URL + "/auth?mode=login");

        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='name@campus.edu or email@domain.com']")));
        email.sendKeys("wrong.user@college.edu");
        driver.findElement(By.cssSelector("input[placeholder='Minimum 6 characters']")).sendKeys("wrongpass123");
        scrollAndClick(By.cssSelector("main form button[type='submit']"));

        WebElement main = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main")));
        wait.until(d -> main.getText().contains("Invalid email or password"));
        Assert.assertTrue(main.getText().contains("Invalid email or password"),
                "Expected invalid login error message");
    }

    @Test(priority = 4, description = "TC-FN-04: Verify Member A persona login accesses Dashboard")
    public void verifyPersonaDemoLoginAndDashboardLoads() {
        driver.get(BASE_URL + "/");
        switchToPersonaAndWait("Member A (Alice, Requester)", "Logout");

        driver.get(BASE_URL + "/dashboard");
        wait.until(ExpectedConditions.urlContains("/dashboard"));

        String dashText = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main"))).getText();
        System.out.println("Dashboard loaded for Member A");
        Assert.assertTrue(dashText.toUpperCase().contains("UPCOMING SESSIONS")
                        || dashText.toUpperCase().contains("AVAILABLE"),
                "Dashboard KPIs should be displayed");
    }

    @Test(priority = 5, description = "TC-FN-05: Verify Category dropdown filter narrows listings on Find Help")
    public void verifyCategoryFilterOnFindHelp() {
        driver.get(BASE_URL + "/find-help");
        By requestBtn = byButtonContainsIgnoreCase("Request");
        wait.until(ExpectedConditions.visibilityOfElementLocated(requestBtn));

        int beforeCount = driver.findElements(requestBtn).size();
        WebElement categorySelectEl = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("(//main//select)[1]")));
        Select categorySelect = new Select(categorySelectEl);
        categorySelect.selectByVisibleText("Tech & Computers");

        wait.until(d -> d.findElements(requestBtn).size() < beforeCount);
        int afterCount = driver.findElements(requestBtn).size();
        System.out.println("Find Help offers filtered from " + beforeCount + " to " + afterCount);
        Assert.assertTrue(afterCount > 0 && afterCount < beforeCount,
                "Expected Tech & Computers filter to narrow listings (before=" + beforeCount + ", after=" + afterCount + ")");
    }

    @Test(priority = 6, description = "TC-FN-06: Verify non-admin member is blocked from /admin route")
    public void verifyAdminRoleGuardBlocksMember() {
        driver.get(BASE_URL + "/admin");
        wait.until(ExpectedConditions.urlContains("/dashboard"));
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"),
                "Non-admin member should be redirected from /admin to /dashboard");
    }

    @Test(priority = 7, description = "TC-FN-07: Verify Administrator persona accesses Admin Console tabs")
    public void verifyAdminPersonaAccessesAdminConsole() {
        switchToPersonaAndWait("Administrator", "Campus Admin");

        driver.get(BASE_URL + "/admin");
        wait.until(ExpectedConditions.urlContains("/admin"));

        String adminText = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main")))
                .getText().toUpperCase();
        Assert.assertTrue(adminText.contains("OVERVIEW & MEMBERS"), "Overview tab should appear");
        Assert.assertTrue(adminText.contains("GOVERNANCE & AUDITS"), "Governance tab should appear");
    }

    @Test(priority = 8, description = "TC-FN-08: Verify Community Pool and Redeem Perks search function")
    public void verifyCommunityPoolAndRedeemCatalogLoad() {
        switchToPersonaAndWait("Member A (Alice, Requester)", null);

        driver.get(BASE_URL + "/community-pool");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                byButtonContainsIgnoreCase("Donate Surplus Credits")));
        Assert.assertTrue(driver.findElement(By.tagName("main")).getText().toLowerCase().contains("pool"),
                "Community Pool page should load");

        driver.get(BASE_URL + "/redeem");
        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Search perks or partners...']")));
        searchBox.sendKeys("Cafe");
        List<WebElement> perkCards = driver.findElements(byButtonContainsIgnoreCase("Redeem"));
        System.out.println("Filtered Cafe perks count: " + perkCards.size());
        Assert.assertTrue(perkCards.size() >= 1, "Expected Cafe search to display matching perk(s)");
    }
}
