package com.example.myapplication

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// --- THEME COLORS ---
val Slate = Color(0xFF2D3440)
val DarkSlate = Color(0xFF1E242E)
val LightSlate = Color(0xFF3E4A5C)
val OffWhite = Color(0xFFF0F0F0)
val Gold = Color(0xFFFFD700)
val LightGray = Color(0xFFCCCCCC)
val SuccessGreen = Color(0xFF4CAF50)
val PendingOrange = Color(0xFFFF9800)
val ErrorRed = Color(0xFFEF5350)
val RewardBlue = Color(0xFF2196F3)

// --- DATA MODELS (UI) ---
data class Task(
    val id: String,
    val title: String,
    val assignedTo: String,
    val status: String,
    val dueDate: String
)

// --- MOCK DATA ---
val mockTasks = mutableListOf(
    Task("T001", "Complete Q4 Report", "Alice Reynolds", "In Progress", "2023-11-15"),
    Task("T002", "Design New Logo", "Bob Chen", "Pending", "2023-11-20"),
    Task("T003", "Client Meeting Prep", "Charlie Davis", "Completed", "2023-11-10")
)

val insights = listOf(
    "\"Success is not final, failure is not fatal: it is the courage to continue that counts.\"",
    "\"Believe you can and you're halfway there.\"",
    "\"Quality means doing it right when no one is looking.\"",
    "\"Productivity is never an accident. It is always the result of a commitment to excellence.\""
)

// --- NAVIGATION ---
enum class UserRole { EMPLOYEE, MANAGER }

sealed class Screen {
    object Login : Screen()
    object ManagerDashboard : Screen()
    object EmployeeDashboard : Screen()
    object EmployeeDirectory : Screen()
    object TaskManager : Screen()
    object PerformanceTracker : Screen()
    object AddEmployee : Screen()
}

@Composable
fun AppNavigation(db: AppDatabase) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }
    var currentUser by remember { mutableStateOf<UserRole?>(null) }

    fun navigateTo(screen: Screen) { currentScreen = screen }
    fun logout() { 
        currentUser = null
        currentScreen = Screen.Login 
    }

    when (currentScreen) {
        is Screen.Login -> LoginScreen(
            onLoginSuccess = { role ->
                currentUser = role
                currentScreen = if (role == UserRole.MANAGER) Screen.ManagerDashboard else Screen.EmployeeDashboard
            }
        )
        is Screen.ManagerDashboard -> ManagerDashboard(
            onNavigate = { navigateTo(it) },
            onLogout = { logout() },
            db = db
        )
        is Screen.EmployeeDashboard -> EmployeeDashboard(
            onLogout = { logout() },
            db = db
        )
        is Screen.EmployeeDirectory -> EmployeeDirectoryScreen(onBack = { navigateTo(Screen.ManagerDashboard) }, db = db)
        is Screen.TaskManager -> TaskManagerScreen(onBack = { navigateTo(Screen.ManagerDashboard) })
        is Screen.PerformanceTracker -> PerformanceTrackerScreen(onBack = { navigateTo(Screen.ManagerDashboard) }, db = db)
        is Screen.AddEmployee -> AddEmployeeScreen(
            onSave = { navigateTo(Screen.ManagerDashboard) },
            onCancel = { navigateTo(Screen.ManagerDashboard) },
            db = db
        )
    }
}

