# Android Execution → automation backlog

Source of truth: **`Android Execution`** sheet in `docs/Bynfor_Mobile_Detailed_QA_Test_Plan.xlsm` (not Mobile Dashboard rollups).

## Assignee split (Ahsan Khan / Bobby)

Column **Assignee** (AG) balances **~50/50** across unique `MOB-RR-*` cases (**217** IDs). Roughly the **top 45%** by a complexity score (priority, suite/group, payment/auction keywords) go **~68% to Bobby** and **~32% to Ahsan**; remaining cases fill out an even **109 / 108** split.

Re-apply after sheet changes:

```powershell
python scripts/assign-android-execution-assignees.py
```

`update-android-execution-automation-columns.py` only sets **Automated** Yes/No — it does **not** overwrite Assignee.

## Module order (critical first)

| Order | Suite (Android Execution) | Rows (unique MOB-RR) | Automation folder / tag |
|------:|---------------------------|---------------------:|-------------------------|
| 1 | **Account & Onboarding** | 9 | `@qa-suite-account-onboarding` → `features/qa/android-execution/account-onboarding/` |
| 2 | **Mobile Native** | 12 | `@qa-suite-mobile-native` → `features/qa/android-execution/mobile-native/` |
| 3 | **Buyer Purchase** | 12 | `@qa-suite-buyer-purchase` → `features/qa/android-execution/buyer-purchase/` |
| 4 | **Referrals & Distributor** | 20 | `@qa-suite-referrals-distributor` → `features/qa/android-execution/referrals-distributor/` |
| 5 | **Offers** | 12 | `@qa-suite-offers` → `features/qa/android-execution/offers/` |
| 6+ | Remaining suites | … | Same pattern |

Filter a module:

```powershell
mvn test -Pqa-account-onboarding
mvn test -Pqa-mobile-native
mvn test -Pqa-buyer-purchase
mvn test -Pqa-referrals-distributor
mvn test -Pqa-offers
mvn test -Pqa-ahsna-commerce
```

## Referrals & Distributor status (MOB-RR-174–193)

Partnership Programs drawer → **Become A Partner** (tabs: Reference Record, History, application), **Sales Referrals**, **Distributor Partnership**, **Partnership Contacts**. **Partial** — UI reachability; no live commission/payout assertions.

| Case ID | Automation |
|---------|------------|
| MOB-RR-174 – MOB-RR-193 | **Automated** — `@qa-suite-referrals-distributor` (Assignee: Ahsan Khan on sheet) |

## Case ID tags

Every scenario from the sheet uses **`@MOB-RR-###`** so results map to Android Execution column A.

## Account & Onboarding status

| Case ID | Sheet objective (short) | Automation |
|---------|-------------------------|------------|
| MOB-RR-001 | Register buyer + verify + login | **Automated** — `@register-login` + profile anchor `@MOB-RR-001` |
| MOB-RR-002 | Reset password by email | **Automated** — forgot-password UI through submit screen |
| MOB-RR-003 | Reset password by phone/OTP | **Automated** — phone option on reset screen (no live OTP) |
| MOB-RR-004 | Become seller / store | **Automated** — drawer → Store Information |
| MOB-RR-005 | Listing verification fee | **Automated** — add listing → store/plan dialog |
| MOB-RR-006 | $300 unverified bid limit | **Partial** — open featured product from home |
| MOB-RR-007 | Membership upgrade | **Partial** — account member label visible |
| MOB-RR-008 | Role separation | **Partial** — partnership + Partner Center nav |
| MOB-RR-172 | Membership refund | **Partial** — drawer → Wallet area visible |

## Mobile Native status

