package com.unicounter.data

import androidx.room.TypeConverter
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun stepsToJson(steps: List<StepButton>): String =
        json.encodeToString(ListSerializer(StepButton.serializer()), steps)

    @TypeConverter
    fun stepsFromJson(value: String): List<StepButton> =
        json.decodeFromString(ListSerializer(StepButton.serializer()), value)

    @TypeConverter
    fun conditionsToJson(conditions: List<FormatCondition>): String =
        json.encodeToString(ListSerializer(FormatCondition.serializer()), conditions)

    @TypeConverter
    fun conditionsFromJson(value: String): List<FormatCondition> =
        json.decodeFromString(ListSerializer(FormatCondition.serializer()), value)
}