@Composable
fun LoginScreen(onLoginSuccess: (UserRole) -> Unit) {
    var selectedRole by remember { mutableStateOf(UserRole.EMPLOYEE) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = { Text("Forgot Password", color = OffWhite) },
            text = { Text("A password reset link has been sent to your email.", color = LightGray) },
            confirmButton = {
                Button(
                    onClick = { showForgotPasswordDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                ) {
                    Text("OK", color = Slate)
                }
            },
            containerColor = LightSlate
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Home,
            contentDescription = "Logo",
            tint = Gold,
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "WorkForce Pro",
            style = MaterialTheme.typography.displaySmall,
            color = OffWhite,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(48.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = LightSlate),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSlate, RoundedCornerShape(8.dp))
                        .padding(4.dp)
                ) {
                    RoleTab("Employee", selectedRole == UserRole.EMPLOYEE) { selectedRole = UserRole.EMPLOYEE }
                    RoleTab("Manager", selectedRole == UserRole.MANAGER) { selectedRole = UserRole.MANAGER }
                }
                Spacer(modifier = Modifier.height(24.dp))

                StyledTextField(value = email, onValueChange = { email = it }, label = "Email", icon = Icons.Default.Email)
                Spacer(modifier = Modifier.height(16.dp))
                StyledTextField(value = password, onValueChange = { password = it }, label = "Password", icon = Icons.Default.Lock, isPassword = true)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                TextButton(
                    onClick = { showForgotPasswordDialog = true },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Forgot Password?", color = Gold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (selectedRole == UserRole.EMPLOYEE && email == "thejas" && password == "12345") {
                            onLoginSuccess(UserRole.EMPLOYEE)
                        } else if (selectedRole == UserRole.MANAGER && email == "manager" && password == "12345") {
                            onLoginSuccess(UserRole.MANAGER)
                        } else {
                            Toast.makeText(context, "Invalid Credentials", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Login", color = Slate, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RoleTab(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) Gold else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 20.dp)
            .fillMaxWidth(0.5f),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Slate else LightGray,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ManagerDashboard(onNavigate: (Screen) -> Unit, onLogout: () -> Unit, db: AppDatabase) {
    val employeeList by db.employeeDao().getAllEmployees().collectAsState(initial = emptyList())
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate)
            .padding(16.dp)
    ) {
        DashboardHeader(title = "Manager Dashboard", onLogout = onLogout)
        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                StatsRow(totalStaff = employeeList.size)
            }
            
            item {
                Text("Department Overview", style = MaterialTheme.typography.titleMedium, color = Gold)
            }
            item {
                DepartmentOverviewCard()
            }

            item {
                Text("Management Actions", style = MaterialTheme.typography.titleMedium, color = Gold)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ActionCard(
                        title = "Reward Best",
                        icon = Icons.Default.Star,
                        color = Gold,
                        modifier = Modifier.weight(1f)
                    ) {
                        scope.launch {
                            val best = db.employeeDao().getBestPerformer()
                            if (best != null) {
                                Toast.makeText(context, "Rewarding ${best.name} for their ${best.rating} rating!", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "No employees found to reward.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    ActionCard(
                        title = "Backlog Warning",
                        icon = Icons.Default.Warning,
                        color = ErrorRed,
                        modifier = Modifier.weight(1f)
                    ) {
                        scope.launch {
                            val backlog = db.employeeDao().getBacklogEmployee()
                            if (backlog != null) {
                                Toast.makeText(context, "Warning sent to ${backlog.name} for low rating of ${backlog.rating}.", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "No employees with backlog found.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }

            item {
                Text("Quick Actions", style = MaterialTheme.typography.titleMedium, color = LightGray)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DashboardCard(
                        title = "Employees",
                        icon = Icons.Default.Person,
                        color = Color(0xFF42A5F5),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.EmployeeDirectory) }
                    )
                    DashboardCard(
                        title = "Add New",
                        icon = Icons.Default.Add,
                        color = Color(0xFF66BB6A),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.AddEmployee) }
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    DashboardCard(
                        title = "Tasks",
                        icon = Icons.AutoMirrored.Filled.List,
                        color = Color(0xFFFFA726),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.TaskManager) }
                    )
                    DashboardCard(
                        title = "Performance",
                        icon = Icons.Default.Star,
                        color = Color(0xFFAB47BC),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.PerformanceTracker) }
                    )
                }
            }
            
            item {
                Button(
                    onClick = { onNavigate(Screen.EmployeeDirectory) },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Slate)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("View Full Staff List", color = Slate, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun DepartmentOverviewCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            DepartmentProgressRow(name = "Engineering", progress = 0.85f, color = Color(0xFF42A5F5))
            Spacer(modifier = Modifier.height(12.dp))
            DepartmentProgressRow(name = "Marketing", progress = 0.70f, color = Color(0xFFAB47BC))
            Spacer(modifier = Modifier.height(12.dp))
            DepartmentProgressRow(name = "Sales", progress = 0.92f, color = SuccessGreen)
            Spacer(modifier = Modifier.height(12.dp))
            DepartmentProgressRow(name = "Support", progress = 0.65f, color = PendingOrange)
        }
    }
}

@Composable
fun DepartmentProgressRow(name: String, progress: Float, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(name, color = OffWhite, modifier = Modifier.width(100.dp), style = MaterialTheme.typography.bodyMedium)
        Box(modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)).background(DarkSlate)) {
            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(progress).background(color))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text("${(progress * 100).toInt()}%", color = LightGray, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ActionCard(title: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        modifier = modifier
            .height(120.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(6.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = OffWhite, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun DashboardHeader(title: String, onLogout: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = title, style = MaterialTheme.typography.headlineSmall, color = OffWhite, fontWeight = FontWeight.Bold)
            Text(text = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date()), color = LightGray)
        }
        IconButton(onClick = onLogout) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = Gold)
        }
    }
}

