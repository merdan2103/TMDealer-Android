# TMDealer Android 2.0

Native Android client for the current TMDealer platform.

## Mobile scope

- Buyer / ordinary user
- Approved Retail Seller
- QR product verification
- Buyer purchase confirmation
- Retail Seller sale registration
- Purchase and sale history
- Account settings
- Russian, English and Turkmen localization

Dealer, Manufacturer and Administrator workflows remain web-only. The Android app must not expose business-profile application, onboarding or switching flows for Dealer or Manufacturer.

## Backend migration

This branch is dedicated to connecting the Android client to the current Django REST backend. Do not use the legacy PHP VPS API contract.

Production API host: `https://tmdealer.fsp.pe/`

The API contract must be verified against the deployed Django backend before enabling each feature. No server/database changes are performed by this Android repository.

## Build

GitHub Actions builds a debug APK on pushes, pull requests and manual workflow dispatch.

The workflow currently builds the existing codebase; API migration and functional verification are tracked separately.
