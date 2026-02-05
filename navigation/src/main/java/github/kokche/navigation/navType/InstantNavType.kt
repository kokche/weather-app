package github.kokche.navigation.navType

import android.net.Uri
import android.os.Bundle
import androidx.navigation.NavType
import kotlinx.serialization.json.Json
import kotlin.reflect.KType
import kotlin.reflect.typeOf
import kotlin.time.Instant

val InstantNavType: Pair<KType, NavType<Instant?>> =
    typeOf<Instant?>() to object : NavType<Instant?>(isNullableAllowed = true) {
        override fun put(bundle: Bundle, key: String, value: Instant?) {
            value?.toEpochMilliseconds()?.let { bundle.putLong(key, it) }
        }

        override fun get(bundle: Bundle, key: String): Instant? {
            return bundle.getLong(key)?.let {
                Instant.fromEpochMilliseconds(it)
            }
        }

        override fun serializeAsValue(value: Instant?): String {
            // Serialized values must always be Uri encoded
            return Uri.encode(Json.encodeToString(value))
        }

        override fun parseValue(value: String): Instant? {
            // Navigation takes care of decoding the string
            // before passing it to parseValue()
            return Json.decodeFromString<Instant?>(Uri.decode(value))
        }
    }
