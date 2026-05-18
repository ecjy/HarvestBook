package com.example.harvestbook.nav

object Routes {
    const val ONBOARDING_GRAPH = "onboarding"
    const val ONBOARDING_WELCOME = "onboarding/welcome"
    const val ONBOARDING_USAGE = "onboarding/usage"
    const val ONBOARDING_NOTIFICATIONS = "onboarding/notifications"
    const val ONBOARDING_APPS = "onboarding/apps"

    const val TODAY = "today"
    const val LIBRARY = "library"
    const val STATS = "stats"
    const val SETTINGS = "settings"

    const val BOOK_DETAIL = "book/{bookId}"
    fun bookDetail(bookId: Long) = "book/$bookId"

    const val ATTRIBUTION = "attribution/{sessionId}"
    fun attribution(sessionId: Long) = "attribution/$sessionId"
}
