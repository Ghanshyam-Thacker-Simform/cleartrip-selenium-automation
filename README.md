# Travel site E2E automation (Selenium + Java + TestNG)

Currently targets **Cleartrip flights** (Traveloka blocks automated browsers with a CAPTCHA).
Change the site with `-DbaseUrl=...` / `BASE_URL`, but page objects are written for Cleartrip.

## Run locally
```bash
mvn test                       # visible Chrome
mvn test -Dheadless=true       # headless (what CI uses)
mvn test -Dbrowser=firefox
```
Needs JDK 17+ and Maven. Selenium Manager downloads the driver; if a stale `chromedriver`
sits on your PATH (e.g. /usr/local/bin) remove it, or it will override Selenium Manager.

Reports: `target/surefire-reports/`. Failure screenshots: `target/screenshots/`.

## Layout
- `pages/` page objects (locators live here only) · `driver/` driver factory · `config/` settings
- `src/test/.../tests` tests (TC_E2E_01, TC_CRIT_01-03 from the manual sheet)
- `.github/workflows/ui-tests.yml` CI

Config precedence: `-Dkey=value` > env var (`DEPARTURE_OFFSET_DAYS`) > `config.properties`.
