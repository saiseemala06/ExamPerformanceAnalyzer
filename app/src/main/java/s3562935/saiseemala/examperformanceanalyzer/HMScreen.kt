package s3562935.saiseemala.examperformanceanalyzer



import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import s3562935.saiseemala.examperformanceanalyzer.data.StudyGoalEntity

private val Ink = Color(0xFF182B49)
private val Muted = Color(0xFF7B8798)
private val CanvasBg = Color(0xFFF5F7FB)
private val Teal = Color(0xFF20A78A)
private val PaleTeal = Color(0xFFE4F5F0)

data class ExamSummary(
    val id: String,
    val name: String,
    val date: String,
    val percentage: Int,
    val grade: String,
)

@Composable
fun HomeScreen(
    exams: List<ExamSummary>,
    overallPercentage: Int,
    performancePoints: List<Float>,
    onAddExam: () -> Unit,
    onExamClick: (String) -> Unit,
    goal: StudyGoalEntity? = null,
    onGoalClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().background(CanvasBg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 20.dp, top = 22.dp, end = 20.dp, bottom = 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Column {
                    Text("Good morning,", color = Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(3.dp))
                    Text("Your progress", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricCard(
                        label = "OVERALL SCORE",
                        value = if (exams.isEmpty()) "—" else "$overallPercentage%",
                        note = if (exams.isEmpty()) "Add your first exam" else "Across all exams",
                        icon = Icons.Default.TrendingUp,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        label = "EXAMS LOGGED",
                        value = exams.size.toString(),
                        note = if (exams.size == 1) "Keep it going" else "Your exam history",
                        icon = Icons.Default.MenuBook,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                GoalStatusCard(
                    currentScore = overallPercentage,
                    hasExams = exams.isNotEmpty(),
                    goal = goal,
                    onClick = onGoalClick,
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Performance", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                Text("Your exam scores over time", color = Muted, fontSize = 12.sp)
                            }
                            Surface(color = PaleTeal, shape = RoundedCornerShape(50)) {
                                Text("TREND", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Teal, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        if (performancePoints.size >= 2) {
                            ScoreChart(performancePoints, Modifier.fillMaxWidth().height(116.dp))
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("OLDEST", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                                Text("LATEST", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                            }
                        } else {
                            Box(Modifier.fillMaxWidth().height(116.dp), contentAlignment = Alignment.Center) {
                                Text("Your score trend will appear here", color = Muted, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Recent exams", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("A quick look at your latest results", color = Muted, fontSize = 12.sp)
                    }
//                    Icon(Icons.Default.ArrowForward, contentDescription = "View all exams", tint = Muted, modifier = Modifier.size(19.dp))
                }
            }

            if (exams.isEmpty()) {
                item { EmptyExamCard(onAddExam) }
            } else {
                items(exams.take(2), key = { it.id }) { exam ->
                    ExamRow(exam = exam, onClick = { onExamClick(exam.id) })
                }
            }
        }

        FloatingActionButton(
            onClick = onAddExam,
            modifier = Modifier.align(Alignment.BottomEnd).padding(22.dp),
            containerColor = Ink,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add exam")
        }
    }
}

@Composable
private fun GoalStatusCard(
    currentScore: Int,
    hasExams: Boolean,
    goal: StudyGoalEntity?,
    onClick: () -> Unit,
) {
    val progress = if (goal == null || !hasExams) 0f else
        (currentScore.toFloat() / goal.targetPercentage.coerceAtLeast(1)).coerceIn(0f, 1f)
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).background(PaleTeal, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Teal, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Current goal", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        when {
                            goal == null -> "Set a score target to track your progress"
                            !hasExams -> "Log an exam to start tracking your goal"
                            currentScore >= goal.targetPercentage -> "Goal reached — great work!"
                            else -> "${goal.targetPercentage - currentScore}% to your target"
                        },
                        color = Muted,
                        fontSize = 11.sp,
                        maxLines = 1,
                    )
                }
                Text(
                    if (goal == null) "Set goal" else "${goal.targetPercentage}%",
                    color = Teal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (goal != null) {
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Teal,
                    trackColor = PaleTeal,
                )
                if (!goal.targetDate.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Target date: ${goal.targetDate}", color = Muted, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    note: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(15.dp)) {
            Box(Modifier.size(34.dp).background(PaleTeal, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Teal, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text(value, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(note, color = Muted, fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
private fun ScoreChart(points: List<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val left = 4.dp.toPx()
        val right = size.width - 4.dp.toPx()
        val top = 10.dp.toPx()
        val bottom = size.height - 8.dp.toPx()
        val chartHeight = bottom - top

        // Subtle score guide lines at 25%, 50%, and 75%.
        listOf(.25f, .5f, .75f).forEach { fraction ->
            val y = bottom - chartHeight * fraction
            drawLine(Color(0xFFE9EDF3), Offset(left, y), Offset(right, y), strokeWidth = 1.dp.toPx())
        }

        val safePoints = points.map { it.coerceIn(0f, 100f) }
        val coordinates = safePoints.mapIndexed { index, score ->
            val x = left + (right - left) * index / (safePoints.lastIndex.coerceAtLeast(1))
            val y = bottom - chartHeight * score / 100f
            Offset(x, y)
        }
        val line = Path().apply {
            moveTo(coordinates.first().x, coordinates.first().y)
            coordinates.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val fill = Path().apply {
            moveTo(coordinates.first().x, bottom)
            lineTo(coordinates.first().x, coordinates.first().y)
            coordinates.drop(1).forEach { lineTo(it.x, it.y) }
            lineTo(coordinates.last().x, bottom)
            close()
        }
        drawPath(fill, color = Teal.copy(alpha = .08f))
        drawPath(line, color = Teal, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        coordinates.forEach { point ->
            drawCircle(Color.White, radius = 5.dp.toPx(), center = point)
            drawCircle(Teal, radius = 3.dp.toPx(), center = point)
        }
    }
}

@Composable
private fun ExamRow(exam: ExamSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(PaleTeal, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = Teal, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(exam.name, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(exam.date, color = Muted, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${exam.percentage}%", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Grade ${exam.grade}", color = Teal, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun EmptyExamCard(onAddExam: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onAddExam),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("No exams yet", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text("Add your first result to start tracking progress.", color = Muted, fontSize = 12.sp)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7FB, heightDp = 900)
@Composable
private fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen(
            exams = listOf(
                ExamSummary("1", "Midterm Examination", "12 Nov 2026", 86, "A"),
                ExamSummary("2", "Unit Test 2", "28 Oct 2026", 78, "B+"),
                ExamSummary("3", "Unit Test 1", "10 Sep 2026", 72, "B"),
            ),
            overallPercentage = 79,
            performancePoints = listOf(63f, 72f, 67f, 78f, 86f),
            onAddExam = {},
            onExamClick = {},
        )
    }
}
