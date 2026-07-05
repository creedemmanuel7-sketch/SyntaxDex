package studio.credson.syntaxdex.domain.model

data class Badge(
    val id: String,
    val emoji: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean = false
)

object BadgeDefinitions {
    val all = listOf(
        Badge("first_capture", "🎯", "Premier Pas",
            "Capture ta première créature"),
        Badge("streak_3", "🔥", "En Feu",
            "Maintiens un streak de 3 jours"),
        Badge("streak_7", "⚡", "Invaincu",
            "Maintiens un streak de 7 jours"),
        Badge("common_master", "📘", "Maître Common",
            "Capture toutes les créatures Common"),
        Badge("first_rare", "💎", "Chasseur Rare",
            "Capture ta première créature Rare"),
        Badge("first_epic", "🔮", "Épique",
            "Capture ta première créature Epic"),
        Badge("first_legendary", "👑", "Légendaire",
            "Capture ta première créature Legendary"),
        Badge("netzone_complete", "🌐", "NetRunner",
            "Complète le monde NetZone à 100%"),
        Badge("aisector_complete", "🤖", "AI Pioneer",
            "Complète le monde AI Sector à 100%"),
        Badge("devcore_complete", "💻", "Code Wizard",
            "Complète le monde DevCore à 100%"),
        Badge("cloudvault_complete", "☁️", "Cloud Master",
            "Complète le monde CloudVault à 100%"),
        Badge("level_5", "🚀", "En Orbite",
            "Atteins le niveau global 5"),
        Badge("xp_500", "💫", "XP Collector",
            "Accumule 500 XP totaux")
    )
}
