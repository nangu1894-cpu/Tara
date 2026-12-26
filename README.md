# Rose Ride: two-app Android Studio prototype

**Status: early functional UI/source prototype, NOT a production-ready APK.** No APK has been compiled or tested. No actual payments, OTP login, wallet credit, subscription activation, ride monitoring, or auto-accept are implemented. Do not use with real money.

## Build
1. Open `RoseRide` folder in Android Studio (JDK 17, Android SDK 35; compatible Gradle/AGP environment). Gradle wrapper is not included; Android Studio may prompt for Gradle setup.
2. In Firebase Console create one project and register **two Android apps** with package names `com.roseride.driver` and `com.roseride.admin`.
3. Put each app's own `google-services.json` in its module (`driver/`, `admin/`). Enable Firestore and Firebase Authentication (anonymous for driver demo; email/password for admin).
4. Deploy `firestore.rules`. For admin access, set a custom claim `admin=true` on the authorized Firebase Auth user using a privileged Firebase Admin SDK process, then sign out/in to refresh token. **Never set admin claims in Android app.**
5. Gradle sync, select `driver` or `admin` run configuration, build/debug. If using command line, install compatible Gradle and run `gradle :driver:assembleDebug` or `gradle :admin:assembleDebug`.
6. For phone-only use, a trusted remote Android build environment is needed; this ZIP is source, not an APK.

## Present
- Driver: editable local vehicle/pickup/drop/20 exclusion filters; Firestore city rate listener; optional accessibility settings onboarding; demo anonymous authentication.
- Admin: Firebase email login; city/vehicle minimum fare and per-km thresholds; city deletion; global plan price; protected by Firestore admin claim.
- Accessibility service: declared, intentionally inert; no third-party app reading or clicking.

## Critical production work remaining
- Server endpoints: Fast2SMS send/verify/resend OTP, exchange verified phone for Firebase custom token; rate limits, replay protection.
- Server-only transactional welcome credit exactly once; immutable ledger; no client-side wallet edits.
- Cashfree server-side order creation, signed webhook verification, server-to-server order status verification and idempotent wallet credit; add Android checkout SDK.
- Server-enforced plan purchase, 24-hour expiry, access checks, admin-controlled price/bonus and subscriptions.
- Authorized ride-provider integration; only integrate with explicit provider approval and compatible APIs. Accessibility auto-clicking third-party apps is **not** included. Do not assume simultaneous background access to Ola/Uber/Rapido works.
- Driver block controls, secure audit logs, analytics, notification sound, vibration, foreground-service policy review, QA and release signing.

Secrets belong in backend environment variables, not Android `local.properties` or APK. Firebase `google-services.json` is not an API secret but must match each package. Rules must be deployed before production.

## Sources
- https://developer.android.com/guide/topics/ui/accessibility/service
- https://firebase.google.com/docs/android/learn-more
- https://www.fast2sms.com/help/smart-otp-send-otp-api/
- https://www.cashfree.com/docs/payments/online/mobile/android
