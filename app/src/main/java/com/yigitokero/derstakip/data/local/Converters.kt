package com.yigitokero.derstakip.data.local

import androidx.room.TypeConverter
import com.yigitokero.derstakip.domain.model.Difficulty
import com.yigitokero.derstakip.domain.model.EnergyLevel
import com.yigitokero.derstakip.domain.model.Importance
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun fromDifficulty(value: Difficulty): String = value.name

    @TypeConverter
    fun toDifficulty(value: String): Difficulty =
        Difficulty.entries.firstOrNull { it.name == value } ?: Difficulty.MEDIUM

    @TypeConverter
    fun fromImportance(value: Importance): String = value.name

    @TypeConverter
    fun toImportance(value: String): Importance =
        Importance.entries.firstOrNull { it.name == value } ?: Importance.MEDIUM

    @TypeConverter
    fun fromEnergy(value: EnergyLevel): String = value.name

    @TypeConverter
    fun toEnergy(value: String): EnergyLevel =
        EnergyLevel.entries.firstOrNull { it.name == value } ?: EnergyLevel.MEDIUM

    @TypeConverter
    fun fromLongList(value: List<Long>): String = value.joinToString(",")

    @TypeConverter
    fun toLongList(value: String): List<Long> =
        value.split(",").mapNotNull { it.trim().toLongOrNull() }
}
