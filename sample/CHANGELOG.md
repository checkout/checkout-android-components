# Changelog

## [3.3.0]

### Added
- **New redirect APMs** — MobilePay and Vipps are selectable as payment methods on the Flow component

### Changed
- Bumped `checkout-android-components` to `3.3.0`
- Added the currencies (`DKK`, `NOK`) and countries (`DK`, `NO`) the new APMs require
- The Flow component now enables all payment methods by default

## [3.1.0]

### Added
- **New redirect APMs** — EPS, Alma, Benefit, Multibanco, Przelewy24 (P24), and QPay are selectable as payment methods on the Flow component
- **Delete saved card** — new "Allow remove saved card" toggle in Stored Card settings, wiring `StoredCardConfiguration.allowRemoveInstrument`

### Changed
- Bumped `checkout-android-components` to `3.1.0`
- Added the currencies (`BHD`, `PLN`, `QAR`) and countries (`AT`, `FR`, `BH`, `PT`, `PL`, `QA`) the new APMs require

## [3.0.0]

### Added
- **Merchant-specific subdomain (MSSD) routing** — the mandatory `baseUrlPrefix` is now passed to `CheckoutComponentConfiguration`, derived from the configured client id, and applied to the create/submit payment-session host
- **Risk data in tokenization** — new "Include Risk data in tokenization" toggle in Advanced settings, wiring `ComponentOption.includeRiskDataInTokenization`; the device session id is surfaced in the tokenization result

### Changed
- Bumped `checkout-android-components` to `3.0.0`
- Country names now follow the configured SDK locale across Address, Card, Remember Me, and APMs

## [2.0.0] - 2026-06-08

### Added
- **Tabby and Tamara support** — both APMs are available as standalone components and as options within the Flow component
- **Region Presets** — new preset selector in settings that populates currency, country, payment methods, locale, and customer email in one tap; available presets: UK, EU, MENA (AED), MENA (SAR), APAC
- **Currency selector** — manually override the payment session currency
- **Address Country selector** — manually override the billing/shipping country
- **Customer Email field** — configurable customer email included in payment session creation; MENA presets pre-fill `otp.success@tabby.ai` for Tabby test flows
- **Billing, shipping, and customer** fields now included in payment session creation
- **`reference`** field added to payment session requests

### Fixed
- Splash screen icon no longer cropped on Android 12+ (API 31+)

### Changed
- Default payment session amount updated to `10500` for AED support
- Phone country code is now derived from the selected country using the `Country` enum rather than being hardcoded
- Bumped `checkout-android-components` to `2.0.0`
- Added `redirect-handler`, `payment-methods-core`, and `payment-methods-redirect` artifacts

## [1.11.0]

- Bumped `checkout-android-components` to `1.11.0`

## [1.9.0]

- Bumped `checkout-android-components` to `1.9.0`
- Added Google Pay (wallet component)
