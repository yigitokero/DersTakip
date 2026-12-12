package com.yigitokero.derstakip.domain.model

enum class Difficulty(val label: String) {
    EASY("Kolay"),
    MEDIUM("Orta"),
    HARD("Zor"),
}

enum class Importance(val label: String) {
    LOW("Düşük"),
    MEDIUM("Orta"),
    HIGH("Yüksek"),
}

enum class EnergyLevel(val label: String) {
    LOW("Düşük"),
    MEDIUM("Orta"),
    HIGH("Yüksek"),
}

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Açık"),
    DARK("Koyu");

    companion object {
        fun fromKey(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

enum class TaskSort(val label: String) {
    DUE_DATE("Son tarih"),
    IMPORTANCE("Önem"),
}

enum class TaskStatusFilter(val label: String) {
    OPEN("Açık"),
    COMPLETED("Tamamlanan"),
    ALL("Tümü"),
}
