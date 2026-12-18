# Selenium + Java + TestNG — SauceDemo

End-to-end UI automation practice project against the public demo site
[SauceDemo / Swag Labs](https://www.saucedemo.com/).

## What it covers

**48 test case executions** (24 TestNG `@Test` methods; data-driven methods run
once per data-provider row). Full scenario list in [TEST_CASES.md](TEST_CASES.md).

| Area | Executions | Coverage |
|---|---|---|
| Login (`LoginTest`) | 15 | All 5 working demo users (standard/problem/performance_glitch/error/visual — only stable behaviour asserted for the glitchy ones), locked-out user, wrong username/password, empty username/password/both, error-banner close button, direct URL access to inventory/cart/checkout while logged out |
| Inventory (`InventoryTest`) | 17 | All 6 products listed with correct prices + add/remove badge per product, sorting A→Z / Z→A / price low→high / high→low with full order assertions, product detail page per product (name/price/description/Back), add all 6 (badge = 6) then remove all |
| Cart (`CartTest`) | 3 | Cart contents with quantities and prices, Continue Shopping keeps the cart, remove from the cart page |
| Checkout (`CheckoutTest`) | 8 | First/last/postal validation separately, Cancel from step one and step two, overview item total + 8% tax + grand total for 1 and 3 items, Finish → thank-you → Back Home, empty-cart checkout (site allows it, $0.00 totals) |
| Burger menu (`MenuTest`) | 5 | Open/close, All Items, About (saucelabs.com), Logout, Reset App State clears the cart |

## Tech

Java 17 · Selenium WebDriver 4.21 · TestNG 7.10 · Maven · Page Object Model
(`pages/` — Login, Inventory, ProductDetail, Cart, Checkout, Menu; `tests/`;
`base/` with a fresh headless Chrome per test). Selenium Manager resolves
ChromeDriver automatically.

## Run

```bash
mvn test                      # headless Chrome, all 48 executions
mvn test -Dheadless=false     # watch it run
```

## About

Practice project by Mahmod Yasser Agamy — Manual/API QA Engineer (3+ years,
ISTQB Foundation) transitioning into test automation. Built to practise
Selenium/Java/TestNG on a public demo site; not production automation work.
