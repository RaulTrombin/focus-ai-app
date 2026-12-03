package com.novaera.focusia.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaera.focusia.R
import com.novaera.focusia.ui.components.focusCard
import com.novaera.focusia.ui.theme.AppBackground
import com.novaera.focusia.ui.theme.CardDivider
import com.novaera.focusia.ui.theme.CheckboxBorder
import com.novaera.focusia.ui.theme.ChipPurpleBackground
import com.novaera.focusia.ui.theme.ChipPurpleText
import com.novaera.focusia.ui.theme.ChipTealBackground
import com.novaera.focusia.ui.theme.ChipTealText
import com.novaera.focusia.ui.theme.FocusIATheme
import com.novaera.focusia.ui.theme.FocusPurple
import com.novaera.focusia.ui.theme.FocusPurpleLight
import com.novaera.focusia.ui.theme.TextMuted

enum class TimeTone { Purple, Teal }

enum class TaskMarker { Priority, Flag, Calendar }

data class Task(
    val id: Int,
    val title: String,
    val time: String? = null,
    val timeTone: TimeTone = TimeTone.Purple,
    val marker: TaskMarker = TaskMarker.Flag,
    val done: Boolean = false,
)

val sampleTasks = listOf(
    Task(1, "Reunião de alinhamento", "10:00", TimeTone.Purple, TaskMarker.Priority, done = true),
    Task(2, "Relatório de desempenho", "13:30", TimeTone.Teal, TaskMarker.Flag),
    Task(3, "Responder e-mails importantes", marker = TaskMarker.Calendar, done = true),
    Task(4, "Planejamento da próxima semana", "16:00", TimeTone.Purple, TaskMarker.Flag),
)

@Composable
fun TodayTasks(
    tasks: List<Task>,
    onToggle: (Task) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TodayTasksHeader(onSeeAll = onSeeAll)

        Column(
            modifier = Modifier
                .focusCard()
        ) {
            tasks.forEachIndexed { index, task ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 1.dp,
                        color = CardDivider
                    )
                }
                TaskRow(task = task, onToggle = { onToggle(task) })
            }
        }
    }
}

@Composable
private fun TodayTasksHeader(onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Tarefas de hoje",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onSeeAll)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ver todas",
                color = FocusPurpleLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = FocusPurpleLight,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun TaskRow(task: Task, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = task.done, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TaskCheckbox(checked = task.done)
        Spacer(Modifier.width(16.dp))

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = task.title,
                color = if (task.done) Color.White.copy(alpha = 0.85f) else Color.White,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (task.done) TextDecoration.LineThrough else null,
                modifier = Modifier.weight(1f, fill = false)
            )
            task.time?.let {
                Spacer(Modifier.width(10.dp))
                TimeChip(time = it, tone = task.timeTone)
            }
        }

        Spacer(Modifier.width(12.dp))
        TaskMarkerIcon(marker = task.marker)
    }
}

@Composable
private fun TaskCheckbox(checked: Boolean) {
    val shape = CircleShape
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(shape)
            .then(
                if (checked) Modifier.background(FocusPurple)
                else Modifier.border(2.dp, CheckboxBorder, shape)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = AppBackground,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun TimeChip(time: String, tone: TimeTone) {
    val (bg, fg) = when (tone) {
        TimeTone.Purple -> ChipPurpleBackground to ChipPurpleText
        TimeTone.Teal -> ChipTealBackground to ChipTealText
    }
    Text(
        text = time,
        color = fg,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
private fun TaskMarkerIcon(marker: TaskMarker) {
    val (icon, tint, description) = when (marker) {
        TaskMarker.Priority -> Triple(R.drawable.ic_flag_filled, FocusPurpleLight, "Prioritária")
        TaskMarker.Flag -> Triple(R.drawable.ic_flag_outlined, TextMuted, null)
        TaskMarker.Calendar -> Triple(R.drawable.ic_calendar, TextMuted, null)
    }
    Icon(
        painter = painterResource(icon),
        contentDescription = description,
        tint = tint,
        modifier = Modifier.size(24.dp)
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E15, widthDp = 400)
@Composable
private fun TodayTasksPreview() {
    FocusIATheme {
        val tasks = remember { mutableStateListOf(*sampleTasks.toTypedArray()) }
        TodayTasks(
            tasks = tasks,
            onToggle = { t ->
                val i = tasks.indexOfFirst { it.id == t.id }
                tasks[i] = t.copy(done = !t.done)
            },
            onSeeAll = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
