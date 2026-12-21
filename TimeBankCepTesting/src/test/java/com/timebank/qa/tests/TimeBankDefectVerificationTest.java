package com.timebank.qa.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Automated Defect Verification Suite for TimeBank AI CEP Project (http://localhost:5174).
 * Each test asserts the expected defect-free behavior; assertion failures confirm that
 * the corresponding real bugs remain reproducible on the local application.
 */
public class TimeBankDefectVerificationTest extends BaseTimeBankTest {

    @Test(priority = 1, description = "BUG-01: Unauthenticated access to /find-help should prompt login instead of bouncing to /")
    public void verifyUnauthenticatedFindHelpRedirectsToLogin() {
        driver.get(BASE_URL + "/");
        logoutIfLoggedIn();

        driver.get(BASE_URL + "/find-help");
        wait.until(d -> d.getCurrentUrl().endsWith("/") || d.getCurrentUrl().contains("/auth")
                || d.getCurrentUrl().contains("/find-help"));

        saveScreenshot("bug01_guest_redirect_to_home.png");
        Assert.assertTrue(
                driver.getCurrentUrl().contains("/auth") || driver.getCurrentUrl().contains("/find-help"),
                "BUG-01 reproduced: Unauthenticated /find-help silently bounced back to " + driver.getCurrentUrl());
    }

    @Test(priority = 2, description = "BUG-02: Mobile viewport (375x812) should collapse sidebar cleanly without squeezing main content")
    public void verifyMobileWalletSidebarCollapsesWithoutOverlap() {
        try {
            driver.get(BASE_URL + "/");
            switchToPersonaAndWait("Member A (Alice, Requester)", null);

            driver.manage().window().setSize(new Dimension(375, 812));
            driver.get(BASE_URL + "/wallet");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main")));

            Boolean squeezed = (Boolean) ((JavascriptExecutor) driver).executeScript(
                    "var aside = document.querySelector('aside');"
                            + "var search = document.querySelector('header input');"
                            + "var asideW = aside ? aside.getBoundingClientRect().width : 0;"
                            + "var searchW = search ? search.getBoundingClientRect().width : 200;"
                            + "var hOverflow = document.documentElement.scrollWidth > window.innerWidth;"
                            + "return (asideW > 100 || searchW < 80 || hOverflow);");

            saveScreenshot("bug02_mobile_wallet_375x812.png");
            Assert.assertFalse(Boolean.TRUE.equals(squeezed),
                    "BUG-02 reproduced: Permanent sidebar squeezes mobile main content at 375x812");
        } finally {
            driver.manage().window().setSize(new Dimension(1440, 900));
        }
    }

    @Test(priority = 3, description = "BUG-03: Navbar hash links on /terms should point to /#how-it-works rather than /terms#how-it-works")
    public void verifyHashLinksOnTermsNavigateToHomeSections() {
        driver.get(BASE_URL + "/terms");
        WebElement howItWorks = wait.until(
                ExpectedConditions.visibilityOfElementLocated(byLinkContainsIgnoreCase("How It Works")));

        String href = howItWorks.getAttribute("href");
        System.out.println("/terms HOW IT WORKS href: " + href);
        Assert.assertFalse(href != null && href.contains("/terms#"),
                "BUG-03 reproduced: Broken relative hash link on /terms -> " + href);
    }

    @Test(priority = 4, description = "BUG-04: Global / catalog search should actually filter Find Help listings")
    public void verifyFindHelpSearchFiltersListings() {
        driver.get(BASE_URL + "/find-help");
        By requestBtn = byButtonContainsIgnoreCase("Request");
        wait.until(ExpectedConditions.visibilityOfElementLocated(requestBtn));

        int allCount = driver.findElements(requestBtn).size();
        WebElement searchInput = driver.findElement(
                By.cssSelector("input[placeholder*='Search skills (e.g. Python']"));
        searchInput.clear();
        searchInput.sendKeys("Laptop");
        scrollAndClick(byButtonContainsIgnoreCase("Search Catalog"));

        try { Thread.sleep(700); } catch (InterruptedException ignored) {}
        int afterSearchCount = driver.findElements(requestBtn).size();
        saveScreenshot("bug04_find_help_search_unfiltered.png");

        Assert.assertTrue(afterSearchCount < allCount,
                "BUG-04 reproduced: Searching 'Laptop' did not filter listings (still shows "
                        + afterSearchCount + " of " + allCount + ")");
    }

    @Test(priority = 5, description = "BUG-05: Demo persona button on /auth should redirect to /dashboard")
    public void verifyPersonaSwitchOnAuthRedirectsToDashboard() {
        driver.get(BASE_URL + "/");
        logoutIfLoggedIn();
        driver.get(BASE_URL + "/auth?mode=login");

        switchToPersonaAndWait("Member A (Alice, Requester)", null);
        try { Thread.sleep(600); } catch (InterruptedException ignored) {}

        saveScreenshot("bug05_auth_persona_stays_on_auth.png");
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"),
                "BUG-05 reproduced: Clicking demo persona on /auth leaves user stuck on " + driver.getCurrentUrl());
    }

    @Test(priority = 6, description = "BUG-06: Auth login error should clear when switching to Register tab")
    public void verifyAuthErrorClearsWhenSwitchingLoginToRegister() {
        driver.get(BASE_URL + "/");
        logoutIfLoggedIn();
        driver.get(BASE_URL + "/auth?mode=login");

        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='name@campus.edu or email@domain.com']")));
        email.sendKeys("bad@college.edu");
        driver.findElement(By.cssSelector("input[placeholder='Minimum 6 characters']")).sendKeys("wrong123");
        scrollAndClick(By.cssSelector("main form button[type='submit']"));

        wait.until(d -> d.findElement(By.tagName("main")).getText().contains("Invalid email or password"));
        scrollAndClick(byButtonContainsIgnoreCase("Create a free member account"));

        String registerText = driver.findElement(By.tagName("main")).getText();
        saveScreenshot("bug06_auth_state_leakage_to_register.png");
        Assert.assertFalse(registerText.contains("Invalid email or password"),
                "BUG-06 reproduced: Login error banner leaked into Register form");
    }

    @Test(priority = 7, description = "BUG-07: User's own listing on /find-help should not expose an active REQUEST button")
    public void verifySelfListingDoesNotExposeRequestButton() {
        driver.get(BASE_URL + "/");
        switchToPersonaAndWait("Member A (Alice, Requester)", null);

        driver.get(BASE_URL + "/find-help");
        wait.until(ExpectedConditions.visibilityOfElementLocated(byButtonContainsIgnoreCase("Request")));

        Boolean selfRequestExposed = (Boolean) ((JavascriptExecutor) driver).executeScript(
                "var cards = Array.from(document.querySelectorAll('main div')).filter(d => "
                        + "d.innerText && d.innerText.includes('repair washing machine') && d.innerText.length < 600);"
                        + "return cards.some(c => Array.from(c.querySelectorAll('button')).some(b => b.innerText.trim().toUpperCase() === 'REQUEST'));");

        saveScreenshot("bug07_self_booking_button_exposed.png");
        Assert.assertFalse(Boolean.TRUE.equals(selfRequestExposed),
                "BUG-07 reproduced: Active REQUEST button is exposed on Member A's own listing ('repair washing machine')");
    }

    @Test(priority = 8, description = "BUG-08: Member accounts in Admin Overview should never have negative credit balances")
    public void verifyAllMembersHaveNonNegativeCreditBalance() {
        switchToPersonaAndWait("Administrator", "Campus Admin");

        driver.get(BASE_URL + "/admin");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("main")));
        wait.until(d -> d.findElement(By.tagName("main")).getText().contains("Bob Smith")
                || d.findElement(By.tagName("main")).getText().contains("-0.9"));

        String adminText = driver.findElement(By.tagName("main")).getText();
        saveScreenshot("bug08_negative_member_balance.png");
        Assert.assertFalse(adminText.contains("-0.9"),
                "BUG-08 reproduced: Member Bob Smith has negative credit balance (-0.9 Credits)");
    }

    @Test(priority = 9, description = "BUG-09: Admin Governance table should not render duplicate multiplier symbol '1.5x (ADVANCED)×'")
    public void verifyAdminGovernanceHasNoDuplicateMultiplierSymbol() {
        driver.get(BASE_URL + "/admin");
        scrollAndClick(byButtonContainsIgnoreCase("Governance & Audits"));

        wait.until(d -> d.findElement(By.tagName("main")).getText().contains("ADVANCED"));
        String govText = driver.findElement(By.tagName("main")).getText();
        saveScreenshot("bug09_admin_governance_typo.png");
        Assert.assertFalse(govText.contains("1.5x (ADVANCED)×"),
                "BUG-09 reproduced: Duplicate multiplication symbol rendered -> '1.5x (ADVANCED)×'");
    }
}
