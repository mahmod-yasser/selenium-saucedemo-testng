# Selenium + Java + TestNG — SauceDemo
End-to-end UI automation practice project against the public demo site
[SauceDemo / Swag Labs](https://www.saucedemo.com/).
## What it covers
Login (valid, locked-out, invalid, empty), cart add/remove with badge checks,
price sorting, full checkout, and checkout form validation — 8 TestNG tests.
Full scenarios in [TEST_CASES.md](TEST_CASES.md).
## Tech
Java 17 · Selenium WebDriver 4.21 · TestNG 7.10 · Maven · Page Object Model
(`pages/`, `tests/`, `base/`). Selenium Manager resolves ChromeDriver automatically.
## Run
```bash
mvn test                      # headless Chrome
mvn test -Dheadless=false     # watch it run
```
## About
Practice project by Mahmod Yasser Agamy — Manual/API QA Engineer (3+ years, ISTQB
Foundation) transitioning into test automation. Built to practise Selenium/Java/TestNG
on a public demo site; not production automation work.
