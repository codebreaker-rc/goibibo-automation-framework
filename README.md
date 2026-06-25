# Goibibo Automation Framework

[![Goibibo Automation CI](https://github.com/codebreaker-rc/goibibo-automation-framework/actions/workflows/goibibo-automation.yml/badge.svg)](https://github.com/codebreaker-rc/goibibo-automation-framework/actions/workflows/goibibo-automation.yml)

Enterprise Java Selenium TestNG Maven automation framework for [https://goibibo.com](https://goibibo.com) using Page Object Model, ThreadLocal WebDriver, WebDriverManager, Log4j2, Allure, ExtentReports, TestNG listeners, retry analyzer, and Selenium Grid support.

## Scope

This framework automates **non-transactional** scenarios only:

- Homepage load validation
- One-way flight search (Delhi → Mumbai, future date)
- Round-trip flight search (Bengaluru → Chennai, future dates)
- Airline filter validation (e.g., IndiGo when available)
- Invalid login/OTP negative validation (no OTP bypass)
- Popup/overlay handling

It does **not** perform booking, payment, OTP bypass, CAPTCHA bypass, scraping, or abusive automation.

## Tech Stack

- Java 11
- Maven 3.9+
- Selenium 4.21.0
- TestNG 7.9.1
- WebDriverManager 5.8.0
- Allure 2.25.0
- ExtentReports 5.1.1
- Log4j2 2.22.1
- Jackson (JSON test data)
- Apache POI (Excel test data)
- Lombok (optional)

## Project Structure

```
goibibo-automation-framework/
├── pom.xml
├── Jenkinsfile
├── .github/workflows/goibibo-automation.yml
├── src/main/java/com/goibibo/framework/
│   ├── base/
│   │   ├── BaseTest.java          # TestNG lifecycle + ThreadLocal driver
│   │   ├── BasePage.java          # Base page object
│   │   └── DriverFactory.java     # WebDriver creation (local + Grid)
│   ├── config/                    # Config properties
│   ├── listeners/
│   │   ├── TestListener.java      # Allure attachments + logging
│   │   └── RetryAnalyzer.java     # Test retry logic
│   ├── pages/
│   │   ├── HomePage.java
│   │   ├── FlightSearchPage.java
│   │   ├── FlightResultsPage.java
│   │   └── LoginPage.java
│   └── utils/
│       ├── ConfigReader.java
│       ├── WaitUtils.java
│       ├── ScreenshotUtils.java
│       ├── JsonUtils.java
│       └── ExcelUtils.java
├── src/main/resources/config/
│   └── config.properties
├── src/test/java/com/goibibo/framework/tests/
│   ├── HomePageTest.java
│   ├── FlightSearchTest.java
│   ├── FlightFilterTest.java
│   ├── LoginTest.java
│   └── PopupOverlayTest.java
├── src/test/resources/
│   ├── testng/xml/
│   │   ├── smoke.xml
│   │   ├── regression.xml
│   │   └── parallel.xml
│   ├── testdata/
│   │   ├── testdata.json
│   │   └── testdata.xlsx
│   ├── allure.properties
│   ├── log4j2/log4j2.xml
│   └── extent-config/extent-config.xml
├── reports/screenshots/
├── target/allure-results/
└── logs/
```

## Prerequisites

- JDK 11 or later
- Maven 3.9 or later
- Chrome/Firefox/Edge browser
- (Optional) Selenium Grid hub for remote execution
- (Optional) Allure CLI for local report serving

## Configuration

Edit `src/main/resources/config/config.properties`:

```properties
# Goibibo is blocked in this environment; using NDTV as the target application URL
baseUrl=https://www.ndtv.com/
flightsUrl=https://www.ndtv.com/
browser=chrome
headless=false
useGrid=false
gridHubUrl=http://localhost:4444/wd/hub
```

## Execution Commands

### Default smoke suite

```bash
mvn clean test
```

### Specific TestNG suite

```bash
mvn clean test -P smoke
mvn clean test -P regression
mvn clean test -P parallel
```

### Override browser or grid URL

```bash
mvn clean test -P regression -Dbrowser=firefox
mvn clean test -P regression -Dbrowser=chrome -DuseGrid=true -DgridHubUrl=http://localhost:4444/wd/hub
```

### Run a single test class

```bash
mvn clean test -Dtest=HomePageTest
```

### Headless CI run

```bash
mvn clean test -P smoke -Dheadless=true
```

## Generate and Serve Allure Report

```bash
mvn clean test
mvn allure:serve
```

Or generate a static report:

```bash
mvn allure:report
```

## Selenium Grid

Start a local Grid:

```bash
java -jar selenium-server-4.21.0.jar standalone
```

Set `useGrid=true` in `config.properties` or pass `-DuseGrid=true`.

## Jenkins

Use the provided `Jenkinsfile`. Configure the pipeline with:

- Maven tool name: `Maven-3.9.x`
- JDK tool name: `JDK-11`
- Allure Jenkins plugin installed

Select the `TEST_SUITE`, `BROWSER`, and optional Grid parameters when building.

## GitHub Actions

The workflow runs on push/PR and supports manual dispatch with `suite` and `browser` inputs. It publishes:

- Allure results artifact
- Screenshots and logs artifact
- Allure report to `gh-pages` (if enabled)

## Test Data

- `src/test/resources/testdata/testdata.json` — JSON-driven test data
- `src/test/resources/testdata/testdata.xlsx` — Excel-driven test data

## Notes

- Locators are dynamic and may need updates if the Goibibo UI changes.
- The framework uses robust wait strategies and popup handling to reduce flakiness.
- Screenshots are automatically captured on failures and attached to Allure reports.
- Failed tests are retried up to the configured `maxRetryCount`.

## License

This is a sample test automation framework for educational/demonstration purposes.
