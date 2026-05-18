---
title: Booklog Privacy Policy
---

# Booklog Privacy Policy

**Last updated:** 18 May 2026

Booklog is an Android app that tracks how long you read in ebook apps (Kindle, Libby, Kobo, and others) and lets you attribute each reading session to a book. This policy explains what data the app handles and where it goes.

## Short version

- **Booklog stores everything on your device. Nothing is uploaded to our servers.**
- We don't have servers. There is no Booklog account.
- We do not use analytics, advertising SDKs, or trackers of any kind.
- The only network requests Booklog makes go to Google Books and OpenLibrary — *only when you actively search* for a book to add — to fetch the book's title, author, and cover image.

## What data Booklog reads on your phone

To do its job, the app uses Android's standard system APIs:

- **Usage Access (`PACKAGE_USAGE_STATS`)** — reads the same per-app foreground/background events that Android's own "Digital Wellbeing" uses, so we know when you opened and left Kindle (or other ebook apps you choose). You grant this permission explicitly in Android Settings during onboarding.
- **Notifications (`POST_NOTIFICATIONS`)** — to ping you after a reading session ends so you can confirm which book.
- **Installed apps (`QUERY_ALL_PACKAGES`)** — to detect which supported reader apps are actually installed on your phone, so onboarding and settings only list apps you have.
- **Camera** — only when you choose to capture a bookmark photo for a manual ("hardcopy") reading session. Photos stay on your device in the app's private storage.

This data is **read locally and stays locally**. It is not transmitted, uploaded, or shared.

## What data Booklog stores

All stored in a SQLite database inside the app's private storage on your phone:

- The list of reader apps you have enabled
- Books you've added (title, author, optional cover URL)
- Reading sessions (start/end timestamps, duration, optional notes, optional bookmark photo path)
- Your daily reading goal and reminder hour preference

You can delete it all by uninstalling the app, or wiping app data via Android Settings → Apps → Booklog → Storage → Clear data.

## When Booklog talks to the internet

Booklog has the `INTERNET` permission and uses it for one purpose only:

- **Searching for a book to add to your library.** Your search query (e.g., "Project Hail Mary") is sent to:
  - Google Books API (`googleapis.com/books`)
  - OpenLibrary API (`openlibrary.org/search`) as a fallback if Google returns nothing
  - Cover images are then fetched from those services' image URLs

These requests are subject to the privacy policies of Google and OpenLibrary respectively. Booklog does not send any device identifiers, account info, or your reading data to these services — only the search text you type.

That is the only network activity in the app.

## What Booklog does NOT do

- ❌ Track your location
- ❌ Read your contacts, calendar, photos (other than the bookmark photos you explicitly take in the app)
- ❌ Use analytics services (no Firebase Analytics, no Google Analytics, no Mixpanel, etc.)
- ❌ Show ads
- ❌ Share data with third parties
- ❌ Sell data — there is no data leaving your device to sell
- ❌ Require an account or login
- ❌ Sync between devices (every device you install Booklog on starts with empty data)

## Children's privacy

Booklog is not directed at children under 13. It does not knowingly collect any data from anyone of any age, since it stores everything locally on the user's device.

## Changes to this policy

If we change the policy (e.g., add a new external API call), we'll update this page. The "Last updated" date at the top will change. For any change that introduces new data collection, we'll also note it in the app's release notes.

## Contact

Questions or concerns about this policy? Email **ecjywork@gmail.com**.

## Open source

Booklog's source code is available at [github.com/ecjy/HarvestBook](https://github.com/ecjy/HarvestBook). You can audit exactly what data the app reads, stores, and transmits.
