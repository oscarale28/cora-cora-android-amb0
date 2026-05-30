package ufg.amb0.cora_cora_android.data

enum class RecurrenceInterval {
    NONE,
    WEEKLY,
    BIWEEKLY,
    MONTHLY,
    YEARLY;

    companion object {
        fun fromDb(value: String?): RecurrenceInterval = entries.find {
            it.name.equals(value, ignoreCase = true)
        } ?: NONE
    }
}
