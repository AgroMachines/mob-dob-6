package com.example.data

enum class AppEnvironment(
    val keyName: String,
    val displayName: String,
    val badgeTag: String,
    val description: String,
    val defaultBaseUrl: String,
    val isDummyDataAllowed: Boolean
) {
    TEST(
        keyName = "TEST",
        displayName = "Test Environment",
        badgeTag = "TEST (Dummy Data)",
        description = "Uses offline mock and dummy test data for sandbox testing.",
        defaultBaseUrl = "http://localhost:9002",
        isDummyDataAllowed = true
    ),
    DEV(
        keyName = "DEV",
        displayName = "Dev Environment",
        badgeTag = "DEV (Real API - Active)",
        description = "Connected to real dev backend API. Fetches real data with no dummy fallbacks.",
        defaultBaseUrl = "https://ais-dev-r3x2koblzyhm7kkat632bl-262940471834.asia-southeast1.run.app",
        isDummyDataAllowed = false
    ),
    PROD(
        keyName = "PROD",
        displayName = "Production Environment",
        badgeTag = "PROD (Live Cluster)",
        description = "Connected to production live API server.",
        defaultBaseUrl = "https://ais-pre-r3x2koblzyhm7kkat632bl-262940471834.asia-southeast1.run.app",
        isDummyDataAllowed = false
    );

    companion object {
        fun fromKey(key: String?): AppEnvironment {
            return values().firstOrNull { it.keyName.equals(key, ignoreCase = true) } ?: DEV
        }
    }
}
