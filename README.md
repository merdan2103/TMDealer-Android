# TMDealer Android 2.0

Native Android application for TMDealer, built with Kotlin and Jetpack Compose.

## Mobile roles

The mobile application supports exactly two account roles:

- **Buyer** — public QR verification, authenticated product details, confirmation of an eligible purchase, purchase history and account settings.
- **Retail Seller** — scan and register a sale for a product code currently assigned to the seller's stock, sales summary, sales history and seller account/profile settings.

Administrator, Manufacturer and Dealer workflows remain in the web application. The Android app must not expose their dashboards, business applications, product management, stock transfers or profile switching. A role is granted by the backend; the mobile client must not allow the user to self-select a privileged role.

## Buyer purchase rules

- A Buyer may confirm only a sale for which the backend returns `can_claim=true`.
- This is limited to a sale with type `registered_buyer` and status `pending`.
- Confirmation calls `POST /api/v1/catalog/scan/{token}/claim/`; the server links the authenticated Buyer to the purchase and completes the sale.
- A QR code without a pending registered-buyer sale is for product verification only. It must not expose sale details or allow arbitrary purchase claiming.
- Purchase history comes from `GET /api/v1/catalog/my-purchases/` and contains only purchases associated with the authenticated Buyer.

## Retail Seller rules

- The Seller registers sales only for product codes currently assigned to their own stock.
- The backend verifies ownership and rejects codes already sold/reserved or still inside a closed product group.
- Supported sale types:
  - `anonymous` — completes immediately and stores no buyer contact data.
  - `personal_data` — requires explicit consent and both buyer name and phone; the server records consent metadata.
  - `registered_buyer` — remains pending until the Buyer confirms from their own account.
- Do not send buyer name/phone for anonymous or registered-buyer sales.
- The Seller can view only their own history through `GET /api/v1/catalog/my-sales/`.
- Inventory, QR batches and stock transfers are not Seller mobile workflows.

## Account and contact security

- Buyer registration creates a Buyer account and requires email verification before sign-in.
- Access and refresh tokens are stored using Android encrypted preferences.
- Current account name is updated through `PATCH /api/v1/auth/me/`.
- Phone verification uses `POST /api/v1/auth/phone/request-verification/` and `POST /api/v1/auth/phone/confirm-verification/`. The six-digit code is time-limited and server-enforced.
- Email change uses `POST /api/v1/auth/email/request-change/`. The current address is not changed until the user opens the verification link delivered to the proposed new address.
- Retail Seller business details are read/updated through `/api/v1/auth/profile/`.
- Password reset must not be presented as an available feature until a matching deployed Django endpoint is implemented and verified.

## Role-based navigation

Buyer bottom navigation:
1. Home — overview and quick actions.
2. QR verification — scan a product QR and display only permitted product information.
3. My purchases — confirmed purchases belonging to the current account.
4. Profile — personal data and account security/contact settings.

Retail Seller bottom navigation:
1. Overview — seller identity and sales metrics.
2. Register sale — scan an item and register a sale using one of the permitted sale types.
3. Sales history — own sales with pending/completed status.
4. Profile — personal account and editable Retail Seller business profile.

Navigation labels and app content should be localized in English, Russian and Turkmen.

## Backend

Production API base URL: `https://tmdealer.fsp.pe/`

Use the current Django REST API. Do not reintroduce the legacy PHP VPS API contract.

Key mobile endpoints:
- `POST /api/v1/auth/login/`
- `POST /api/v1/auth/register/`
- `GET /api/v1/auth/verify-email/?token=...`
- `GET /api/v1/auth/me/`
- `PATCH /api/v1/auth/me/`
- `POST /api/v1/auth/phone/request-verification/`
- `POST /api/v1/auth/phone/confirm-verification/`
- `POST /api/v1/auth/email/request-change/`
- `GET/PATCH /api/v1/auth/profile/` (Retail Seller only)
- `GET /api/v1/catalog/scan/{token}/`
- `POST /api/v1/catalog/sales/` (Retail Seller only)
- `POST /api/v1/catalog/scan/{token}/claim/` (Buyer only when `can_claim=true`)
- `GET /api/v1/catalog/my-purchases/` (Buyer only)
- `GET /api/v1/catalog/my-sales/` (Retail Seller only)

## Build

GitHub Actions runs the Android debug build using JDK 17, Gradle 8.9 and Android SDK 35. The generated APK is published as a workflow artifact.


<!-- CI trigger: latest workspace source commit 5515dba0cc0bb26fb23310b9ef64029d04805b84 -->
