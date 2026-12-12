# Cleartrip E2E automation (Selenium + Java + TestNG)

20 automated tests (10 end-to-end journeys + 10 validation cases from `Cleartrip_Manual_Test_Cases.xlsx`)
covering **Flights, Hotels, Buses and cross-module navigation** on cleartrip.com as a guest. Tests stop before any
booking or payment step. Change the site with `-DbaseUrl=...` / `BASE_URL`; page objects are written for Cleartrip.

**For a guided tour (architecture, test flow, pipeline, security, demo script) open [`project-overview.html`](project-overview.html)**
in a browser; once the pipeline has run on `main` it is also the home page of the GitHub Pages site.

## Run locally
```bash
mvn test                       # visible Chrome
mvn test -Dheadless=true       # headless (what CI uses)
mvn test -Dbrowser=firefox     # or edge
mvn test -Dtest='FlightE2ETest#tcE2E01*'   # one test
mvn allure:serve               # build and open the Allure report
mvn allure:report              # static report in target/site/allure-maven-plugin
```
Needs JDK 17+ and Maven. Selenium Manager downloads the matching driver. If a stale `chromedriver` on your PATH
refuses the session, `DriverFactory` retries once with `--skip-driver-in-path` so Selenium Manager's driver is used.

Config precedence: `-Dkey=value` > env var (`BASE_URL`, `HEADLESS`, ...) > `config.properties`.
Test inputs (cities, airport codes, day offsets) live in `src/test/resources/testData/testData.json`;
travel dates are counted from today, so they never go stale.

## CI pipeline (`.github/workflows/ci.yml`)
Runs on push to `main`, pull requests, weekdays 02:00 UTC and manually (browser/suite inputs).

| Job | Tool | Fails the build when |
|---|---|---|
| Secret scan | Gitleaks (full git history) | any secret is found |
| SAST | CodeQL `security-and-quality` | a high/critical security finding is reported |
| Dependency scan | Trivy + CycloneDX SBOM | a fixable HIGH/CRITICAL CVE is in the Maven tree |
| UI tests | Selenium + TestNG, headless Chrome | a test fails (skips do not fail) |
| Reports | Allure 3 + security dashboard | runs even if a gate failed; publishes from `main` |

Gitleaks and Trivy run from Docker images pinned by digest. Scanner results are also uploaded to
**Security → Code scanning**. Dependabot updates Maven and GitHub Actions weekly.

## Reports
- **Allure** (`/allure/` on Pages, or the `allure-report.html` run artifact): steps with real values, severities
  from the manual sheet, categories, environment, history/trends, and screenshot + page HTML + URL on failure/skip.
- **Security dashboard** (`/security/`, or `security-report.html`): all three scanners plus the SBOM.
- **Run summary**: pipeline table, per-test results and scanner summaries on every run page.

Pages is served from the `gh-pages` branch (Settings → Pages → Deploy from a branch → `gh-pages` / root).

## Layout
```
src/main/java/com/cleartrip/
  pageObjectModel/
    basePage/        BasePage: waits, clicks, pop-ups, URL params
    commonPages/     HeaderNav
    flightPages/     FlightSearchPage, FlightResultsPage
    hotelPages/      HotelSearchPage, HotelResultsPage
    busPages/        BusSearchPage, BusResultsPage
  sharedUtilities/   Config, DriverFactory, ScreenshotUtils
  testHelpers/       DateHelper, PriceHelper
src/test/java/com/cleartrip/
  testCases/
    endToEndTests/   Flight, Hotel, Bus and Navigation E2E tests
    validationTests/ Flight, Hotel and Bus negative cases
  testFixtures/      BaseTest (browser per test)
  testHooks/         TestListener (failure evidence, Allure environment)
  testData/          TestData (loads testData.json)
src/test/resources/  testng.xml, testData/testData.json
automationScripts/   CI summaries, security dashboard, manual test case generators
```

Surefire is pinned to 3.5.x: 3.6+ runs TestNG on the JUnit Platform and no longer reads `testng.xml` suites.
