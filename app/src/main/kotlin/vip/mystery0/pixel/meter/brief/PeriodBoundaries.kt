package com.kakao.taxi.brief

import android.content.Context

/**
 * When each part of the day starts, as minutes after local midnight. Samsung's own Now Brief
 * ties this to wake-up/bedtime rather than fixed hours, so we let the person set it the same
 * way: each slot's start time, adjustable in the app instead of hard-coded.
 */
fun formatMinuteOfDay(minuteOfDay: Int): String =
    "%02d:%02d".format(java.util.Locale.US, minuteOfDay / 60, minuteOfDay % 60)

object PeriodBoundaries {
    @Volatile private var morning = 6 * 60
    @Volatile private var afternoon = 12 * 60
    @Volatile private var evening = 18 * 60
    @Volatile private var night = 21 * 60

    private const val FILE = "brief_prefs"
    private const val KEY_MORNING = "period_start_morning"
    private const val KEY_AFTERNOON = "period_start_afternoon"
    private const val KEY_EVENING = "period_start_evening"
    private const val KEY_NIGHT = "period_start_night"

    fun load(context: Context) {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        morning = prefs.getInt(KEY_MORNING, morning)
        afternoon = prefs.getInt(KEY_AFTERNOON, afternoon)
        evening = prefs.getInt(KEY_EVENING, evening)
        night = prefs.getInt(KEY_NIGHT, night)
    }

    fun startOf(period: DayPeriod): Int = when (period) {
        DayPeriod.MORNING -> morning
        DayPeriod.AFTERNOON -> afternoon
        DayPeriod.EVENING -> evening
        DayPeriod.NIGHT -> night
    }

    fun setStart(context: Context, period: DayPeriod, minuteOfDay: Int) {
        when (period) {
            DayPeriod.MORNING -> morning = minuteOfDay
            DayPeriod.AFTERNOON -> afternoon = minuteOfDay
            DayPeriod.EVENING -> evening = minuteOfDay
            DayPeriod.NIGHT -> night = minuteOfDay
        }
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putInt(
                when (period) {
                    DayPeriod.MORNING -> KEY_MORNING
                    DayPeriod.AFTERNOON -> KEY_AFTERNOON
                    DayPeriod.EVENING -> KEY_EVENING
                    DayPeriod.NIGHT -> KEY_NIGHT
                },
                minuteOfDay,
            ).apply()
    }

    /** The four slots in clock order, each with the minute it starts at. */
    fun ordered(): List<Pair<DayPeriod, Int>> =
        DayPeriod.entries.map { it to startOf(it) }.sortedBy { it.second }
}
