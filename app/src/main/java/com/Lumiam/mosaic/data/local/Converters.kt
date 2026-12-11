package com.Lumiam.mosaic.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/** Stores `Map<String, String>` (item extras) as a JSON object in a TEXT column. */
class Converters {
    @TypeConverter
    fun extrasToJson(extras: Map<String, String>): String = Json.encodeToString(extrasSerializer, extras)

    @TypeConverter
    fun jsonToExtras(json: String): Map<String, String> = Json.decodeFromString(extrasSerializer, json)

    private companion object {
        val extrasSerializer = MapSerializer(String.serializer(), String.serializer())
    }
}
