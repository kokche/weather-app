package github.kokche.navigation

import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
sealed class Routes() {
    @Serializable
    object Home : Routes()

    @Serializable
    object Cities : Routes()

    @Serializable
    data class Details(
        val city: String,
        val date: Instant? = null,
    ) : Routes()
}