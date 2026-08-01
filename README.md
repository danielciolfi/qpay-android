# QPay — Android

The Android client for QPay. Kotlin, MVVM, coroutines.

This repository is an excerpt prepared for a workshop: it contains the checkout
path only. It is not a buildable application.

| Module | Purpose |
|---|---|
| `com.qpay.cart` | Cart model |
| `com.qpay.payment` | Payment gateway client |
| `com.qpay.analytics` | Analytics tracking interface |
| `com.qpay.checkout` | Checkout screen and view model |

The iOS client lives in a separate repository, maintained by a separate team.
Both are expected to behave identically from the user's point of view.
