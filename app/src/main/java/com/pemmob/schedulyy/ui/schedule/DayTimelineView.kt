package com.pemmob.schedulyy.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pemmob.schedulyy.R
import com.pemmob.schedulyy.domain.model.ClassSessionUiModel
import com.pemmob.schedulyy.ui.components.CalendarBuddyMascot
import com.pemmob.schedulyy.ui.components.CalendarBuddyMood
import com.pemmob.schedulyy.ui.theme.NunitoSans
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import java.time.LocalDate
import java.time.LocalTime

// Tampilan Timeline Harian (Day View) untuk jadwal perkuliahan.
// Menggunakan kalkulasi matematika posisi Y berdasarkan jam mulai dan durasi (skala 68dp per jam),
// indikator garis penanda waktu sekarang secara real-time, serta penanganan konflik tumpang-tindih
// multi-kolom horizontal (conflictIndex & totalConflicts).

// Jam awal timeline (07:00 pagi)
private const val START_HOUR = 7
// Jam akhir timeline (22:00 malam)
private const val END_HOUR = 22
// Skala tinggi kanvas per 1 jam (68dp per 60 menit)
private val HOUR_HEIGHT = 68.dp

@Composable
fun DayTimelineView(
    sessions: List<ClassSessionUiModel>,
    selectedDate: LocalDate,
    onSessionClick: (ClassSessionUiModel) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inkColor = SchedulyyTheme.extendedColors.ink
    val cobalt = SchedulyyTheme.extendedColors.tintCobalt
    val isToday = selectedDate == LocalDate.now()
    val now = LocalTime.now()

    if (sessions.isEmpty()) {
        val ext = SchedulyyTheme.extendedColors
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 112.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CalendarBuddyMascot(
                    mood = CalendarBuddyMood.SANTAI,
                    size = 76.dp,
                    capColor = ext.slateBlue,
                    showBlush = true
                )

                Text(
                    text = stringResource(R.string.schedule_today_empty_title),
                    fontFamily = NunitoSans,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ext.ink,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(R.string.schedule_today_empty_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ext.slateBlueDeep)
                        .clickable { onAddClick() }
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.schedule_empty_action_add),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
        return
    }

    val scrollState = rememberScrollState()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(top = 8.dp, bottom = 128.dp)
    ) {
        // Hitung total tinggi kanvas berdasarkan total jam rentang (07:00 - 22:00)
        val totalHeight = (END_HOUR - START_HOUR + 1) * HOUR_HEIGHT.value
        val timeLabelWidth = 52.dp
        val availableCardWidth = maxWidth - timeLabelWidth - 16.dp

        Box(modifier = Modifier.fillMaxWidth().height(totalHeight.dp)) {
            // A. Garis horizontal pemisah jam dan label teks waktu di sisi kiri (07:00, 08:00, ...)
            Column(modifier = Modifier.fillMaxSize()) {
                for (hour in START_HOUR..END_HOUR) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(HOUR_HEIGHT),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = String.format("%02d:00", hour),
                            fontFamily = NunitoSans,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SchedulyyTheme.extendedColors.textSecondary,
                            modifier = Modifier.width(timeLabelWidth)
                        )
                        HorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            thickness = 1.dp,
                            color = inkColor.copy(alpha = 0.08f)
                        )
                    }
                }
            }

            // B. Indikator Garis Waktu Sekarang (Now Indicator)
            // Hanya dirender jika tanggal yang dipilih adalah hari ini dan jam saat ini berada di antara 07:00 - 22:00
            if (isToday && now.hour in START_HOUR until END_HOUR) {
                val currentMinutes = (now.hour - START_HOUR) * 60 + now.minute
                val lineOffsetY = (currentMinutes / 60f) * HOUR_HEIGHT.value + 6f

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = lineOffsetY.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .offset(x = (timeLabelWidth.value - 6).dp)
                            .background(cobalt, CircleShape)
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (timeLabelWidth.value).dp),
                        thickness = 2.dp,
                        color = cobalt
                    )
                }
            }

            // C. Render Blok Kartu Sesi Kelas Perkuliahan (Absolute Positioning via Offset)
            sessions.forEach { session ->
                // 1) Hitung posisi vertikal (Y Offset) berdasarkan waktu mulai relatif terhadap START_HOUR
                val startMinutes = (session.startTime.hour - START_HOUR) * 60 + session.startTime.minute
                val endMinutes = (session.endTime.hour - START_HOUR) * 60 + session.endTime.minute
                val durationMinutes = (endMinutes - startMinutes).coerceAtLeast(30) // Minimal 30 menit agar card terbaca

                val blockOffsetY = (startMinutes / 60f) * HOUR_HEIGHT.value
                val blockHeight = (durationMinutes / 60f) * HOUR_HEIGHT.value

                // 2) Hitung posisi horizontal (X Offset) jika terjadi konflik tumpang-tindih (Overlapping Conflict)
                val totalCols = session.totalConflicts
                val colIdx = session.conflictIndex
                val colGap = 4.dp
                val colWidth = if (totalCols > 1) {
                    (availableCardWidth - (colGap * (totalCols - 1))) / totalCols
                } else {
                    availableCardWidth
                }
                val blockOffsetX = timeLabelWidth + 8.dp + ((colWidth + colGap) * colIdx)

                // 3) Tempatkan kartu pada koordinat (X, Y) yang telah dihitung
                Box(
                    modifier = Modifier
                        .width(colWidth)
                        .height(blockHeight.dp)
                        .offset(x = blockOffsetX, y = blockOffsetY.dp)
                        .padding(bottom = 4.dp)
                ) {
                    ScheduleSessionCard(
                        session = session,
                        onClick = { onSessionClick(session) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