@Composable
fun StatsRow(totalStaff: Int) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatBox("Total Staff", totalStaff.toString(), Gold, Modifier.weight(1f))
        StatBox("Present", "8", SuccessGreen, Modifier.weight(1f)) 
        StatBox("Pending Tasks", "3", PendingOrange, Modifier.weight(1f))
    }
}

@Composable
fun StatBox(label: String, value: String, color: Color, modifier: Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = LightGray)
        }
    }
}

@Composable
fun DashboardCard(title: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        modifier = modifier
            .height(100.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = OffWhite, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ActivityItem(text: String, time: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(Gold, CircleShape)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text, color = OffWhite, style = MaterialTheme.typography.bodyMedium)
            Text(time, color = LightGray, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun EmployeeDashboard(onLogout: () -> Unit, db: AppDatabase) {
    var isCheckedIn by remember { mutableStateOf(false) }
    val checkInTime = remember { mutableStateOf("--:--") }
    val checkOutTime = remember { mutableStateOf("--:--") }
    val randomInsight = remember { insights.random() }
    val starPerformers by db.employeeDao().getTopPerformers(5).collectAsState(initial = emptyList())
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        DashboardHeader(title = "Hello, Employee", onLogout = onLogout)
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF37474F)),
            elevation = CardDefaults.cardElevation(6.dp),
            border = BorderStroke(1.dp, Gold.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Gold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Daily Insight", style = MaterialTheme.typography.titleMedium, color = Gold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = randomInsight,
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                    color = OffWhite
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = {
                   scope.launch {
                        val best = db.employeeDao().getBestPerformer()
                        if (best != null) {
                            Toast.makeText(context, "Top Performer: ${best.name} (Rating: ${best.rating})", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "No data available", Toast.LENGTH_SHORT).show()
                        }
                   }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Gold),
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Slate)
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Top Performer", color = Slate, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }

            Button(
                onClick = {
                    scope.launch {
                        val backlog = db.employeeDao().getBacklogEmployee()
                        if (backlog != null) {
                            Toast.makeText(context, "Backlog Alert: ${backlog.name} (Rating: ${backlog.rating})", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "No backlogs reported.", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = OffWhite)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Check Backlogs", color = OffWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        WeeklyPerformanceChart()
        
        Spacer(modifier = Modifier.height(24.dp))

        if (starPerformers.isNotEmpty()) {
            Text("Star Performers \u2B50", style = MaterialTheme.typography.titleMedium, color = Gold)
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(starPerformers) { employee ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LightSlate),
                        modifier = Modifier.width(140.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(Brush.linearGradient(listOf(Gold, Color.Yellow)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(employee.name.take(1), fontWeight = FontWeight.Bold, color = Slate, fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(employee.name, color = OffWhite, fontWeight = FontWeight.Bold, maxLines = 1, fontSize = 14.sp)
                            Text("Rating: ${employee.rating}", color = Gold, fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = LightSlate),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Today's Attendance", style = MaterialTheme.typography.titleMedium, color = OffWhite)
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Check In", color = LightGray)
                        Text(checkInTime.value, color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Check Out", color = LightGray)
                        Text(checkOutTime.value, color = ErrorRed, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                        if (!isCheckedIn) {
                            checkInTime.value = currentTime
                            isCheckedIn = true
                        } else {
                            checkOutTime.value = currentTime
                            isCheckedIn = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isCheckedIn) SuccessGreen else ErrorRed
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(if (!isCheckedIn) Icons.Default.PlayArrow else Icons.Default.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (!isCheckedIn) "Check In" else "Check Out")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("My Tasks", style = MaterialTheme.typography.titleMedium, color = Gold)
        Spacer(modifier = Modifier.height(8.dp))

        mockTasks.forEach { task -> 
            TaskItem(task, showAssignee = false)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun WeeklyPerformanceChart() {
    val weeklyData = listOf(0.6f, 0.8f, 0.4f, 0.9f, 0.7f, 0.5f, 0.8f)
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        modifier = Modifier.fillMaxWidth().height(220.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Weekly Activity", style = MaterialTheme.typography.titleMedium, color = Gold)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                weeklyData.forEachIndexed { index, value ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .fillMaxHeight(value * 0.8f)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(if (value > 0.7f) SuccessGreen else PendingOrange)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(days[index], style = MaterialTheme.typography.bodySmall, color = LightGray)
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeDirectoryScreen(onBack: () -> Unit, db: AppDatabase) {
    val employeeList by db.employeeDao().getAllEmployees().collectAsState(initial = emptyList())

    ScreenContainer(title = "Employee Directory", onBack = onBack) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(employeeList) { employee ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = LightSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).background(Gold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(employee.name.take(1), color = Slate, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(employee.name, color = OffWhite, fontWeight = FontWeight.Bold)
                            Text("${employee.role} • ${employee.department}", color = LightGray, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Default.Star, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                        Text(" ${employee.rating}", color = OffWhite, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun TaskManagerScreen(onBack: () -> Unit) {
    ScreenContainer(title = "Task Manager", onBack = onBack) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = true, onClick = {}, label = { Text("All") })
            FilterChip(selected = false, onClick = {}, label = { Text("Pending") })
            FilterChip(selected = false, onClick = {}, label = { Text("Completed") })
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(mockTasks) { task ->
                TaskItem(task, showAssignee = true)
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        FloatingActionButton(
            onClick = { /* Add Task */ },
            containerColor = Gold,
            contentColor = Slate,
            modifier = Modifier.align(Alignment.End)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Task")
        }
    }
}

@Composable
fun TaskItem(task: Task, showAssignee: Boolean) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSlate),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(task.title, color = OffWhite, fontWeight = FontWeight.Bold)
                StatusBadge(task.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                if (showAssignee) {
                    Text("Assigned to: ${task.assignedTo}", color = LightGray, fontSize = 12.sp)
                } else {
                    Text("Due: ${task.dueDate}", color = LightGray, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val color = when(status) {
        "Completed" -> SuccessGreen
        "In Progress" -> Color(0xFF29B6F6)
        else -> PendingOrange
    }
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = status,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PerformanceTrackerScreen(onBack: () -> Unit, db: AppDatabase) {
    val employeeList by db.employeeDao().getAllEmployees().collectAsState(initial = emptyList())
    
    ScreenContainer(title = "Performance Tracker", onBack = onBack) {
        Text("Employee Ratings", color = Gold, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(employeeList) { employee ->
                Card(colors = CardDefaults.cardColors(containerColor = LightSlate)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(employee.name, color = OffWhite, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("${employee.rating}", color = Gold, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.Star, contentDescription = null, tint = Gold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { employee.rating / 5f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = if (employee.rating > 4) SuccessGreen else PendingOrange,
                            trackColor = DarkSlate,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Last Review: 15 Oct 2023", color = LightGray, fontSize = 12.sp)
                        
                        Button(
                            onClick = { /* Rate */ },
                            modifier = Modifier.align(Alignment.End).padding(top = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSlate),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text("Update Rating", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddEmployeeScreen(onSave: () -> Unit, onCancel: () -> Unit, db: AppDatabase) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var designation by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    ScreenContainer(title = "Add New Employee", onBack = onCancel) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            StyledTextField(value = name, onValueChange = { name = it }, label = "Full Name", icon = Icons.Default.Person)
            Spacer(modifier = Modifier.height(16.dp))
            StyledTextField(value = email, onValueChange = { email = it }, label = "Email", icon = Icons.Default.Email)
            Spacer(modifier = Modifier.height(16.dp))
            StyledTextField(value = department, onValueChange = { department = it }, label = "Department", icon = Icons.Default.Home)
            Spacer(modifier = Modifier.height(16.dp))
            StyledTextField(value = designation, onValueChange = { designation = it }, label = "Designation", icon = Icons.Default.Info)
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    scope.launch {
                        val newEmployee = EmployeeEntity(
                            name = name,
                            department = department,
                            role = designation,
                            rating = 5.0f 
                        )
                        db.employeeDao().insert(newEmployee)
                        onSave()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Gold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Employee", color = Slate)
            }
        }
    }
}

@Composable
fun ScreenContainer(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OffWhite)
            }
            Text(title, style = MaterialTheme.typography.headlineSmall, color = OffWhite)
        }
        Spacer(modifier = Modifier.height(16.dp))
        content()
    }
}

@Composable
fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = Gold) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = OffWhite,
            unfocusedTextColor = OffWhite,
            focusedContainerColor = LightSlate,
            unfocusedContainerColor = LightSlate,
            focusedBorderColor = Gold,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = Gold,
            focusedLabelColor = Gold,
            unfocusedLabelColor = LightGray
        ),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
    )
}
