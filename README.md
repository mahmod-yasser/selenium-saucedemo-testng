# Selenium + Java + TestNG — SauceDemo

[![Tests](https://github.com/mahmod-yasser/selenium-saucedemo-testng/actions/workflows/tests.yml/badge.svg)](https://github.com/mahmod-yasser/selenium-saucedemo-testng/actions/workflows/tests.yml)


End-to-end UI automation practice project against the public demo site
[SauceDemo / Swag Labs](https://www.saucedemo.com/).

## What it covers

**67 test case executions** (37 TestNG `@Test` methods; data-driven methods run
once per data-provider row). Full scenario list in [TEST_CASES.md](TEST_CASES.md).

| Area | Executions | Coverage |
|---|---|---|
| Login (`LoginTest`) | 20 | All 5 working demo users (standard/problem/performance_glitch/error/visual — only stable behaviour asserted for the glitchy ones), locked-out user, wrong username/password, empty username/password/both, error-banner close button, direct URL access to inventory/cart/checkout steps/complete/product detail while logged out, correct login after an error, case-sensitive username |
| Inventory (`InventoryTest`) | 22 | All 6 products listed with correct prices + add/remove badge per product, sorting A→Z / Z→A / price low→high / high→low with full order assertions, product detail page per product (name/price/description/Back), add all 6 (badge = 6) then remove all, add/remove from the detail page, cart preserved across sorting and page refresh, `problem_user` broken-image defect characterised |
| Cart (`CartTest`) | 6 | Cart contents with quantities and prices, Continue Shopping keeps the cart (and adding more after it), remove from the cart page including the last item, cart lists items in add order |
| Checkout (`CheckoutTest`) | 13 | First/last/postal validation separately, Cancel from step one and step two (step-two Cancel keeps the cart), overview line items (names/prices/quantities) + item total + 8% tax rounding + grand total for varied carts (cheapest item, two items, equal-price pair, all 6 products, plus 1- and 3-item flows), Finish → thank-you → Back Home, empty-cart checkout (site allows it, $0.00 totals) |
| Burger menu (`MenuTest`) | 6 | Open/close, All Items, About (saucelabs.com), Logout (and the session is invalidated afterwards), Reset App State clears the cart |

## Tech

Java 17 · Selenium WebDriver 4.55 · TestNG 7.10 · Maven · Page Object Model
(`pages/` — Login, Inventory, ProductDetail, Cart, Checkout, Menu; `tests/`;
`base/` with a fresh headless Chrome per test). Selenium Manager resolves
ChromeDriver automatically.

## Run

```bash
mvn test                      # headless Chrome, all 67 executions
mvn test -Dheadless=false     # watch it run
```

Explicit waits only (no implicit wait). On failure, a screenshot is saved to `target/screenshots/` by a TestNG
listener. GitHub Actions (`.github/workflows/tests.yml`) runs the suite on
Java 17 with headless Chrome on every push/PR and uploads screenshots +
Surefire reports as artifacts when a run fails.

## About

Practice project by Mahmod Yasser Agamy — Manual/API QA Engineer (3+ years,
ISTQB Foundation) transitioning into test automation. Built to practise
Selenium/Java/TestNG on a public demo site; not production automation work.
