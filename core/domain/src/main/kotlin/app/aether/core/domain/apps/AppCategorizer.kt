package app.aether.core.domain.apps

import app.aether.core.model.AppEntry

/**
 * Deterministic, offline-only app categorizer for optional categorized App Drawer sections.
 * Zero network calls, zero extra permissions, and 100% JVM-testable.
 */
object AppCategorizer {

    val CATEGORY_ORDER: List<String> = listOf(
        "Communication",
        "Social",
        "Media & Audio",
        "Productivity",
        "Browsers & Web",
        "Finance & Shopping",
        "Tools & System",
        "Games",
        "Other",
    )

    private val communicationKeys = listOf(
        "phone", "dialer", "telecom", "mms", "sms", "messages", "messaging", "mail", "gmail",
        "outlook", "proton", "whatsapp", "telegram", "signal", "slack", "teams", "discord",
        "zoom", "meet", "skype", "viber", "line", "wechat", "contacts", "call",
    )

    private val socialKeys = listOf(
        "instagram", "facebook", "reddit", "twitter", "threads", "linkedin", "snapchat",
        "pinterest", "mastodon", "bluesky", "tumblr", "tiktok", "katana", "orca",
    )

    private val mediaKeys = listOf(
        "youtube", "music", "spotify", "netflix", "primevideo", "disney", "video", "player",
        "photo", "gallery", "camera", "podcast", "radio", "vlc", "twitch", "audible",
        "soundcloud", "plex", "media", "recorder", "shazam",
    )

    private val browserKeys = listOf(
        "chrome", "firefox", "brave", "opera", "safari", "browser", "duckduckgo",
        "vivaldi", "kiwi", "edge", "fenix", "tor", "webview",
    )

    private val productivityKeys = listOf(
        "notes", "note", "keep", "notion", "obsidian", "docs", "sheets", "slides",
        "calendar", "drive", "dropbox", "onedrive", "office", "word", "excel", "pdf",
        "tasks", "todo", "evernote", "files", "filemanager", "reader", "kindle", "trello",
    )

    private val financeShoppingKeys = listOf(
        "bank", "pay", "wallet", "paypal", "venmo", "cashapp", "gpay", "upi", "paytm",
        "phonepe", "amazon", "ebay", "shop", "store", "vending", "flipkart", "uber",
        "lyft", "doordash", "swiggy", "zomato", "stripe", "robinhood", "coinbase",
    )

    private val toolsSystemKeys = listOf(
        "settings", "calculator", "calc", "clock", "alarm", "timer", "compass", "terminal",
        "termux", "weather", "maps", "navigation", "translate", "authenticator", "bitwarden",
        "1password", "keepass", "keyboard", "inputmethod", "adb", "magisk", "f-droid",
        "fdroid", "toolbox", "scanner", "flashlight", "vpn", "wireguard", "tailscale",
    )

    private val gameKeys = listOf(
        "play.games", "minecraft", "roblox", "chess", "pubg", "cod", "supercell",
        "mojang", "unity", "unreal", "epicgames", "steam", "game", "puzzle", "solitaire",
        "sudoku", "tetris", "arcade", "clash",
    )

    fun categorize(app: AppEntry): String = categorize(app.packageName, app.displayLabel)

    fun categorize(packageName: String, label: String): String {
        val pkg = packageName.lowercase()
        val name = label.lowercase()

        fun matches(keywords: List<String>): Boolean =
            keywords.any { kw -> pkg.contains(kw) || name.contains(kw) }

        return when {
            matches(browserKeys) -> "Browsers & Web"
            matches(communicationKeys) -> "Communication"
            matches(socialKeys) -> "Social"
            matches(mediaKeys) -> "Media & Audio"
            matches(financeShoppingKeys) -> "Finance & Shopping"
            matches(productivityKeys) -> "Productivity"
            matches(toolsSystemKeys) -> "Tools & System"
            matches(gameKeys) -> "Games"
            else -> "Other"
        }
    }

    fun groupByCategory(apps: List<AppEntry>): List<Pair<String, List<AppEntry>>> {
        val grouped = apps.groupBy { categorize(it) }
        return CATEGORY_ORDER.mapNotNull { category ->
            val items = grouped[category]
            if (items.isNullOrEmpty()) null else category to items
        }
    }
}
