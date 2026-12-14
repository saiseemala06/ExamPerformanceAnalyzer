package s3562935.saiseemala.examperformanceanalyzer

import androidx.compose.foundation.layout.width


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import s3562935.saiseemala.examperformanceanalyzer.data.ExamWithSubjects
import kotlin.math.roundToInt

private val DetailInk = Color(0xFF182B49)
private val DetailMuted = Color(0xFF7B8798)
private val DetailBg = Color(0xFFF5F7FB)
private val DetailTeal = Color(0xFF20A78A)
private val DetailPaleTeal = Color(0xFFE4F5F0)

@Composable
fun ExamDetailScreen(
    exam: ExamWithSubjects?,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onExportPdf: (ExamWithSubjects) -> Unit,
    modifier: Modifier = Modifier,
) {
    var actionsExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    val subjectScores = exam?.subjects.orEmpty().map { subject ->
        val percentage = if (subject.maximumMarks > 0) {
            subject.marksObtained * 100f / subject.maximumMarks
        } else 0f
        subject to percentage
    }
    val strongest = subjectScores.maxByOrNull { it.second }
    val weakest = subjectScores.minByOrNull { it.second }
    val average = if (subjectScores.isEmpty()) 0f else subjectScores.map { it.second }.average().toFloat()

    Column(modifier.fillMaxSize().background(DetailBg).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DetailInk)
            }
            Text("Exam details", Modifier.weight(1f), color = DetailInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            if (exam != null) {
                Box {
                    IconButton(onClick = { actionsExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Exam actions", tint = DetailInk)
                    }
                    DropdownMenu(expanded = actionsExpanded, onDismissRequest = { actionsExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Export report as PDF") },
                            leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) },
                            onClick = {
                                actionsExpanded = false
                                onExportPdf(exam)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Edit exam") },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            onClick = {
                                actionsExpanded = false
                                onEdit(exam.exam.id)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Delete exam") },
                            leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null) },
                            onClick = {
                                actionsExpanded = false
                                showDeleteConfirmation = true
                            },
                        )
                    }
                }
            }
        }

        if (exam == null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Exam not found", color = DetailInk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("It may have been removed.", color = DetailMuted, fontSize = 13.sp)
            }
            return@Column
        }

        if (showDeleteConfirmation && exam != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = false },
                title = { Text("Delete this exam?") },
                text = { Text("${exam.exam.name} and its subject marks will be permanently removed from this device.") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteConfirmation = false
                        onDelete(exam.exam.id)
                    }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmation = false }) { Text("Cancel") }
                },
            )
        }

        Spacer(Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text(exam.exam.name, color = DetailInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(exam.exam.date, color = DetailMuted, fontSize = 13.sp)
                Spacer(Modifier.height(22.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SummaryMetric("TOTAL MARKS", "${exam.exam.totalMarks} / ${exam.exam.maximumMarks}")
                    SummaryMetric("PERCENTAGE", "${"%.1f".format(exam.exam.percentage)}%")
                    Column(horizontalAlignment = Alignment.End) {
                        Text("GRADE", color = DetailMuted, fontSize = 9.sp, letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                        Surface(color = DetailPaleTeal, shape = CircleShape) {
                            Text(
                                exam.exam.grade,
                                Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                color = DetailTeal,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Score snapshot", color = DetailInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("How this exam compares across your subjects", color = DetailMuted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            ScoreStatCard("HIGHEST", strongest?.let { "${it.second.roundToInt()}%" } ?: "—", Modifier.weight(1f))
            ScoreStatCard("AVERAGE", "${average.roundToInt()}%", Modifier.weight(1f))
            ScoreStatCard("LOWEST", weakest?.let { "${it.second.roundToInt()}%" } ?: "—", Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        Text("Subject score chart", color = DetailInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Marks scored as a percentage of each subject maximum", color = DetailMuted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                subjectScores.forEach { (subject, score) ->
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(subject.name, Modifier.weight(1f), color = DetailInk, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                            Text("${subject.marksObtained}/${subject.maximumMarks}", color = DetailMuted, fontSize = 11.sp)
                            Spacer(Modifier.width(9.dp))
                            Text("${score.roundToInt()}%", color = DetailInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(7.dp))
                        val isStrong = strongest?.first?.id == subject.id
                        val isWeak = weakest?.first?.id == subject.id
                        LinearProgressIndicator(
                            progress = { (score / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(9.dp),
                            color = when {
                                isStrong -> DetailTeal
                                isWeak -> Color(0xFFE6A23C)
                                else -> Color(0xFF6B86B7)
                            },
                            trackColor = DetailBg,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            InsightCard(
                title = "Strong subject",
                subject = strongest?.first?.name ?: "No subject scores yet",
                score = strongest?.let { "${it.second.roundToInt()}%" } ?: "—",
                accent = DetailTeal,
                modifier = Modifier.weight(1f),
            )
            InsightCard(
                title = "Weak subject",
                subject = weakest?.first?.name ?: "No subject scores yet",
                score = weakest?.let { "${it.second.roundToInt()}%" } ?: "—",
                accent = Color(0xFFE6A23C),
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(24.dp))
        Text("Subject results", color = DetailInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Your marks in each subject", color = DetailMuted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))

        exam.subjects.forEach { subject ->
            val fraction = if (subject.maximumMarks > 0) {
                (subject.marksObtained.toFloat() / subject.maximumMarks).coerceIn(0f, 1f)
            } else 0f
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = DetailPaleTeal, shape = RoundedCornerShape(12.dp)) {
                            Icon(
                                Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = DetailTeal,
                                modifier = Modifier.padding(9.dp),
                            )
                        }
                        Column(Modifier.weight(1f).padding(start = 11.dp)) {
                            Text(subject.name, color = DetailInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("${"%.0f".format(fraction * 100)}%", color = DetailMuted, fontSize = 11.sp)
                        }
                        Text(
                            "${subject.marksObtained} / ${subject.maximumMarks}",
                            color = DetailInk,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = DetailTeal,
                        trackColor = DetailPaleTeal,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(label, color = DetailMuted, fontSize = 8.sp, letterSpacing = .7.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Spacer(Modifier.height(5.dp))
            Text(value, color = DetailInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InsightCard(
    title: String,
    subject: String,
    score: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text(subject, color = DetailInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, minLines = 2)
            Text(score, color = DetailMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String) {
    Column {
        Text(label, color = DetailMuted, fontSize = 9.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = DetailInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

