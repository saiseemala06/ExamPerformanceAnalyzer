package s3562935.saiseemala.examperformanceanalyzer

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import s3562935.saiseemala.examperformanceanalyzer.data.ExamViewModel
import s3562935.saiseemala.examperformanceanalyzer.data.UserData
import s3562935.saiseemala.examperformanceanalyzer.exportreport.ExamReportPdfGenerator

private object ExamRoutes {
    const val Home = "home"
    const val MyExams = "my_exams"
    const val Analysis = "analysis"
    const val Profile = "profile"
    const val Login = "login"
    const val Goal = "goal"
    const val AddExam = "add_exam"
    const val EditExam = "edit_exam/{examId}"
    const val ExamDetail = "exam/{examId}"

    fun examDetail(examId: String) = "exam/$examId"
    fun editExam(examId: Long) = "edit_exam/$examId"
}

class HomeScreenActivity : ComponentActivity() {
    private val viewModel: ExamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val context = LocalContext.current
                val coroutineScope = rememberCoroutineScope()
                var pendingPdfBytes by remember { mutableStateOf<ByteArray?>(null) }
                val createPdfLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/pdf"),
                ) { uri ->
                    val pdfBytes = pendingPdfBytes
                    pendingPdfBytes = null
                    if (uri != null && pdfBytes != null) {
                        coroutineScope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    val output = context.contentResolver.openOutputStream(uri)
                                        ?: error("Unable to open the selected file")
                                    output.use { it.write(pdfBytes) }
                                }
                                Toast.makeText(context, "Exam report saved as PDF", Toast.LENGTH_LONG).show()
                            } catch (error: Exception) {
                                Log.e("ExamPdfExport", "Failed to save the generated PDF", error)
                                Toast.makeText(context, "Could not save PDF: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
                val storedExams by viewModel.exams.collectAsState()
                val goal by viewModel.goal.collectAsState()
                val exams = storedExams.map { record ->
                    ExamSummary(
                        id = record.exam.id.toString(),
                        name = record.exam.name,
                        date = record.exam.date,
                        percentage = record.exam.percentage.toInt(),
                        grade = record.exam.grade,
                    )
                }
                val totalScored = storedExams.sumOf { it.exam.totalMarks }
                val totalPossible = storedExams.sumOf { it.exam.maximumMarks }
                val overallPercentage = if (totalPossible == 0) 0 else totalScored * 100 / totalPossible
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                val tabs = listOf(
                    BottomTab("Home", ExamRoutes.Home, Icons.Default.Home),
                    BottomTab("My Exams", ExamRoutes.MyExams, Icons.Default.MenuBook),
                    BottomTab("Analysis", ExamRoutes.Analysis, Icons.Default.BarChart),
                    BottomTab("Profile", ExamRoutes.Profile, Icons.Default.Person),
                )

                Scaffold(
                    bottomBar = {
                        if (tabs.any { it.route == currentRoute }) {
                            NavigationBar(containerColor = Color.White) {
                                tabs.forEach { tab ->
                                    NavigationBarItem(
                                        selected = currentRoute == tab.route,
                                        onClick = {
                                            navController.navigate(tab.route) {
                                                popUpTo(ExamRoutes.Home) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label) },
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = ExamRoutes.Home,
                        modifier = Modifier.padding(innerPadding),
                    ) {
                        composable(ExamRoutes.Home) {
                            HomeScreen(
                                exams = exams,
                                overallPercentage = overallPercentage,
                                performancePoints = exams.reversed().map { it.percentage.toFloat() },
                                onAddExam = { navController.navigate(ExamRoutes.AddExam) },
                                onExamClick = { examId ->
                                    navController.navigate(ExamRoutes.examDetail(examId))
                                },
                                goal = goal,
                                onGoalClick = { navController.navigate(ExamRoutes.Goal) },
                            )
                        }

                        composable(ExamRoutes.AddExam) {
                            AddExamScreen(
                                onBack = { navController.popBackStack() },
                                onSave = { draft ->
                                    viewModel.saveExam(draft)
                                    navController.popBackStack()
                                },
                            )
                        }

                        composable(
                            route = ExamRoutes.EditExam,
                            arguments = listOf(navArgument("examId") { type = NavType.LongType }),
                        ) { backStackEntry ->
                            val examId = backStackEntry.arguments?.getLong("examId")
                            val selectedExam = storedExams.firstOrNull { it.exam.id == examId }
                            if (selectedExam == null) {
                                PlaceholderScreen(title = "Exam not found")
                            } else {
                                AddExamScreen(
                                    existingExam = selectedExam,
                                    onBack = { navController.popBackStack() },
                                    onSave = { draft ->
                                        viewModel.saveExam(draft)
                                        navController.popBackStack()
                                    },
                                )
                            }
                        }

                        composable(ExamRoutes.MyExams) {
                            MyExamsScreen(
                                exams = exams,
                                onExamClick = { examId ->
                                    navController.navigate(ExamRoutes.examDetail(examId))
                                },
                                onAddExam = { navController.navigate(ExamRoutes.AddExam) },
                            )
                        }

                        composable(ExamRoutes.Goal) {
                            GoalSettingScreen(
                                currentScore = overallPercentage,
                                hasExams = exams.isNotEmpty(),
                                existingGoal = goal,
                                onBack = { navController.popBackStack() },
                                onSave = { draft ->
                                    viewModel.saveGoal(draft)
                                    navController.popBackStack()
                                },
                            )
                        }

                        composable(ExamRoutes.Analysis) {
                            AnalysisScreen(exams = storedExams)
                        }

                        composable(ExamRoutes.Profile) {
                            ProfileScreen(
                                onLogout = {

                                    //clear login status
                                    context.startActivity(Intent(context, SignInActivity::class.java))
                                    (context as Activity).finish()
//                                    navController.navigate(ExamRoutes.Login) {
//                                        popUpTo(ExamRoutes.Home) { inclusive = true }
//                                        launchSingleTop = true
//                                    }
                                },
                            )
                        }

                        composable(
                            route = ExamRoutes.ExamDetail,
                            arguments = listOf(navArgument("examId") { type = NavType.StringType }),
                        ) { backStackEntry ->
                            val examId = backStackEntry.arguments?.getString("examId")?.toLongOrNull()
                            val selectedExam = storedExams.firstOrNull { it.exam.id == examId }
                            ExamDetailScreen(
                                exam = selectedExam,
                                onBack = { navController.popBackStack() },
                                onEdit = { id -> navController.navigate(ExamRoutes.editExam(id)) },
                                onDelete = { id ->
                                    viewModel.deleteExam(id)
                                    navController.popBackStack(ExamRoutes.Home, inclusive = false)
                                },
                                onExportPdf = { exam ->
                                    coroutineScope.launch {
                                        try {
                                            val pdfBytes = withContext(Dispatchers.IO) {
                                                ExamReportPdfGenerator.generate(exam)
                                            }
                                            pendingPdfBytes = pdfBytes
                                            val safeName = exam.exam.name
                                                .replace(Regex("[^A-Za-z0-9_-]"), "_")
                                                .trim('_')
                                                .ifBlank { "exam" }
                                            createPdfLauncher.launch("${safeName}_report.pdf")
                                        } catch (error: Exception) {
                                            Log.e("ExamPdfExport", "Failed to generate the exam report", error)
                                            Toast.makeText(context, "Could not generate PDF: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FB)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF182B49))
        Text("This section is ready for the next feature.", color = Color(0xFF7B8798))
    }
}

private data class BottomTab(
    val label: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)
