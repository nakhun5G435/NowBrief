package com.kakao.taxi.brief

/** The four parts of the day that drive the greeting, the background gradient and the music pick. */
enum class DayPeriod(private val th: String, private val en: String) {
    MORNING("อรุณสวัสดิ์", "Good morning"),
    AFTERNOON("สวัสดีตอนบ่าย", "Good afternoon"),
    EVENING("สวัสดีตอนเย็น", "Good evening"),
    NIGHT("ราตรีสวัสดิ์", "Good night");

    val greeting: String get() = tr(th, en)


    companion object {
        /** Which slot holds [minuteOfDay], using each slot's start time from [PeriodBoundaries]. */
        fun fromMinuteOfDay(minuteOfDay: Int): DayPeriod {
            val slots = PeriodBoundaries.ordered()
            // The slot in effect is the last one whose start has passed, wrapping past midnight.
            return slots.lastOrNull { it.second <= minuteOfDay }?.first ?: slots.last().first
        }

        /** @param hour hour of day, 0..23 */
        fun fromHour(hour: Int): DayPeriod = fromMinuteOfDay(hour * 60)

        fun now(): DayPeriod = fromMinuteOfDay(java.time.LocalTime.now(BANGKOK).toSecondOfDay() / 60)
    }
}

/** Short weather line for the Now Bar, e.g. "31°C • Clear". */
fun conciseWeather(temperature: Double, condition: String): String {
    val shortCondition = if (condition == "Clear Sky") "Clear" else condition
    return "${Math.round(temperature)}°C • $shortCondition"
}
