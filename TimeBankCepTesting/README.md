# TimeBank AI (CEP Project) — Selenium + TestNG QA & Defect Verification

Automated and manual QA testing project for the local **TimeBank AI** Community Skill & Time Exchange web application (`http://localhost:5174`).

## Project Structure

```text
TimeBankCepTesting/
├── pom.xml                                        # Java 17, Selenium 4.55.0, TestNG 7.12.0
├── README.md
├── TimeBank_CEP_Bug_Report.pdf                    # Detailed Bug Report with captured screenshots
├── TimeBank_CEP_Test_Report.pdf                   # Automated + Manual Test Execution Report
├── screenshots/                                   # Live defect screenshots captured by Selenium
└── src/test/
    ├── java/com/timebank/qa/tests/
    │   ├── BaseTimeBankTest.java                  # Chrome setup, localhost config, persona switchers, screenshots
    │   ├── TimeBankFunctionalTest.java            # 8 functional regression tests (PASS)
    │   └── TimeBankDefectVerificationTest.java    # 9 live defect verification tests (FAIL reproducing bugs)
    └── resources/
        ├── config.properties                      # Localhost URL (http://localhost:5174)
        └── testng.xml                             # TestNG suite executing both groups
```

## How to Open & Run in Eclipse

1. Ensure your local TimeBank AI dev server is running on **`http://localhost:5174`**.
2. In Eclipse: **File → Open Projects from File System...** → **Directory...** → select `/Users/chaitanya/eclipse-workspace/TimeBankCepTesting` → **Finish**.
3. Right-click `TimeBankCepTesting` → **Maven → Update Project...** → **OK**.
4. Right-click `src/test/resources/testng.xml` → **Run As → TestNG Suite**.

### Latest Verified Run Summary
- **Total Tests Run:** `17` (~`8.4s`)
- **Functional Regression (`TimeBankFunctionalTest`):** `8 / 8 PASSED`
- **Live Defect Verification (`TimeBankDefectVerificationTest`):** `9 / 9 FAILED` (reproducing `BUG_01`–`BUG_09`)
