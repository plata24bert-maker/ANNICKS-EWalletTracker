# ANNICKS E-Wallet Tracker — Android starter

A local-first Android Studio starter for GCash, Maya, GoTyme and MariBank.

## Included in this MVP
- Android notification listener for transaction alerts.
- Basic wallet-name, amount and cash-in/cash-out keyword detection.
- Local on-device transaction storage.
- Manual transaction entry.
- Cash-in and cash-out summaries.
- Unclear notifications are flagged for review.

## Build an APK
1. Install Android Studio and Android SDK 35.
2. Open this project folder in Android Studio.
3. Allow Gradle sync to complete.
4. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Install the APK on your Android phone.
6. Open the app, tap **Enable automatic transaction capture**, then grant notification access.

## Important limitations and safety
- This app does not log in to wallet accounts or connect to provider banking systems.
- It can only read notifications Android makes available after you explicitly grant notification access.
- Wallet apps may hide details, change notification wording, or send no notification. Detection is best-effort and must be checked against official wallet statements.
- This starter recognizes a wallet when its name appears in the notification text or package identifier. Provider-specific package identifiers and notification formats need testing on the actual phone.
- Notification access can expose sensitive notification text. Keep your phone locked and revoke access in Android Settings when no longer needed.
- The app does not request wallet PINs, OTPs, passwords, SMS access, or accessibility control.
- This ZIP is Android source code, not a compiled or signed APK.


## Added: prepaid mobile load tracking
- Record Globe, TM, Smart, TNT and DITO load sales.
- Store customer mobile number, load denomination, cost price, customer payment, status and reference.
- Calculate estimated profit as customer payment minus load cost.
- Summarize completed sales, cost and estimated profit; Pending and Failed records are excluded.
- Load records are stored locally on the device.

Load sales are entered manually in this version. Automatic loading-provider integration is not included; it would require an authorized API or provider integration. Avoid storing OTPs, wallet PINs or passwords.
