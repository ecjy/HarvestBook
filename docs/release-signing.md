# Release signing — one-time keystore setup

Do this once, before your first Play Store upload. Back up the keystore file safely — if you lose it, you can never update the published app (Google won't let you re-sign with a new key without going through a Play App Signing reset, which is a multi-week process).

## 1. Generate the keystore

In a terminal at the repo root:

```bash
keytool -genkey -v \
  -keystore booklog-release.jks \
  -alias booklog \
  -keyalg RSA \
  -keysize 2048 \
  -validity 36500
```

It prompts for:
- **Keystore password** — pick a strong one and remember it
- **Key password** — same as keystore password is fine
- Name, org, locality — fill anything; not user-visible
- Confirm "yes"

Produces `booklog-release.jks` in the repo root. **This file is in `.gitignore` — do not commit it.**

## 2. Create `keystore.properties` (in repo root)

```properties
BOOKLOG_KEYSTORE_PATH=booklog-release.jks
BOOKLOG_KEYSTORE_PASSWORD=<your keystore password>
BOOKLOG_KEY_ALIAS=booklog
BOOKLOG_KEY_PASSWORD=<your key password>
```

Also gitignored.

## 3. Back up

Copy `booklog-release.jks` AND `keystore.properties` to a safe place — encrypted USB drive, password manager file attachment, secure cloud storage. The file is small (~3KB).

If you ever change machines, copy both back to the repo root before building release.

## 4. Build the signed AAB

```bash
gradlew.bat :app:bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

This is what you upload to Play Console.

## Verify signing worked

```bash
keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab
```

Should show your certificate info. If it says "no signature" the build wasn't signed — check that `keystore.properties` exists and is readable.

## CI / shared dev machines

Instead of `keystore.properties`, set environment variables:
- `BOOKLOG_KEYSTORE_PATH`
- `BOOKLOG_KEYSTORE_PASSWORD`
- `BOOKLOG_KEY_ALIAS`
- `BOOKLOG_KEY_PASSWORD`

The `app/build.gradle.kts` checks env vars as a fallback if the properties file is missing.
