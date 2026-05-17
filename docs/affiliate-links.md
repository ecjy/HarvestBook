# Affiliate Links — Where-to-Buy

Future feature: BookDetail gets a "Find this book" button that opens a chooser of book retailers. Each link carries an affiliate tag so any purchase generates commission.

## Prerequisites (Eddie does, before building)

### 1. Amazon Associates (Singapore)

- Sign up: https://affiliate-program.amazon.com/ — pick Singapore as country/payment region
- Submit account application: name, address, payment method, plan to describe how you'll drive traffic
- Approval: 24-48h; account must drive 3 qualifying sales within 180 days or it lapses
- After approval, grab the **Associate Tag** from "Account Settings → Manage Your Tracking IDs" — looks like `harvestbook-22` (`-22` is the SG suffix; US is `-20`)

URL template once you have the tag:
```
https://www.amazon.sg/dp/{ASIN}?tag={tag}      # direct product (best UX, needs ASIN)
https://www.amazon.sg/s?k={query}&tag={tag}    # search fallback (works with title+author)
```

ASIN vs ISBN gotcha: Amazon uses its own ASIN identifier. Google Books only returns ISBN. Two options:
- Stick to search URLs (`?k=isbn+kindle`) — works but lands on results page not product page
- Use Amazon Product Advertising API (PAAPI) to convert ISBN → ASIN (free with Associates, but PAAPI access requires you to drive 3 sales first — chicken-and-egg)

V1 recommendation: search URLs. Switch to ASIN later when PAAPI unlocks.

### 2. Kobo (via Rakuten Advertising)

- Sign up: https://rakutenadvertising.com → apply to be a publisher
- Search for "Kobo" merchant inside the dashboard once approved → request to join their program
- Approval: 1-2 weeks; gets stricter as your traffic is unknown
- Get a deep link via Rakuten's link builder, e.g.:
  ```
  https://click.linksynergy.com/deeplink?id={your_id}&mid={kobo_merchant_id}&murl=https%3A%2F%2Fwww.kobo.com%2Fsearch%3Fquery%3D{title}
  ```

Simpler interim: link to `https://www.kobo.com/sg/en/search?query={title}` (no commission yet, but functional).

### 3. Apple Books (via Performance Partners)

- Sign up: https://performance-partners.apple.com/ — Apple's affiliate program
- Approval is the strictest of the three; new applications are sometimes rejected without explanation
- Once in, URLs look like:
  ```
  https://books.apple.com/sg/search?term={title}&at={your_at_tag}&ct={campaign_tag}
  ```

Without an `at` tag, the URL still works but earns nothing.

## Schema change needed

Add to `BookEntity`:
- `isbn13: String?` — captured during Google Books search
- `asin: String?` — captured later when PAAPI is available (or scraped from Amazon URLs the user manually pastes)

Migration: `MIGRATION_4_5` adds these two columns.

## Implementation sketch

### Config

Single source of truth in `BuildConfig` or `local.properties`:

```kotlin
// build.gradle.kts (:app)
buildConfigField("String", "AMAZON_TAG", "\"harvestbook-22\"")
buildConfigField("String", "RAKUTEN_ID", "\"...\"")
buildConfigField("String", "APPLE_AT", "\"...\"")
```

Read at runtime: `BuildConfig.AMAZON_TAG`. Empty string = no affiliation, link still works.

### URL builders

New file `app/src/main/java/com/example/harvestbook/affiliate/AffiliateLinks.kt`:

```kotlin
object AffiliateLinks {
    fun amazonSg(book: Book): String {
        val q = (book.isbn13 ?: "${book.title} ${book.author ?: ""}").trim()
        val encoded = URLEncoder.encode(q, "UTF-8")
        val tag = BuildConfig.AMAZON_TAG
        val tagSuffix = if (tag.isNotBlank()) "&tag=$tag" else ""
        return "https://www.amazon.sg/s?k=${encoded}+kindle$tagSuffix"
    }

    fun kobo(book: Book): String { /* analogous */ }
    fun appleBooks(book: Book): String { /* analogous */ }
}
```

### UI

BookDetail gets a new section under the "Open in" button:

```
Find this book
┌──────────────────────────────────────┐
│ 🛒 Find on Amazon (Kindle)         → │
│ 🛒 Find on Kobo                     → │
│ 🛒 Find on Apple Books              → │
└──────────────────────────────────────┘
```

Tap → `context.startActivity(Intent(ACTION_VIEW, Uri.parse(url)))`. Opens in browser or each store's app if installed.

### Disclosure (Play Store requirement)

App must disclose affiliate relationships. Add a one-line footer below the "Find this book" section:

> Links above are affiliate links — purchases support HarvestBook at no extra cost to you.

Also update Play Store listing description.

## ISBN capture (small change needed even before affiliates)

Update `GoogleBooksClient.search()` to also pull `industryIdentifiers`:

```kotlin
val identifiers = info.optJSONArray("industryIdentifiers")
val isbn13 = (0 until (identifiers?.length() ?: 0))
    .map { identifiers!!.getJSONObject(it) }
    .firstOrNull { it.optString("type") == "ISBN_13" }
    ?.optString("identifier")
```

Then plumb `isbn13` through `BookSearchResult` → `AddBook` → `BookEntity`. No UI change needed yet — just have the data when the affiliate work begins.

This ISBN capture can ship before the affiliate UI — small win, future-proofs the schema.

## Order of operations

1. Apply for Amazon Associates SG today (approval lag)
2. Meanwhile: ship ISBN capture (no signup needed, low risk)
3. When tag arrives: add `BuildConfig.AMAZON_TAG`, build URL builder + UI, ship
4. Apply for Kobo/Rakuten + Apple Performance Partners (longer approval); add their tags once approved
5. Once driving 3+ sales: switch Amazon to PAAPI for direct ASIN links

## Out of scope

- Tracking which clicks led to purchases (Amazon shows this in Associates dashboard; no in-app analytics needed)
- Price display in the app (PAAPI required)
- Multi-region detection (start SG; add US later by reading device locale)
