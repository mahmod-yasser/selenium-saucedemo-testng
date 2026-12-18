# Test Cases — SauceDemo

48 test case executions: 24 TestNG `@Test` methods, where data-driven methods
run once per data-provider row (each row below is one execution).

## Login (`LoginTest` — 6 methods, 15 executions)

| ID | Scenario | Expected |
|---|---|---|
| TC-SD-01 | Login as `standard_user` | Products page, 6 items, URL ends `/inventory.html` |
| TC-SD-02 | Login as `problem_user` (broken images by design) | Products page, 6 items (only stable behaviour asserted) |
| TC-SD-03 | Login as `performance_glitch_user` (slow by design) | Products page, 6 items |
| TC-SD-04 | Login as `error_user` (action errors by design) | Products page, 6 items (only stable behaviour asserted) |
| TC-SD-05 | Login as `visual_user` (visual glitches by design) | Products page, 6 items (only stable behaviour asserted) |
| TC-SD-06 | Login as `locked_out_user` | "Sorry, this user has been locked out", stays on login page |
| TC-SD-07 | Wrong username, correct password | "Username and password do not match" |
| TC-SD-08 | Correct username, wrong password | "Username and password do not match" |
| TC-SD-09 | Both fields empty | "Username is required" |
| TC-SD-10 | Empty username, password filled | "Username is required" |
| TC-SD-11 | Username filled, empty password | "Password is required" |
| TC-SD-12 | Close the login error banner with its X button | Error disappears, login form still shown |
| TC-SD-13 | Open `/inventory.html` directly while logged out | Redirect to login, "You can only access '/inventory.html' when you are logged in" |
| TC-SD-14 | Open `/cart.html` directly while logged out | Redirect to login, "You can only access '/cart.html' when you are logged in" |
| TC-SD-15 | Open `/checkout-step-one.html` directly while logged out | Redirect to login, "You can only access '/checkout-step-one.html' when you are logged in" |

## Inventory (`InventoryTest` — 4 methods, 17 executions)

| ID | Scenario | Expected |
|---|---|---|
| TC-SD-16 | Sauce Labs Backpack listed; add then remove | Price $29.99; badge 1 + button flips to Remove, then badge gone |
| TC-SD-17 | Sauce Labs Bike Light listed; add then remove | Price $9.99; badge 1 + button flips to Remove, then badge gone |
| TC-SD-18 | Sauce Labs Bolt T-Shirt listed; add then remove | Price $15.99; badge 1 + button flips to Remove, then badge gone |
| TC-SD-19 | Sauce Labs Fleece Jacket listed; add then remove | Price $49.99; badge 1 + button flips to Remove, then badge gone |
| TC-SD-20 | Sauce Labs Onesie listed; add then remove | Price $7.99; badge 1 + button flips to Remove, then badge gone |
| TC-SD-21 | Test.allTheThings() T-Shirt (Red) listed; add then remove | Price $15.99; badge 1 + button flips to Remove, then badge gone |
| TC-SD-22 | Sort Name (A to Z) | Full order: Backpack, Bike Light, Bolt T-Shirt, Fleece Jacket, Onesie, Test.allTheThings() T-Shirt (Red) with matching prices |
| TC-SD-23 | Sort Name (Z to A) | Full reverse alphabetical order of names and prices |
| TC-SD-24 | Sort Price (low to high) | Prices $7.99 → $49.99 in order, names Onesie first, Fleece Jacket last |
| TC-SD-25 | Sort Price (high to low) | Prices $49.99 → $7.99 in order, names Fleece Jacket first, Onesie last |
| TC-SD-26 | Open Sauce Labs Backpack detail page, then Back | Name, $29.99, description mentions "carry.allTheThings()"; Back returns to Products |
| TC-SD-27 | Open Sauce Labs Bike Light detail page, then Back | Name, $9.99, description mentions "riding your bike at night"; Back returns to Products |
| TC-SD-28 | Open Sauce Labs Bolt T-Shirt detail page, then Back | Name, $15.99, description mentions "testing superhero"; Back returns to Products |
| TC-SD-29 | Open Sauce Labs Fleece Jacket detail page, then Back | Name, $49.99, description mentions "midweight quarter-zip fleece jacket"; Back returns to Products |
| TC-SD-30 | Open Sauce Labs Onesie detail page, then Back | Name, $7.99, description mentions "junior automation engineer"; Back returns to Products |
| TC-SD-31 | Open Test.allTheThings() T-Shirt (Red) detail page, then Back | Name, $15.99, description mentions "cozying up to your keyboard"; Back returns to Products |
| TC-SD-32 | Add all 6 products, then remove all 6 | Badge = 6, then badge gone |

## Cart (`CartTest` — 3 methods, 3 executions)

| ID | Scenario | Expected |
|---|---|---|
| TC-SD-33 | Add Backpack + Onesie, open cart | "Your Cart", both items listed, quantity 1 each, prices $29.99 / $7.99 |
| TC-SD-34 | Continue shopping from the cart | Back on Products, badge still 1 (cart kept) |
| TC-SD-35 | Remove one of two items on the cart page | 1 item left (Fleece Jacket), badge drops to 1 |

## Checkout (`CheckoutTest` — 6 methods, 8 executions)

| ID | Scenario | Expected |
|---|---|---|
| TC-SD-36 | Continue with first name empty | "First Name is required", stays on Checkout: Your Information |
| TC-SD-37 | Continue with last name empty | "Last Name is required", stays on Checkout: Your Information |
| TC-SD-38 | Continue with postal code empty | "Postal Code is required", stays on Checkout: Your Information |
| TC-SD-39 | Cancel on checkout step one | Back on Your Cart, item still in cart |
| TC-SD-40 | Cancel on checkout overview (step two) | Back on Products (`/inventory.html`) |
| TC-SD-41 | Checkout 1 item (Backpack), verify overview, Finish, Back Home | Item total $29.99, tax $2.40 (8%), total $32.39, SauceCard #31337, Free Pony Express Delivery; "Thank you for your order!"; Back Home → Products, badge gone |
| TC-SD-42 | Checkout 3 items (Backpack + Bike Light + Onesie), verify overview | Item total $47.97, tax $3.84 (8%), grand total $51.81 |
| TC-SD-43 | Checkout with an empty cart (site allows it) | Overview totals $0.00 / $0.00 / $0.00, Finish shows "Thank you for your order!" (actual site behaviour) |

## Burger menu (`MenuTest` — 5 methods, 5 executions)

| ID | Scenario | Expected |
|---|---|---|
| TC-SD-44 | Open then close the burger menu | Menu opens with links visible, then closes |
| TC-SD-45 | Menu → All Items from the cart page | Lands on Products (`/inventory.html`) |
| TC-SD-46 | Menu → About | Leaves the demo site, lands on saucelabs.com |
| TC-SD-47 | Menu → Logout | Back on the login page |
| TC-SD-48 | Menu → Reset App State with 2 items in cart | Cart badge disappears |