| Case ID | Sheet objective (short) | Automation |
|---------|-------------------------|------------|
| MOB-RR-129 | Fresh install / login / logout / relaunch session | **Automated** |
| MOB-RR-139 | Accessibility / critical controls | **Partial** — login + bottom-nav shell |
| MOB-RR-131 | Background during checkout | **Automated** — background/resume home |
| MOB-RR-130 | App upgrade | **Partial** — relaunch while signed-in |
| MOB-RR-132 | Force-close during payment | **Partial** — Buy Now → relaunch smoke |
| MOB-RR-133 | Wi-Fi / cellular switch | **Partial** — airplane toggle + relaunch |
| MOB-RR-134 | Push / deep link | **Partial** — `https://bynfor.com` VIEW intent |
| MOB-RR-135 | Camera permission | **Automated** |
| MOB-RR-136 | Microphone permission | **Automated** |
| MOB-RR-137 | Interrupted upload | **Partial** — Moments tab + dismiss overlay |
| MOB-RR-138 | 3DS / browser return | **Partial** — Buy Now + deep link resume |
| MOB-RR-140 | Clock / timezone | **Partial** — sale deadline label on PDP |

## Buyer Purchase status

Stripe **test card** `4242424242424242` (see `config.properties.example`). **Update Info** phone: `test.buyer.phone` (e.g. `7027024718` — vary last digits if “already on another account”); dev OTP **`6969`**. After one successful profile save, `no.reset=true` skips the gate on reruns.

| Case ID | Sheet objective (short) | Automation |
|---------|-------------------------|------------|
| MOB-RR-009 | Buy It Now through payment, receipt, history | **E2E** — Buy Now → cart → Stripe pay → confirmation + ORDERS |
| MOB-RR-010 | Cart checkout / stock | **E2E** — add to cart → Stripe pay → confirmation |
| MOB-RR-011 | Multi-item → one payment | **E2E** — multi line cart → single Stripe payment |
| MOB-RR-012 | Avalara / address tax | **E2E partial** — city + tax line → Stripe pay (no Avalara API assert) |
| MOB-RR-013 | Tax-exempt buyer | **E2E partial** — paid order in history (no exempt fixture) |
| MOB-RR-014 | Discount / gift card | **E2E partial** — promo UI → Stripe pay |
| MOB-RR-015 | Local pickup + receipt | **E2E partial** — pickup when offered → Stripe pay |
| MOB-RR-016 | Shipping / insurance | **E2E partial** — shipping step → Stripe pay |
| MOB-RR-017 | History states + actions | **E2E** — pay → tabs + paid order row |
| MOB-RR-018 | Duplicate charge guard | **E2E partial** — pay then second submit + history tabs |
| MOB-RR-019 | Inventory race | **Partial** — sealed bid browse smoke only |
| MOB-RR-020 | Relaunch without duplicate pay | **E2E** — pay → relaunch → history still has order |

Re-export rows: `python scripts/export-android-execution-module.py "<Suite Name>"`

## Offers status (MOB-RR-031–042)

Buyer **E2E**: home Best Offer → Make Offer form → submit below threshold → rejection feedback → **Bids/Offers** manage list (no Pay Now / no Stripe).

| Case ID | Sheet objective (short) | Automation |
|---------|-------------------------|------------|
| MOB-RR-031 | Below threshold rejected, no payment | **E2E** — `@qa-suite-offers` |
| MOB-RR-034 | Rejected offer not payable later | **E2E** — manage offers |
| MOB-RR-036 | Manual offer below reserve auto-reject | **E2E** — catalog scan for Manual PDP |
| MOB-RR-039 | Automatic below reserve auto-reject | **E2E** — catalog scan for Automatic PDP |
| MOB-RR-042 | History matches buyer manage offers | **E2E** — history tab smoke |
| MOB-RR-032–033, 035, 037–038, 040–041 | Seller accept/counter/pay enforcement | **Deferred** — needs seller test account / backend fixture |

Config: `test.offer.below.threshold.amount`, `test.offer.best.listing.index`, `test.offer.catalog.scan.max` in `config.properties`.

## Ahsan commerce pack (25 cases — not Bobby)

**Sealed Bid & Auction Event** (7): MOB-RR-043, 045, 046, 052, 063–065 → `features/qa/android-execution/ahsna-commerce/mob_rr_sealed_bid_auction.feature`

**Returns & Refunds** (12): MOB-RR-151–162 → `mob_rr_returns_refunds.feature`

**Auction-linked Rewards** (6): MOB-RR-090–095 → `mob_rr_auction_rewards.feature`

Tag: `@qa-suite-ahsna-commerce`. Config: `test.sealed.bid.amount`. Google Sheet rows: `python scripts/export-ahsna-google-rows.py`.