# ParaBank API: Defect Reports

Defects found while executing the manual test cases in `ParaBank-Manual-Test-Cases.xlsx`. Each report follows the defect report structure in ISTQB CTFL v4.0.1, section 5.5.

**Test object:** ParaBank demo REST API, `https://parabank.parasoft.com/parabank/services/bank`
**Test environment:** Public demo, database reset before each run (`db.htm?action=INIT`)
**Reporter:** [your name]
**Date reported:** 2026-12-17

**Severity** is the impact on the user or business. **Priority** is the urgency of the fix.

| ID | Title | Severity | Priority | Linked test case(s) | Status |
|---|---|---|---|---|---|
| BUG-01 | Deposit accepts a negative amount and credits a different account | High | High | TC-DEP-04 | Open |
| BUG-02 | Deposit accepts a zero amount | Low | Medium | TC-DEP-03 | Open |
| BUG-03 | Withdraw accepts a zero amount | Low | Low | TC-WDR-03 | Open |
| BUG-04 | Withdraw allows an amount above the balance | High | High | TC-WDR-02 | Open |
| BUG-05 | Transfer allows an amount above the source balance | High | High | TC-TRF-02 | Open |
| BUG-06 | Bill payment allows an amount above the balance | Medium | High | TC-BIL-02 | Open |
| BUG-07 | Error message for an unknown account shows a different account number | Low | Low | TC-DEP-05 | Open |

---

## BUG-01: Deposit accepts a negative amount and credits a different account

**Severity:** High  **Priority:** High  **Status:** Open
**Linked test case:** TC-DEP-04 (Deposit negative amount)

**Description**
A deposit with a negative amount returns success. The response names account #12346, but the request was for account #12345. Account #12346 is the wrong account, so the deposit may have changed the balance of an account the customer did not select.

**Steps to reproduce**
1. Log in as `john` (password `demo`) or reset the database with `db.htm?action=INIT`.
2. Note the balance of account 12345.
3. Send `POST /deposit` with `accountId=12345` and `amount=-50`.
   Example: `curl -X POST "https://parabank.parasoft.com/parabank/services/bank/deposit?accountId=12345&amount=-50"`
4. Read the balance of account 12345 again.

**Expected result**
The request is rejected with an error status (for example 400), and no balance changes on any account.

**Actual result**
- Status 200.
- Response body: `Successfully deposited $-50 to account #12346`.
- The response names account #12346, not 12345.

**Impact**
A negative deposit is an invalid input that should never be accepted. Accepting it, and applying it to a different account, can lead to incorrect balances and an audit problem.

**Notes for the developer**
- Validate `amount > 0` on the server before any balance change.
- Check how the account ID is resolved. It seems to be changed to a different value before the update.

---

## BUG-02: Deposit accepts a zero amount

**Severity:** Low  **Priority:** Medium  **Status:** Open
**Linked test case:** TC-DEP-03 (Deposit zero amount)

**Steps to reproduce**
1. Note the balance of account 12345.
2. Send `POST /deposit` with `accountId=12345` and `amount=0`.
3. Read the balance again.

**Expected result**
The request is rejected, or it is ignored with a clear message. The balance does not change.

**Actual result**
- Status 200.
- Response body: `Successfully deposited $0.0 to account #12345`.
- The balance does not change, which matches the expected result. The response message is misleading, because it reports a deposit that did not happen.

**Impact**
Low. No money moves, but the success message is inaccurate and a client may log a deposit that did not occur.

**Before logging:** The expected result in the test case allows either rejection or being ignored. Check the ParaBank API documentation for the required behavior. If zero is allowed, close this report and update TC-DEP-03 to expect 200 with the message above.

---

## BUG-03: Withdraw accepts a zero amount

**Severity:** Low  **Priority:** Low  **Status:** Open
**Linked test case:** TC-WDR-03 (Withdraw zero amount)

**Steps to reproduce**
1. Send `POST /withdraw` with `accountId=12345` and `amount=0`.

**Expected result**
The request is rejected, or it is ignored with a clear message. The balance does not change.

**Actual result**
- Status 200.
- Response body: `Successfully withdrew $0.0 from account #12345`.
- The balance does not change.

**Impact**
Low. Same as BUG-02: no money moves, but the success message is misleading.

**Before logging:** Confirm the required behavior in the API documentation, as with BUG-02.

---

## BUG-04: Withdraw allows an amount above the balance

**Severity:** High  **Priority:** High  **Status:** Open
**Linked test case:** TC-WDR-02 (Withdraw more than balance)

**Steps to reproduce**
1. Read the balance of account 12345 (call it `B`).
2. Send `POST /withdraw` with `accountId=12345` and `amount=B + 1`.
3. Read the balance again.

**Expected result**
The request is rejected with an error status. The balance does not change.

**Actual result**
- Status 200.
- Response body: `Successfully withdrew $100.0 from account #12345`.
- The withdrawal went through even though the amount was above the balance.

**Impact**
High. Customers can withdraw money they do not have. This is an overdraft, and it breaks the business rule in the scenario SC-WDR-01: "Balances decrease correctly and overdrafts are prevented."

**Notes**
The `$100.0` result shows the withdrawal went through. Record the balance before and after the request in the bug ticket, so the developer can see the resulting negative balance.

---

## BUG-05: Transfer allows an amount above the source balance

**Severity:** High  **Priority:** High  **Status:** Open
**Linked test case:** TC-TRF-02 (Transfer more than source balance)

**Steps to reproduce**
1. Read the balances of the source account (`A`) and the destination account.
2. Send `POST /transfer` with `fromAccountId` = source, `toAccountId` = destination, and `amount = A + 1`.
3. Read both balances again.

**Expected result**
The request is rejected with an error status. Both balances are unchanged.

**Actual result**
- Status 200.
- The source balance decreases by `A + 1`, and the destination balance increases by `A + 1`.

**Impact**
High. The same overdraft problem as BUG-04, now moving money between two accounts. The source can go negative.

---

## BUG-06: Bill payment allows an amount above the balance

**Severity:** Medium  **Priority:** High  **Status:** Open
**Linked test case:** TC-BIL-02 (Pay bill with amount above balance)

**Steps to reproduce**
1. Read the balance of account 12345 (call it `B`).
2. Send `POST /billpay` with `accountId=12345` and `amount=B + 1`.
3. Read the balance again.

**Expected result**
The payment is rejected with an error status. The balance does not change.

**Actual result**
- Status 200.
- The bill amount equals `B + 1`, and the balance decreases by `B + 1`.

**Impact**
Medium. Same overdraft pattern as BUG-04, through the bill payment endpoint. Severity is Medium here because bill payments are less frequent than withdrawals, but the fix should be made with BUG-04 and BUG-05.

---

## BUG-07: Error message for an unknown account shows a different account number

**Severity:** Low  **Priority:** Low  **Status:** Open
**Linked test case:** TC-DEP-05 (Deposit to a non-existent account)

**Steps to reproduce**
1. Send `POST /deposit` with `accountId=99999` and `amount=100`.

**Expected result**
Status 400 with a message that names the account ID that was sent (99999).

**Actual result**
- Status 400 (correct).
- Response body: `Could not find account #9999`. The message shows 9999, one digit fewer than the ID that was sent.

**Impact**
Low. The status is correct and no balance changes. The wrong number in the message can mislead a user or support team trying to find the failed request.

**Notes**
This is the same kind of problem as BUG-01, where the account number in the response does not match the request. Check whether the ID is truncated or parsed incorrectly on the server. If it is, the same parsing could affect other endpoints.
