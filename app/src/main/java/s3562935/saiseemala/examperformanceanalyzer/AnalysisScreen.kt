package s3562935.saiseemala.examperformanceanalyzer


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import s3562935.saiseemala.examperformanceanalyzer.data.ExamWithSubjects
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.collections.sortedBy

private val AnalysisInk = Color(0xFF182B49)
private val AnalysisMuted = Color(0xFF7B8798)
private val AnalysisBg = Color(0xFFF5F7FB)
private val AnalysisTeal = Color(0xFF20A78A)
private val AnalysisPaleTeal = Color(0xFFE4F5F0)
private val AnalysisGold = Color(0xFFE6A23C)

private data class SubjectAnalysis(
    val name: String,
    val marks: Int,
    val maximum: Int,
) {
    val percentage: Float
        get() = if (maximum == 0) 0f else marks * 100f / maximum
}

@Composable
fun AnalysisScreen(
    exams: List<ExamWithSubjects>,
    modifier: Modifier = Modifier,
) {
    var showAllHistory by remember { mutableStateOf(true) }
    val chronologicalExams = exams.sortedBy { parseAnalysisDate(it.exam.date) ?: Long.MAX_VALUE }
    val selectedExams = if (showAllHistory) chronologicalExams else chronologicalExams.takeLast(5)
    val totalMarks = selectedExams.sumOf { it.exam.totalMarks }
    val totalPossible = selectedExams.sumOf { it.exam.maximumMarks }
    val overallScore = if (totalPossible == 0) 0f else totalMarks * 100f / totalPossible
    val examScores = selectedExams.map { it.exam.percentage.toFloat() }
    val averageScore = if (examScores.isEmpty()) 0f else examScores.average().toFloat()
    val bestExam = selectedExams.maxByOrNull { it.exam.percentage }
    val lowestExam = selectedExams.minByOrNull { it.exam.percentage }
    val subjectAnalyses = selectedExams
        .flatMap { it.subjects }
        .groupBy { it.name }
        .map { (name, results) ->
            SubjectAnalysis(
                name = name,
                marks = results.sumOf { it.marksObtained },
                maximum = results.sumOf { it.maximumMarks },
            )
        }
        .sortedByDescending { it.percentage }
    val strongestSubject = subjectAnalyses.firstOrNull()
    val focusSubject = subjectAnalyses.lastOrNull()
    val trendScores = selectedExams.map { it.exam.percentage.toFloat() }
    val trendLabels = selectedExams.map { it.exam.date }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(AnalysisBg),
        contentPadding = PaddingValues(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column {
                Text("Analysis", color = AnalysisInk, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Understand your academic progress", color = AnalysisMuted, fontSize = 13.sp)
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("HISTORY", color = AnalysisMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                FilterChip(
                    selected = showAllHistory,
                    onClick = { showAllHistory = true },
                    label = { Text("All exams") },
                )
                FilterChip(
                    selected = !showAllHistory,
                    onClick = { showAllHistory = false },
                    label = { Text("Last 5") },
                )
            }
        }

        item {
            OverallScoreCard(
                percentage = overallScore,
                examCount = selectedExams.size,
                bestExamName = bestExam?.exam?.name,
                hasData = selectedExams.isNotEmpty(),
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalysisMetricCard(
                    label = "EXAM AVERAGE",
                    value = if (examScores.isEmpty()) "—" else "${averageScore.toInt()}%",
                    note = "Mean exam score",
                    modifier = Modifier.weight(1f),
                )
                AnalysisMetricCard(
                    label = "HIGHEST EXAM",
                    value = bestExam?.let { "${it.exam.percentage.toInt()}%" } ?: "—",
                    note = bestExam?.exam?.name ?: "No exams yet",
                    modifier = Modifier.weight(1f),
                )
                AnalysisMetricCard(
                    label = "LOWEST EXAM",
                    value = lowestExam?.let { "${it.exam.percentage.toInt()}%" } ?: "—",
                    note = lowestExam?.exam?.name ?: "No exams yet",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            AnalysisSectionCard(
                title = "Performance trend",
                subtitle = "Exam scores over time",
                trailing = if (trendScores.isEmpty()) "—" else "${trendScores.size} exams",
            ) {
                if (trendScores.size >= 2) {
                    TrendChart(
                        scores = trendScores,
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(trendLabels.firstOrNull().orEmpty(), color = AnalysisMuted, fontSize = 9.sp, maxLines = 1)
                        Text(trendLabels.lastOrNull().orEmpty(), color = AnalysisMuted, fontSize = 9.sp, maxLines = 1)
                    }
                } else {
                    EmptyChartMessage(
                        text = if (trendScores.isEmpty()) "Add exams to see your progress trend." else "Add another exam to see your score trend.",
                    )
                }
            }
        }

        item {
            AnalysisSectionCard(
                title = "Subject performance",
                subtitle = "Combined results for each module",
                trailing = "${subjectAnalyses.size} subjects",
            ) {
                if (subjectAnalyses.isEmpty()) {
                    EmptyChartMessage("Subject insights will appear once you add exam marks.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        subjectAnalyses.take(6).forEachIndexed { index, subject ->
                            SubjectBar(
                                subject = subject,
                                rank = index + 1,
                                isStrongest = index == 0,
                                isFocus = index == subjectAnalyses.lastIndex,
                            )
                        }
                    }
                    if (subjectAnalyses.size > 6) {
                        Spacer(Modifier.height(12.dp))
                        Text("Showing top 6 of ${subjectAnalyses.size} subjects", color = AnalysisMuted, fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SubjectInsightCard(
                    title = "Strongest subject",
                    subject = strongestSubject?.name ?: "Not enough data",
                    percentage = strongestSubject?.percentage,
                    accent = AnalysisTeal,
                    modifier = Modifier.weight(1f),
                )
                SubjectInsightCard(
                    title = "Needs attention",
                    subject = focusSubject?.name ?: "Not enough data",
                    percentage = focusSubject?.percentage,
                    accent = AnalysisGold,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun OverallScoreCard(
    percentage: Float,
    examCount: Int,
    bestExamName: String?,
    hasData: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = AnalysisInk),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("OVERALL PERFORMANCE", color = Color.White.copy(alpha = .68f), fontSize = 9.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(if (hasData) "${percentage.toInt()}%" else "—", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text(
                    if (hasData) "Across $examCount ${if (examCount == 1) "exam" else "exams"}" else "Your results will appear here",
                    color = Color.White.copy(alpha = .72f),
                    fontSize = 12.sp,
                )
                if (bestExamName != null) {
                    Spacer(Modifier.height(12.dp))
                    Surface(color = Color.White.copy(alpha = .12f), shape = RoundedCornerShape(50)) {
                        Text("Best: $bestExamName", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = Color.White, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(82.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    drawArc(
                        color = Color.White.copy(alpha = .16f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = Color(0xFF55D6B5),
                        startAngle = -90f,
                        sweepAngle = 360f * (percentage / 100f).coerceIn(0f, 1f),
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                Text("${percentage.toInt()}%", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AnalysisMetricCard(label: String, value: String, note: String, modifier: Modifier = Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(label, color = AnalysisMuted, fontSize = 8.sp, letterSpacing = .5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(Modifier.height(7.dp))
            Text(value, color = AnalysisInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(3.dp))
            Text(note, color = AnalysisMuted, fontSize = 9.sp, maxLines = 1)
        }
    }
}

@Composable
private fun AnalysisSectionCard(
    title: String,
    subtitle: String,
    trailing: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = AnalysisInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = AnalysisMuted, fontSize = 11.sp)
                }
                Text(trailing, color = AnalysisTeal, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(18.dp))
            content()
        }
    }
}

@Composable
private fun TrendChart(scores: List<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val left = 8.dp.toPx()
        val right = size.width - 8.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = size.height - 8.dp.toPx()
        val graphHeight = bottom - top

        listOf(0f, 25f, 50f, 75f, 100f).forEach { value ->
            val y = bottom - graphHeight * value / 100f
            drawLine(Color(0xFFE8EDF3), Offset(left, y), Offset(right, y), strokeWidth = 1.dp.toPx())
        }

        val points = scores.mapIndexed { index, score ->
            val x = if (scores.size == 1) (left + right) / 2f else left + (right - left) * index / (scores.lastIndex)
            val y = bottom - graphHeight * score.coerceIn(0f, 100f) / 100f
            Offset(x, y)
        }
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val fill = Path().apply {
            moveTo(points.first().x, bottom)
            lineTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
            lineTo(points.last().x, bottom)
            close()
        }
        drawPath(fill, color = AnalysisTeal.copy(alpha = .10f))
        drawPath(line, color = AnalysisTeal, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        points.forEach { point ->
            drawCircle(Color.White, radius = 6.dp.toPx(), center = point)
            drawCircle(AnalysisTeal, radius = 3.5.dp.toPx(), center = point)
        }
    }
}

@Composable
private fun SubjectBar(subject: SubjectAnalysis, rank: Int, isStrongest: Boolean, isFocus: Boolean) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("%02d".format(rank), color = AnalysisMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(subject.name, Modifier.weight(1f).padding(start = 9.dp), color = AnalysisInk, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            Text("${subject.percentage.toInt()}%", color = AnalysisInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(7.dp))
        LinearProgressIndicator(
            progress = { (subject.percentage / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = when {
                isStrongest -> AnalysisTeal
                isFocus -> AnalysisGold
                else -> Color(0xFF7D93BB)
            },
            trackColor = AnalysisBg,
        )
    }
}

@Composable
private fun SubjectInsightCard(
    title: String,
    subject: String,
    percentage: Float?,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier,
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Text(title, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(subject, color = AnalysisInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, minLines = 2)
            Text(percentage?.let { "${it.toInt()}% average" } ?: "Add marks to calculate", color = AnalysisMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun EmptyChartMessage(text: String) {
    Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) {
        Text(text, color = AnalysisMuted, fontSize = 12.sp)
    }
}

private fun parseAnalysisDate(value: String): Long? = runCatching {
    SimpleDateFormat("dd/MM/yyyy", Locale.UK).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }.parse(value)?.time
}.getOrNull()
