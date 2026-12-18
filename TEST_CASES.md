# Test Cases — SauceDemo

67 test case executions: 37 TestNG `@Test` methods, where data-driven methods
run once per data-provider row (each row below is one execution).

## Login (`LoginTest` — 8 methods, 20 executions)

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
| TC-SD-49 | Open `/checkout-step-two.html` directly while logged out | Redirect to login, "You can only access '/checkout-step-two.html' when you are logged in" |
| TC-SD-50 | Open `/checkout-complete.html` directly while logged out | Redirect to login, "You can only access '/checkout-complete.html' when you are logged in" |
| TC-SD-51 | Open `/inventory-item.html?id=0` directly while logged out | Redirect to login, "You can only access '/inventory-item.html' when you are logged in" |
| TC-SD-52 | Wrong password first, then retry with the correct password | Mismatch error first, then Products page with 6 items |
| TC-SD-53 | Login as `STANDARD_USER` (uppercase) | "Username and password do not match" (username is case-sensitive), stays on login page |

## Inventory (`InventoryTest` — 9 methods, 22 executions)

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
| TC-SD-54 | Add Sauce Labs Bike Light from its detail page, then Back | Badge = 1 and detail button flips to Remove; back on Products badge still 1, button still Remove |
| TC-SD-55 | Remove Sauce Labs Backpack from its detail page (added on Products), then Back | Badge gone and detail button flips back to Add to cart; back on Products badge gone, button Add to cart |
| TC-SD-56 | Add Backpack, then sort Price (high to low) | Fleece Jacket first; badge still 1 and Backpack button still Remove (cart survives sorting) |
| TC-SD-57 | Add Backpack + Onesie, then refresh the page | Products reloads, badge still 2, both buttons still Remove |
| TC-SD-58 | `problem_user` product images (known seeded defect, characterisation) | All 6 product images share the same placeholder `src` |

## Cart (`CartTest` — 6 methods, 6 executions)

| ID | Scenario | Expected |
|---|---|---|
| TC-SD-33 | Add Backpack + Onesie, open cart | "Your Cart", both items listed, quantity 1 each, prices $29.99 / $7.99 |
| TC-SD-34 | Continue shopping from the cart | Back on Products, badge still 1 (cart kept) |
| TC-SD-35 | Remove one of two items on the cart page | 1 item left (Fleece Jacket), badge drops to 1 |
| TC-SD-59 | Remove the last remaining item on the cart page | 0 items listed, badge gone, stays on Your Cart |
| TC-SD-60 | Add Onesie then Backpack (reverse catalogue order), open cart | Cart lists Onesie first, then Backpack (add order), prices $7.99 / $29.99 |
| TC-SD-61 | Continue shopping, then add a second item | Badge = 2; cart holds Bike Light + Onesie, quantity 1 each |

## Checkout (`CheckoutTest` — 8 methods, 13 executions)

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
| TC-SD-62 | Overview for Onesie only | Line item Onesie $7.99 qty 1; item total $7.99, tax $0.64 (8% of $7.99 = $0.6392, rounded), total $8.63 |
| TC-SD-63 | Overview for Bike Light + Fleece Jacket | Line items $9.99 / $49.99 qty 1 each; item total $59.98, tax $4.80 ($4.7984 rounded), total $64.78 |
| TC-SD-64 | Overview for Bolt T-Shirt + Test.allTheThings() T-Shirt (Red) (equal-price pair) | Line items $15.99 / $15.99 qty 1 each; item total $31.98, tax $2.56 ($2.5584 rounded), total $34.54 |
| TC-SD-65 | Overview for all 6 products | All 6 line items with catalogue prices, qty 1 each; item total $129.94, tax $10.40 ($10.3952 rounded), total $140.34 |
| TC-SD-66 | Cancel on checkout overview, then open the cart | Back on Products, badge still 1, Backpack still in the cart |

## Burger menu (`MenuTest` — 6 methods, 6 executions)

| ID | Scenario | Expected |
|---|---|---|
| TC-SD-44 | Open then close the burger menu | Menu opens with links visible, then closes |
| TC-SD-45 | Menu → All Items from the cart page | Lands on Products (`/inventory.html`) |
| TC-SD-46 | Menu → About | Leaves the demo site, lands on saucelabs.com |
| TC-SD-47 | Menu → Logout | Back on the login page |
| TC-SD-48 | Menu → Reset App State with 2 items in cart | Cart badge disappears |
| TC-SD-67 | Menu → Logout, then open `/inventory.html` directly | Redirect to login, "You can only access '/inventory.html' when you are logged in" (session invalidated) |
