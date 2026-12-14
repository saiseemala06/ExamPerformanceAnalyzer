package s3562935.saiseemala.examperformanceanalyzer


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import s3562935.saiseemala.examperformanceanalyzer.data.StudyGoalEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val GoalInk = Color(0xFF182B49)
private val GoalMuted = Color(0xFF7B8798)
private val GoalBg = Color(0xFFF5F7FB)
private val GoalTeal = Color(0xFF20A78A)
private val GoalPaleTeal = Color(0xFFE4F5F0)

data class GoalDraft(
    val targetPercentage: Int,
    val targetDate: String?,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalSettingScreen(
    currentScore: Int,
    hasExams: Boolean,
    existingGoal: StudyGoalEntity?,
    onBack: () -> Unit,
    onSave: (GoalDraft) -> Unit,
    modifier: Modifier = Modifier,
) {
    var targetPercentage by remember(existingGoal?.id) {
        mutableStateOf((existingGoal?.targetPercentage ?: 80).toFloat())
    }
    var targetDate by remember(existingGoal?.id) {
        mutableStateOf(existingGoal?.targetDate.orEmpty())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = parseGoalDate(targetDate))
    val target = targetPercentage.toInt()
    val progress = if (hasExams) (currentScore.toFloat() / target).coerceIn(0f, 1f) else 0f
    val pointsRemaining = (target - currentScore).coerceAtLeast(0)

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis -> targetDate = formatGoalDate(millis) }
                        showDatePicker = false
                    },
                ) { Text("Select") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = modifier.fillMaxSize().background(GoalBg).verticalScroll(rememberScrollState()).padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoalInk)
            }
            Spacer(Modifier.width(4.dp))
            Column {
                Text("Study goal", color = GoalInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Set a target and track your progress", color = GoalMuted, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(22.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = GoalInk),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("CURRENT PROGRESS", color = Color.White.copy(alpha = .68f), fontSize = 10.sp, letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(if (hasExams) "$currentScore%" else "—", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                    Text("  of  $target% target", Modifier.padding(bottom = 6.dp), color = Color.White.copy(alpha = .78f), fontSize = 13.sp)
                }
                Spacer(Modifier.height(14.dp))
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = Color(0xFF55D6B5),
                    trackColor = Color.White.copy(alpha = .16f),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    when {
                        !hasExams -> "Log your first exam to start tracking this goal."
                        pointsRemaining == 0 -> "Goal reached — great work!"
                        else -> "$pointsRemaining percentage points to your goal"
                    },
                    color = Color.White.copy(alpha = .82f),
                    fontSize = 12.sp,
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("TARGET PERCENTAGE", color = GoalMuted, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Your goal", Modifier.weight(1f), color = GoalInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Surface(color = GoalPaleTeal, shape = RoundedCornerShape(12.dp)) {
                        Text("$target%", Modifier.padding(horizontal = 14.dp, vertical = 7.dp), color = GoalTeal, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Slider(
                    value = targetPercentage,
                    onValueChange = { targetPercentage = it },
                    valueRange = 50f..100f,
                    steps = 9,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("50%", color = GoalMuted, fontSize = 10.sp)
                    Text("100%", color = GoalMuted, fontSize = 10.sp)
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("TARGET DATE", color = GoalMuted, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                Text("Optional reminder for your goal", color = GoalMuted, fontSize = 12.sp)
            }
            if (targetDate.isNotBlank()) {
                TextButton(onClick = { targetDate = "" }) { Text("Clear date", color = GoalMuted) }
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(15.dp),
        ) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null)
            Spacer(Modifier.width(9.dp))
            Text(targetDate.ifBlank { "Choose a target date" })
        }

        Spacer(Modifier.height(26.dp))
        Button(
            onClick = { onSave(GoalDraft(targetPercentage = target, targetDate = targetDate.ifBlank { null })) },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(if (existingGoal == null) "Save goal" else "Update goal", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(20.dp))
    }
}

private fun formatGoalDate(millis: Long): String = SimpleDateFormat("dd/MM/yyyy", Locale.UK).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}.format(Date(millis))

private fun parseGoalDate(value: String): Long? = runCatching {
    SimpleDateFormat("dd/MM/yyyy", Locale.UK).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }.parse(value)?.time
}.getOrNull()
