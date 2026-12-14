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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import s3562935.saiseemala.examperformanceanalyzer.data.ExamWithSubjects
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val FormInk = Color(0xFF182B49)
private val FormMuted = Color(0xFF7B8798)
private val FormBg = Color(0xFFF5F7FB)
private val FormTeal = Color(0xFF20A78A)
private val TeessideComputerScienceModules = listOf(
    "Artificial Intelligence Foundations",
    "Big Data and Business Intelligence",
    "Computing Masters Project",
    "Machine Learning",
    "Mobile App Development",
    "Object Oriented Development",
    "Research Methods",
)

data class ExamDraft(
    val name: String,
    val date: String,
    val subjects: List<SubjectMarkDraft>,
    val totalMarks: Int,
    val maximumMarks: Int,
    val percentage: Double,
    val grade: String,
    val id: Long? = null,
)

data class SubjectMarkDraft(
    val name: String,
    val marksObtained: Int,
    val maximumMarks: Int,
)

private class SubjectFormState(name: String = "", marks: String = "", maximum: String = "100") {
    var name by mutableStateOf(name)
    var marks by mutableStateOf(marks)
    var maximum by mutableStateOf(maximum)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExamScreen(
    onBack: () -> Unit,
    onSave: (ExamDraft) -> Unit,
    existingExam: ExamWithSubjects? = null,
    modifier: Modifier = Modifier,
) {
    var examName by remember(existingExam?.exam?.id) { mutableStateOf(existingExam?.exam?.name.orEmpty()) }
    var examDate by remember(existingExam?.exam?.id) { mutableStateOf(existingExam?.exam?.date.orEmpty()) }
    var showErrors by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val subjects = remember(existingExam?.exam?.id) {
        mutableStateListOf<SubjectFormState>().apply {
            existingExam?.subjects?.forEach { subject ->
                add(SubjectFormState(subject.name, subject.marksObtained.toString(), subject.maximumMarks.toString()))
            }
            if (isEmpty()) add(SubjectFormState())
        }
    }

    val parsedSubjects = subjects.mapNotNull { form ->
        val marks = form.marks.toIntOrNull()
        val maximum = form.maximum.toIntOrNull()
        if (form.name.isNotBlank() && marks != null && maximum != null && maximum > 0 && marks in 0..maximum) {
            SubjectMarkDraft(form.name.trim(), marks, maximum)
        } else null
    }
    val totalMarks = parsedSubjects.sumOf { it.marksObtained }
    val maximumMarks = parsedSubjects.sumOf { it.maximumMarks }
    val percentage = if (maximumMarks == 0) 0.0 else totalMarks * 100.0 / maximumMarks
    val grade = gradeFor(percentage)

    Column(
        modifier = modifier.fillMaxSize().background(FormBg).verticalScroll(rememberScrollState()).padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = FormInk)
            }
            Spacer(Modifier.width(4.dp))
            Column {
                Text(if (existingExam == null) "New exam" else "Edit exam", color = FormInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Enter your exam and subject marks", color = FormMuted, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("EXAM DETAILS", color = FormMuted, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = examName,
            onValueChange = { examName = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Exam name") },
            placeholder = { Text("e.g. Midterm Examination") },
            singleLine = true,
            isError = showErrors && examName.isBlank(),
            shape = RoundedCornerShape(14.dp),
        )
        if (showErrors && examName.isBlank()) FormError("Enter an exam name")

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = examDate,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
            label = { Text("Exam date") },
            placeholder = { Text("Select date") },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "Choose exam date")
                }
            },
            singleLine = true,
            isError = showErrors && examDate.isBlank(),
            shape = RoundedCornerShape(14.dp),
        )
        if (showErrors && examDate.isBlank()) FormError("Enter the exam date")

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { selectedMillis ->
                                examDate = SimpleDateFormat("dd/MM/yyyy", Locale.UK).apply {
                                    timeZone = TimeZone.getTimeZone("UTC")
                                }.format(Date(selectedMillis))
                            }
                            showDatePicker = false
                        },
                    ) { Text("Select") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                },
            ) {
                DatePicker(state = datePickerState)
            }
        }

        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SUBJECTS", color = FormMuted, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                Text("Add marks for each subject", color = FormMuted, fontSize = 12.sp)
            }
            TextButton(onClick = { subjects.add(SubjectFormState()) }) {
                Icon(Icons.Default.Add, contentDescription = null, tint = FormTeal)
                Text("Add subject", color = FormTeal)
            }
        }

        Spacer(Modifier.height(8.dp))
        subjects.forEachIndexed { index, subject ->
            SubjectEntry(
                index = index,
                subject = subject,
                availableSubjects = TeessideComputerScienceModules,
                canRemove = subjects.size > 1,
                onRemove = { subjects.remove(subject) },
            )
            Spacer(Modifier.height(10.dp))
        }
        if (showErrors && parsedSubjects.isEmpty()) {
            FormError("Enter a subject name and valid marks (marks cannot exceed the maximum)")
        }

        Spacer(Modifier.height(12.dp))
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("RESULT PREVIEW", color = FormMuted, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    PreviewValue("Total", "$totalMarks / $maximumMarks")
                    PreviewValue("Percentage", "${"%.1f".format(percentage)}%")
                    PreviewValue("Grade", grade)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                showErrors = true
                val allSubjectsValid = subjects.isNotEmpty() && subjects.all { form ->
                    val mark = form.marks.toIntOrNull()
                    val max = form.maximum.toIntOrNull()
                    form.name.isNotBlank() && mark != null && max != null && max > 0 && mark in 0..max
                }
                if (examName.isNotBlank() && examDate.isNotBlank() && allSubjectsValid) {
                    onSave(
                        ExamDraft(
                            name = examName.trim(),
                            date = examDate.trim(),
                            subjects = subjects.map { form ->
                                SubjectMarkDraft(form.name.trim(), form.marks.toInt(), form.maximum.toInt())
                            },
                            totalMarks = totalMarks,
                            maximumMarks = maximumMarks,
                            percentage = percentage,
                            grade = grade,
                            id = existingExam?.exam?.id,
                        ),
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(if (existingExam == null) "Save exam" else "Save changes", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectEntry(
    index: Int,
    subject: SubjectFormState,
    availableSubjects: List<String>,
    canRemove: Boolean,
    onRemove: () -> Unit,
) {
    var subjectMenuExpanded by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Subject ${index + 1}", Modifier.weight(1f), color = FormInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                if (canRemove) {
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Default.Close, contentDescription = "Remove subject", tint = FormMuted)
                    }
                }
            }
            ExposedDropdownMenuBox(
                expanded = subjectMenuExpanded,
                onExpandedChange = { subjectMenuExpanded = !subjectMenuExpanded },
            ) {
                OutlinedTextField(
                    value = subject.name,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    label = { Text("Subject") },
                    placeholder = { Text("Select a module") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectMenuExpanded) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenu(
                    expanded = subjectMenuExpanded,
                    onDismissRequest = { subjectMenuExpanded = false },
                ) {
                    availableSubjects.forEach { module ->
                        DropdownMenuItem(
                            text = { Text(module) },
                            onClick = {
                                subject.name = module
                                subjectMenuExpanded = false
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = subject.marks,
                    onValueChange = { subject.marks = it.filter(Char::isDigit) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Marks scored") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = subject.maximum,
                    onValueChange = { subject.maximum = it.filter(Char::isDigit) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Out of") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
            }
        }
    }
}

@Composable
private fun PreviewValue(label: String, value: String) {
    Column {
        Text(label, color = FormMuted, fontSize = 10.sp)
        Text(value, color = FormInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FormError(message: String) {
    Text(message, Modifier.padding(start = 4.dp, top = 4.dp), color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
}

private fun gradeFor(percentage: Double): String = when {
    percentage >= 90 -> "A"
    percentage >= 80 -> "B"
    percentage >= 70 -> "C"
    percentage >= 60 -> "D"
    else -> "F"
}
