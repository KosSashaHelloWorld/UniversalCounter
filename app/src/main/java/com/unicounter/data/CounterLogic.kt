package com.unicounter.data

object CounterLogic {
    fun boundedValue(counter: Counter, requestedValue: Double): Double {
        val lowerBounded = requestedValue.coerceAtLeast(counter.minimum)
        return counter.maximum?.let { lowerBounded.coerceAtMost(it) } ?: lowerBounded
    }

    fun resetValue(counter: Counter): Double {
        val requested = when (enumValueOr(counter.resetTarget, ResetTarget.INITIAL)) {
            ResetTarget.INITIAL -> counter.initialValue
            ResetTarget.MINIMUM -> counter.minimum
            ResetTarget.MAXIMUM -> counter.maximum ?: counter.initialValue
            ResetTarget.CUSTOM -> counter.customResetValue
        }
        return boundedValue(counter, requested)
    }

    fun matches(condition: FormatCondition, value: Double): Boolean {
        return when (enumValueOr(condition.comparison, Comparison.EQUAL)) {
            Comparison.GREATER -> value > condition.threshold
            Comparison.GREATER_OR_EQUAL -> value >= condition.threshold
            Comparison.LESS -> value < condition.threshold
            Comparison.LESS_OR_EQUAL -> value <= condition.threshold
            Comparison.EQUAL -> value == condition.threshold
        }
    }

    fun activeColor(counter: Counter): Long? = counter.conditions
        .lastOrNull { matches(it, counter.value) }
        ?.color

    fun triggeredSounds(counter: Counter, newValue: Double): List<SoundEffect> =
        counter.conditions
            .filter { !matches(it, counter.value) && matches(it, newValue) }
            .map { enumValueOr(it.sound, SoundEffect.NONE) }
            .filter { it != SoundEffect.NONE }
            .distinct()

    inline fun <reified T : Enum<T>> enumValueOr(name: String, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: fallback
}
