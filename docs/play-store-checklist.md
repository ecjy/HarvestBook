# Booklog → Play Store checklist

What needs to happen before a first internal-testing upload, in order.

## Phase 1 — Code prep (I do)

- [ ] **Rename package** from `com.example.harvestbook` → `com.ecjy.booklog` (Play blocks `com.example.*`). Touches: every Kotlin file, `applicationId`, manifest, AppContainer references.
- [ ] **Generate signing key** (you do once with `keytool`, I wire it in):
      ```
      keytool -genkey -v -keystore booklog-release.jks -alias booklog \
        -keyalg RSA -keysize 2048 -validity 36500
      ```
      Back it up — losing this means never updating the app.
- [ ] **Configure release signingConfig** in `app/build.gradle.kts` reading the keystore via env vars / `local.properties` (don't commit credentials).
- [ ] **Enable R8/minify** for release build + add ProGuard keep rules for Room entities, Coil, Coroutines, WorkManager.
- [ ] **Remove unneeded permissions**:
  - `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` — we only deep-link to settings, don't trigger the system dialog
  - Keep `PACKAGE_USAGE_STATS`, `POST_NOTIFICATIONS`, `QUERY_ALL_PACKAGES`, `RECEIVE_BOOT_COMPLETED`
- [ ] **Bump versionName/versionCode** baseline (already 1.0 / 1)
- [ ] **Build the signed AAB**: Build → Generate Signed Bundle → release → produces `app-release.aab`

## Phase 2 — Play Console account (you do)

- [ ] Go to https://play.google.com/console
- [ ] Pay $25 one-time developer fee (credit card)
- [ ] **Verify identity** — Google asks for government ID. Takes 1-3 days.
- [ ] Pick account type: **Personal** (individual dev)

## Phase 3 — Privacy policy hosting (you do)

- [ ] Privacy policy must be at a public URL. Easy path: GitHub Pages (free).
- [ ] Create `policies/privacy.md` in the repo and enable Pages → publishes at `https://ecjy.github.io/HarvestBook/privacy`
- [ ] Content covers: data stored locally only, no analytics, no third-party sharing, camera permission for bookmark photos. I can draft this when ready.

## Phase 4 — Store listing assets (you do, I help)

- [ ] **High-res icon**: 512×512 PNG (you have the 1024 source — I can resize)
- [ ] **Feature graphic**: 1024×500 PNG banner (you design or I generate a simple one with logo + tagline)
- [ ] **Screenshots**: minimum 2, recommended 4-8 phone screenshots (1080×2340 from your S24 Ultra is fine). Capture: Today, Bookshelves, Attribution sheet, Stats, BookDetail.
- [ ] **Short description** (80 chars): e.g. "Track reading time across Kindle, Libby, and your physical books."
- [ ] **Full description** (4000 chars): expanded — features, privacy stance, supported apps
- [ ] **App category**: Books & Reference
- [ ] **Contact email + (optional) website**

## Phase 5 — Mandatory paperwork in Console (you do, in-browser)

- [ ] **Privacy policy URL** (from Phase 3)
- [ ] **Data safety form**: easy for us — "No data collected, no data shared". Photos stored only on device.
- [ ] **Content rating questionnaire** — Booklog has no violence/sex/etc → likely rated everyone
- [ ] **Target audience**: 13+
- [ ] **Ads declaration**: No
- [ ] **App access**: No login required (entire app works offline, no account)
- [ ] **News app declaration**: No
- [ ] **Government apps**: No
- [ ] **Family policy**: No (target is 13+, not "designed for families")

## Phase 6 — Sensitive permission justifications (Play emails you)

Expect Google to ask about these. Pre-drafted answers:

- **`PACKAGE_USAGE_STATS`**: "Core feature of the app. Booklog measures the user's reading time across ebook apps (Kindle, Libby, etc) using foreground/background events. The user explicitly grants this permission during onboarding via Android's system Usage Access settings."
- **`QUERY_ALL_PACKAGES`**: "Used to detect which supported reader apps are installed, so onboarding and Settings show only the apps the user actually has. No package list leaves the device."
- **`POST_NOTIFICATIONS`** (auto-granted at install on Android <13, runtime on 13+): "Used to prompt the user to attribute a finished reading session to a book."

## Phase 7 — Release tracks

- [ ] **Internal testing**: invite yourself by email; upload AAB; no Google review. Useful sanity check that the signed build runs on a device.
- [ ] **Closed testing**: 1-20 testers invited by email; light review by Google. Last gate before public.
- [ ] **Production**: full review, 1-7 days the first time. After approval the app is searchable on Play.

## Order to execute

1. Apply for Play Console account today (verification takes days, runs in parallel)
2. While waiting → I do Phase 1 (code prep, ~1 hour)
3. While waiting → write privacy policy + take screenshots
4. Account approved → upload AAB to Internal Testing, walk through paperwork forms
5. Iterate fixes if review flags anything
6. Internal → Closed → Production

## Out of scope for first release

- Affiliate links (`docs/affiliate-links.md` — requires Associates approval which itself needs traffic)
- Goodreads CSV import
- AccessibilityService variant for auto book detection (Play won't approve; ship as separate sideload .apk later)
