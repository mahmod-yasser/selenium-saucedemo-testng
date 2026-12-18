# Test Cases — SauceDemo
| ID | Scenario | Steps | Expected |
|---|---|---|---|
| TC-SD-01 | Valid login | Login standard_user/secret_sauce | Products page, 6 items |
| TC-SD-02 | Locked user | Login locked_out_user | "Sorry, this user has been locked out" |
| TC-SD-03 | Wrong password | Login with wrong password | Username/password mismatch error |
| TC-SD-04 | Empty credentials | Submit empty form | "Username is required" |
| TC-SD-05 | Cart add/remove | Add 2 items, remove 1 | Badge 2 → 1 |
| TC-SD-06 | Sort price low→high | Select Price (low to high) | First price $7.99 |
| TC-SD-07 | Checkout happy path | Add item → cart → checkout → finish | "Thank you for your order!" |
| TC-SD-08 | Checkout validation | Continue with empty form | "First Name is required" |
