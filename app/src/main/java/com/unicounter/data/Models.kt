package com.unicounter.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val color: Long = 0xFF8B80F9,
    val defaultIcon: String = CounterIcon.SPARK.name,
    val createdAt: Long = System.currentTimeMillis(),
)

data class ProjectSummary(
    @Embedded val project: Project,
    val counterCount: Int,
)

@Entity(
    tableName = "counters",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("projectId")],
)
data class Counter(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val value: Double = 0.0,
    val initialValue: Double = 0.0,
    val minimum: Double = 0.0,
    val maximum: Double? = null,
    val icon: String? = null,
    val font: String = CounterFont.SANS.name,
    val resetEnabled: Boolean = false,
    val resetTarget: String = ResetTarget.INITIAL.name,
    val customResetValue: Double = 0.0,
    val steps: List<StepButton> = emptyList(),
    val conditions: List<FormatCondition> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class StepButton(
    val id: String = UUID.randomUUID().toString(),
    val label: String = "",
    val amount: Double,
    val icon: String = CounterIcon.PLUS.name,
)

@Serializable
data class FormatCondition(
    val id: String = UUID.randomUUID().toString(),
    val comparison: String = Comparison.EQUAL.name,
    val threshold: Double,
    val color: Long? = null,
    val sound: String = SoundEffect.NONE.name,
)

enum class CounterIcon {
    SPARK, STAR, HEART, BOLT, LEAF, DROP, TROPHY, MOON,
    PLUS, MINUS, RESET, ROCKET, FITNESS, COFFEE, PAW, CHECK,
}

enum class CounterFont { SANS, SERIF, MONO, CURSIVE }
enum class ResetTarget { INITIAL, MINIMUM, MAXIMUM, CUSTOM }
enum class Comparison { GREATER, GREATER_OR_EQUAL, LESS, LESS_OR_EQUAL, EQUAL }
enum class SoundEffect { NONE, CHIME, POP, SUCCESS }
