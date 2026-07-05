package studio.credson.syntaxdex.domain.model

data class World(
    val id: String,
    val displayName: String,
    val emoji: String,
    val theme: String
)

object Worlds {
    val all = listOf(
        World("netzone", "NetZone", "🌐", "Réseaux & Protocoles"),
        World("aisector", "AI Sector", "🤖", "IA, ML & Big Data"),
        World("devcore", "DevCore", "💻", "Développement & POO"),
        World("cloudvault", "CloudVault", "☁️", "Cloud & DevOps")
    )
}
