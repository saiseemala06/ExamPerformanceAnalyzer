package s3562935.saiseemala.examperformanceanalyzer


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.FirebaseDatabase
import s3562935.saiseemala.examperformanceanalyzer.data.UserData

private val ProfileInk = Color(0xFF182B49)
private val ProfileMuted = Color(0xFF7B8798)
private val ProfileBg = Color(0xFFF5F7FB)
private val ProfileTeal = Color(0xFF20A78A)
private val ProfilePaleTeal = Color(0xFFE4F5F0)

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val email = remember(context) { UserData.getUserEmail(context).orEmpty().trim() }
    val userKey = remember(email) { email.replace('.', ',') }
    val userReference = remember(userKey) {
        if (userKey.isBlank()) null
        else FirebaseDatabase.getInstance().getReference("UsersData").child(userKey)
    }

    var fullName by remember(email) { mutableStateOf("") }
    var course by remember(email) { mutableStateOf("") }
    var currentSemester by remember(email) { mutableStateOf("") }
    var isLoading by remember(email) { mutableStateOf(email.isNotBlank()) }
    var isEditing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var saveMessage by remember { mutableStateOf<String?>(null) }
    var showValidation by remember { mutableStateOf(false) }
    var reloadToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(email, userReference, reloadToken) {
        if (email.isBlank() || userReference == null) {
            isLoading = false
            loadError = "No signed-in email was found. Please sign in again."
            return@LaunchedEffect
        }

        isLoading = true
        loadError = null
        var completed = 0
        val fields = listOf("name", "course", "currentSemester")
        fields.forEach { field ->
            userReference.child(field).get()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val value = task.result?.value?.toString().orEmpty()
                        when (field) {
                            "name" -> fullName = value
                            "course" -> course = value
                            "currentSemester" -> currentSemester = value
                        }
                    } else if (loadError == null) {
                        loadError = "We couldn't load your profile. Check your connection and try again."
                    }

                    completed += 1
                    if (completed == fields.size) isLoading = false
                }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ProfileBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text("My profile", color = ProfileInk, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Manage your account and academic details", color = ProfileMuted, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val initials = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                    .take(2).joinToString("") { it.first().uppercase() }.ifBlank { "U" }
                androidx.compose.foundation.layout.Box(
                    Modifier.size(58.dp).background(ProfilePaleTeal, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(initials, color = ProfileTeal, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(fullName.ifBlank { "Student profile" }, color = ProfileInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(email.ifBlank { "Email unavailable" }, color = ProfileMuted, fontSize = 12.sp)
                    if (course.isNotBlank()) {
                        Spacer(Modifier.height(3.dp))
                        Text(course, color = ProfileTeal, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ACADEMIC DETAILS", color = ProfileMuted, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                Text("Your study information", color = ProfileMuted, fontSize = 12.sp)
            }
            if (!isLoading && loadError == null) {
                TextButton(onClick = {
                    if (isEditing) {
                        isEditing = false
                        reloadToken += 1
                    } else {
                        isEditing = true
                    }
                    showValidation = false
                    saveMessage = null
                }) {
                    Text(if (isEditing) "Cancel" else "Edit", color = ProfileTeal)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        when {
            isLoading -> Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(color = ProfileTeal)
                    Spacer(Modifier.height(10.dp))
                    Text("Loading profile…", color = ProfileMuted, fontSize = 12.sp)
                }
            }

            loadError != null -> Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text("Profile unavailable", color = ProfileInk, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(5.dp))
                    Text(loadError.orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    TextButton(onClick = { reloadToken += 1 }) { Text("Try again", color = ProfileTeal) }
                }
            }

            else -> Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    ProfileField(
                        label = "Full name",
                        value = fullName,
                        editable = isEditing,
                        onValueChange = { fullName = it },
                        error = showValidation && fullName.isBlank(),
                    )
                    ProfileField(
                        label = "Course",
                        value = course,
                        editable = isEditing,
                        onValueChange = { course = it },
                        error = showValidation && course.isBlank(),
                    )
                    ProfileField(
                        label = "Current semester",
                        value = currentSemester,
                        editable = isEditing,
                        onValueChange = { currentSemester = it },
                    )
                    ProfileField(
                        label = "Email",
                        value = email,
                        editable = false,
                        onValueChange = {},
                        isLast = true,
                    )

                    if (isEditing) {
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                showValidation = true
                                if (fullName.isNotBlank() && course.isNotBlank()) {
                                    val reference = userReference
                                    if (reference != null) {
                                        isSaving = true
                                        saveMessage = null
                                        val updates = mapOf(
                                            "name" to fullName.trim(),
                                            "course" to course.trim(),
                                            "currentSemester" to currentSemester.trim(),
                                            "email" to email,
                                        )
                                        reference.updateChildren(updates)
                                            .addOnCompleteListener { task ->
                                                isSaving = false
                                                if (task.isSuccessful) {
                                                    isEditing = false
                                                    showValidation = false
                                                    saveMessage = "Profile updated successfully."
                                                } else {
                                                    saveMessage = "Couldn't save your changes. Check your connection and try again."
                                                }
                                            }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            enabled = !isSaving,
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(if (isSaving) "Saving…" else "Save changes")
                        }
                    }

                    saveMessage?.let { message ->
                        Spacer(Modifier.height(9.dp))
                        Text(
                            message,
                            color = if (message.startsWith("Couldn't")) MaterialTheme.colorScheme.error else ProfileTeal,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(15.dp),
        ) {
            androidx.compose.material3.Icon(Icons.Default.Logout, contentDescription = null)
            Spacer(Modifier.width(9.dp))
            Text("Log out")
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    editable: Boolean,
    onValueChange: (String) -> Unit,
    error: Boolean = false,
    isLast: Boolean = false,
) {
    Column {
        Text(label, color = ProfileMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        if (editable) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
                singleLine = true,
                isError = error,
                shape = RoundedCornerShape(12.dp),
            )
            if (error) {
                Text("This field is required", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
            }
        } else {
            Text(value.ifBlank { "Not set" }, color = ProfileInk, fontSize = 14.sp, modifier = Modifier.padding(top = 5.dp, bottom = 12.dp))
        }
        if (!isLast) HorizontalDivider(color = Color(0xFFEEF1F5))
        Spacer(Modifier.height(12.dp))
    }
}
