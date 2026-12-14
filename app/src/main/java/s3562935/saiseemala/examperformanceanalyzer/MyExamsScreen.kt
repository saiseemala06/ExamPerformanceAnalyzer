package s3562935.saiseemala.examperformanceanalyzer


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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val ListInk = Color(0xFF182B49)
private val ListMuted = Color(0xFF7B8798)
private val ListBg = Color(0xFFF5F7FB)
private val ListTeal = Color(0xFF20A78A)
private val ListPaleTeal = Color(0xFFE4F5F0)

private enum class ExamDateSort(val label: String) {
    NewestFirst("Newest first"),
    OldestFirst("Oldest first"),
}

@Composable
fun MyExamsScreen(
    exams: List<ExamSummary>,
    onExamClick: (String) -> Unit,
    onAddExam: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var sortOrder by remember { mutableStateOf(ExamDateSort.NewestFirst) }
    val sortedExams = when (sortOrder) {
        ExamDateSort.NewestFirst -> exams.sortedWith(
            compareByDescending<ExamSummary> { parseExamDate(it.date) ?: Long.MIN_VALUE }
                .thenByDescending { it.id.toLongOrNull() ?: 0L },
        )
        ExamDateSort.OldestFirst -> exams.sortedWith(
            compareBy<ExamSummary> { parseExamDate(it.date) ?: Long.MAX_VALUE }
                .thenBy { it.id.toLongOrNull() ?: 0L },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(ListBg),
        contentPadding = PaddingValues(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("My Exams", color = ListInk, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("${exams.size} ${if (exams.size == 1) "exam" else "exams"} in your record", color = ListMuted, fontSize = 13.sp)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Sort by date", Modifier.weight(1f), color = ListInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Box {
                    TextButton(onClick = { sortMenuExpanded = true }) {
                        Icon(Icons.Default.Sort, contentDescription = null, tint = ListTeal, modifier = Modifier.size(18.dp))
                        Text(sortOrder.label, color = ListTeal)
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false },
                    ) {
                        ExamDateSort.values().forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    sortOrder = option
                                    sortMenuExpanded = false
                                },
                            )
                        }
                    }
                }
            }
        }

        if (sortedExams.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("No exams yet", color = ListInk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text("Add your first exam to start building your history.", color = ListMuted, fontSize = 13.sp)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = onAddExam) { Text("Add an exam") }
                    }
                }
            }
        } else {
            items(sortedExams, key = { it.id }) { exam ->
                ExamListCard(exam = exam, onDetails = { onExamClick(exam.id) })
            }
        }
    }
}

@Composable
private fun ExamListCard(exam: ExamSummary, onDetails: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).background(ListPaleTeal, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = ListTeal, modifier = Modifier.size(21.dp))
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(exam.name, color = ListInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(exam.date, color = ListMuted, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${exam.percentage}%", color = ListInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Grade ${exam.grade}", color = ListTeal, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onDetails, modifier = Modifier.align(Alignment.End)) {
                Text("View details", color = ListTeal)
                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = ListTeal, modifier = Modifier.padding(start = 5.dp).size(17.dp))
            }
        }
    }
}

private fun parseExamDate(value: String): Long? = runCatching {
    SimpleDateFormat("dd/MM/yyyy", Locale.UK).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }.parse(value)?.time
}.getOrNull()
