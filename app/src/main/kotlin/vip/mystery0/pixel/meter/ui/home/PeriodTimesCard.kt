package com.kakao.taxi.ui.home

import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kakao.taxi.brief.DayPeriod
import com.kakao.taxi.brief.PeriodBoundaries
import com.kakao.taxi.brief.formatMinuteOfDay
import com.kakao.taxi.brief.tr

private fun label(period: DayPeriod): String = when (period) {
    DayPeriod.MORNING -> tr("เช้า", "Morning")
    DayPeriod.AFTERNOON -> tr("บ่าย", "Afternoon")
    DayPeriod.EVENING -> tr("เย็น", "Evening")
    DayPeriod.NIGHT -> tr("ดึก", "Night")
}

/**
 * Like Samsung's own Now Brief, each look starts at a time the person sets — not a fixed hour.
 * A change here applies the moment it's picked, without needing to reopen the app.
 */
@Composable
fun PeriodTimesCard(isLight: Boolean) {
    val context = LocalContext.current
    var version by remember { mutableIntStateOf(0) }
    SectionCaption(tr("ตั้งเวลาเริ่มของแต่ละช่วง", "Set when each look starts"))
    Spacer(Modifier.height(8.dp))
    GlassCard(isLight) {
        Text(
            tr("ปรับได้เหมือนของ Samsung เวลาไหนที่คุณตั้ง หน้าตาของแอปก็จะยึดตามนั้น",
                "Adjust it like Samsung does — whatever time you set, the app's look follows it"),
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(10.dp))
        DayPeriod.entries.forEach { period ->
            key(period, version) {
                val minute = PeriodBoundaries.startOf(period)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(label(period), Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text(
                        formatMinuteOfDay(minute),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(androidx.compose.ui.graphics.Color.Gray.copy(alpha = 0.18f))
                            .clickable {
                                TimePickerDialog(
                                    context,
                                    { _, hour, min ->
                                        PeriodBoundaries.setStart(context, period, hour * 60 + min)
                                        version++
                                    },
                                    minute / 60, minute % 60, true,
                                ).show()
                            }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}
