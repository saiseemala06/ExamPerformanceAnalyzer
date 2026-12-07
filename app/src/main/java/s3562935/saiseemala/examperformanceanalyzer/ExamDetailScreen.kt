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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import s3562935.saiseemala.examperformanceanalyzer.data.ExamWithSubjects

private val DetailInk = Color(0xFF182B49)
private val DetailMuted = Color(0xFF7B8798)
private val DetailBg = Color(0xFFF5F7FB)
private val DetailTeal = Color(0xFF20A78A)
private val DetailPaleTeal = Color(0xFFE4F5F0)

@Composable
fun ExamDetailScreen(
    exam: ExamWithSubjects?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(DetailBg).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DetailInk)
            }
            Text("Exam details", color = DetailInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)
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
private fun SummaryMetric(label: String, value: String) {
    Column {
        Text(label, color = DetailMuted, fontSize = 9.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = DetailInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
