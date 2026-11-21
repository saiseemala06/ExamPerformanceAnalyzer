package s3562935.saiseemala.examperformanceanalyzer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

val Blue = Color(0xFF4059D6)
val LightBackground = Color(0xFFF5F6FA)


class HomeScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExamHomeScreen()
        }
    }
}

@Composable
fun ExamHomeScreen() {

    Scaffold(
        containerColor = LightBackground,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Icon(Icons.Default.MenuBook, null) },
                    label = { Text("Exams") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {},
                containerColor = Blue,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, "Add Exam")
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Header

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Hello, Student!",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Welcome to your dashboard",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }

                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Blue,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            // Overview

            item {
                Text(
                    "Overview",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SimpleCard(
                        title = "Total Exams",
                        value = "12",
                        modifier = Modifier.weight(1f)
                    )

                    SimpleCard(
                        title = "Average Score",
                        value = "85%",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Latest Exam

            item {
                Text(
                    "Latest Exam",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            "Mid Term Examination",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Text(
                            "18 November 2026",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "88%",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = Blue
                        )

                        Text("Grade: A+")

                        Spacer(Modifier.height(12.dp))

                        Text("Mathematics       92/100")
                        Text("Science                  86/100")
                        Text("English                   88/100")
                        Text("Social                     84/100")
                    }
                }
            }

            // Performance

            item {
                Text(
                    "Performance",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Your exam performance")

                        Spacer(Modifier.height(15.dp))

                        Text("Exam 1                         72%")
                        LinearProgressIndicator(
                            progress = { 0.72f },
                            modifier = Modifier.fillMaxWidth(),
                            color = Blue
                        )

                        Spacer(Modifier.height(12.dp))

                        Text("Exam 2                         80%")
                        LinearProgressIndicator(
                            progress = { 0.80f },
                            modifier = Modifier.fillMaxWidth(),
                            color = Blue
                        )

                        Spacer(Modifier.height(12.dp))

                        Text("Exam 3                         88%")
                        LinearProgressIndicator(
                            progress = { 0.88f },
                            modifier = Modifier.fillMaxWidth(),
                            color = Blue
                        )
                    }
                }
            }

            // Recent Exams

            item {
                Text(
                    "Recent Exams",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                RecentExam("Unit Test 03", "10 Nov 2026", "82%", "A")
            }

            item {
                RecentExam("Unit Test 02", "02 Nov 2026", "76%", "B+")
            }

            item {
                RecentExam("Unit Test 01", "22 Oct 2026", "71%", "B")
            }
        }
    }
}

@Composable
fun SimpleCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(15.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(title, color = Color.Gray, fontSize = 13.sp)

            Spacer(Modifier.height(8.dp))

            Text(
                value,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Blue
            )
        }
    }
}

@Composable
fun RecentExam(
    name: String,
    date: String,
    percentage: String,
    grade: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(name, fontWeight = FontWeight.SemiBold)
                Text(date, fontSize = 12.sp, color = Color.Gray)
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    percentage,
                    fontWeight = FontWeight.Bold,
                    color = Blue
                )
                Text("Grade $grade", fontSize = 12.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExamHomePreview() {
    MaterialTheme {
        ExamHomeScreen()
    }
}
