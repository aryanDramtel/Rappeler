package com.nayra.rappeler

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast // Import Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext // Import LocalContext for Toast
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nayra.rappeler.ui.theme.RappelerTheme
import java.util.regex.Pattern

fun parseLatLngFromSharedText(text: String?): Pair<Double?, Double?> {
    if (text == null) {
        // println("Rappeler_Debug: Parsing text is null.") // Less verbose now
        return Pair(null, null)
    }
    // println("Rappeler_Debug: Parsing text: $text") // Less verbose

    val geoPattern = Pattern.compile("""geo:(-?\d+\.\d+),(-?\d+\.\d+)(?:\?q=.*)?""")
    var matcher = geoPattern.matcher(text)
    if (matcher.find()) {
        return Pair(matcher.group(1)?.toDoubleOrNull(), matcher.group(2)?.toDoubleOrNull())
    }

    val geoQueryPattern = Pattern.compile("""geo:(?:0,0)?\?q=(-?\d+\.\d+),(-?\d+\.\d+)(?:\(.*\)|%20.*)?""")
    matcher = geoQueryPattern.matcher(text)
    if (matcher.find()) {
        return Pair(matcher.group(1)?.toDoubleOrNull(), matcher.group(2)?.toDoubleOrNull())
    }

    val atPattern = Pattern.compile("""@(-?\d+\.\d+),(-?\d+\.\d+)""")
    matcher = atPattern.matcher(text)
    if (matcher.find()) {
        return Pair(matcher.group(1)?.toDoubleOrNull(), matcher.group(2)?.toDoubleOrNull())
    }

    val queryPattern = Pattern.compile("""[?&](?:query|q)=(-?\d+\.\d+),(-?\d+\.\d+)""")
    matcher = queryPattern.matcher(text)
    if (matcher.find()) {
        return Pair(matcher.group(1)?.toDoubleOrNull(), matcher.group(2)?.toDoubleOrNull())
    }

    val simplePattern = Pattern.compile("""^(-?\d+\.\d+),(-?\d+\.\d+)$""")
    matcher = simplePattern.matcher(text)
    if (matcher.find()) {
        return Pair(matcher.group(1)?.toDoubleOrNull(), matcher.group(2)?.toDoubleOrNull())
    }
    // println("Rappeler_Debug: No pattern matched for text: $text") // Less verbose
    return Pair(null, null)
}


object AppRoutes {
    const val REMINDER_LIST = "reminder_list"
    const val ADD_EDIT_REMINDER = "add_edit_reminder"
}

class MainActivity : ComponentActivity() {

    private var initialSharedLat: Double? = null
    private var initialSharedLng: Double? = null
    // New state to indicate if share action occurred, even if parsing fails
    private var isShareAction: Boolean = false
    private var sharedDataHandledThisInstance = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // println("Rappeler_Debug: MainActivity onCreate. Intent: $intent, Action: ${intent?.action}, Type: ${intent?.type}")
        handleIntent(intent)
        setContentValues()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // println("Rappeler_Debug: MainActivity onNewIntent. Intent: $intent, Action: ${intent.action}, Type: ${intent.type}")
        sharedDataHandledThisInstance = false
        isShareAction = false // Reset for new intent
        handleIntent(intent)
        setContentValues()
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            isShareAction = true // Mark that a share action initiated this
            if (sharedDataHandledThisInstance) {
                // println("Rappeler_Debug: Shared data already processed for this instance/flow.")
                return
            }

            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            val sharedSubject = intent.getStringExtra(Intent.EXTRA_SUBJECT)
            // println("Rappeler_Debug: Intent.EXTRA_TEXT: $sharedText")
            // println("Rappeler_Debug: Intent.EXTRA_SUBJECT: $sharedSubject")

            var (lat, lng) = parseLatLngFromSharedText(sharedText)
            if (lat == null || lng == null) {
                val (subjectLat, subjectLng) = parseLatLngFromSharedText(sharedSubject)
                lat = subjectLat
                lng = subjectLng
            }

            initialSharedLat = lat
            initialSharedLng = lng
            // println("Rappeler_Debug: Parsed from handleIntent: lat=$initialSharedLat, lng=$initialSharedLng")

            if (lat == null || lng == null) {
                // No need for a Toast here, AppNavigation will show it
            }
        } else {
            isShareAction = false
            // Clear any stale shared data if the intent isn't a share
            // initialSharedLat = null
            // initialSharedLng = null
        }
    }

    private fun setContentValues() {
        setContent {
            RappelerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // println("Rappeler_Debug: setContentValues. initialSharedLat=$initialSharedLat, initialSharedLng=$initialSharedLng, isShareAction=$isShareAction")
                    AppNavigation(
                        initialLat = initialSharedLat,
                        initialLng = initialSharedLng,
                        isShareAction = isShareAction, // Pass the flag
                        onSharedDataHandled = {
                            // println("Rappeler_Debug: onSharedDataHandled called. Setting sharedDataHandledThisInstance = true.")
                            sharedDataHandledThisInstance = true
                            initialSharedLat = null
                            initialSharedLng = null
                            isShareAction = false // Reset after handling
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    initialLat: Double?,
    initialLng: Double?,
    isShareAction: Boolean, // New parameter
    onSharedDataHandled: () -> Unit
) {
    val navController = rememberNavController()
    val reminderViewModel: ReminderViewModel = viewModel()
    val context = LocalContext.current // For Toast

    // println("Rappeler_Debug: AppNavigation composed. initialLat=$initialLat, initialLng=$initialLng, isShareAction=$isShareAction")

    LaunchedEffect(initialLat, initialLng, isShareAction) {
        // println("Rappeler_Debug: AppNavigation LaunchedEffect. initialLat=$initialLat, initialLng=$initialLng, isShareAction=$isShareAction")
        if (isShareAction) { // If it was a share action
            val latStr = initialLat?.toString()
            val lngStr = initialLng?.toString()

            // Navigate to AddEditReminder regardless of parsing success if it's a share action
            // Pass lat/lng as null if parsing failed
            navController.navigate(
                "${AppRoutes.ADD_EDIT_REMINDER}?sharedLat=${latStr ?: ""}&sharedLng=${lngStr ?: ""}"
            ) {
                launchSingleTop = true
            }

            if (initialLat == null || initialLng == null) {
                Toast.makeText(context, "Couldn't get coordinates from shared link. Please enter manually.", Toast.LENGTH_LONG).show()
            }
            onSharedDataHandled()
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.REMINDER_LIST
    ) {
        composable(AppRoutes.REMINDER_LIST) {
            ReminderListScreen(navController = navController, viewModel = reminderViewModel)
        }
        composable(
            route = "${AppRoutes.ADD_EDIT_REMINDER}?reminderId={reminderId}&sharedLat={sharedLat}&sharedLng={sharedLng}",
            arguments = listOf(
                navArgument("reminderId") { type = NavType.StringType; nullable = true },
                navArgument("sharedLat") { type = NavType.StringType; nullable = true },
                navArgument("sharedLng") { type = NavType.StringType; nullable = true }
            )
        ) { backStackEntry ->
            val sharedLat = backStackEntry.arguments?.getString("sharedLat").takeIf { !it.isNullOrEmpty() }
            val sharedLng = backStackEntry.arguments?.getString("sharedLng").takeIf { !it.isNullOrEmpty() }

            AddEditReminderScreen(
                navController = navController,
                viewModel = reminderViewModel,
                reminderId = backStackEntry.arguments?.getString("reminderId"),
                sharedLatString = sharedLat,
                sharedLngString = sharedLng
            )
        }
    }
}

// ReminderItem, ReminderListScreen, AddEditReminderScreen composables
// (Make sure to include the full, correct implementations from previous steps)
// ... (The rest of your MainActivity.kt code remains the same)
// --- The following are stubs for brevity, make sure you have the full implementations ---
@Composable
fun ReminderItem(reminder: Reminder, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = reminder.title, style = MaterialTheme.typography.titleMedium)
                reminder.notes?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = it, style = MaterialTheme.typography.bodySmall)
                }
                reminder.locationName?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "At: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (reminder.isActive) "Active" else "Inactive", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderListScreen(
    navController: NavController,
    viewModel: ReminderViewModel,
    modifier: Modifier = Modifier
) {
    val reminders = viewModel.reminders
    Scaffold(
        topBar = { TopAppBar(title = { Text("Rappeler") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(AppRoutes.ADD_EDIT_REMINDER) }) {
                Icon(Icons.Filled.Add, "Add new reminder")
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        if (reminders.isEmpty()) {
            Column(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) { Text("No reminders yet. Tap '+' to add one.") }
        } else {
            LazyColumn(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                items(reminders) { reminder ->
                    ReminderItem(reminder = reminder, onClick = {
                        navController.navigate("${AppRoutes.ADD_EDIT_REMINDER}?reminderId=${reminder.id}")
                    })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditReminderScreen(
    navController: NavController,
    viewModel: ReminderViewModel,
    reminderId: String?,
    sharedLatString: String?,
    sharedLngString: String?,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var latitudeString by remember { mutableStateOf("") }
    var longitudeString by remember { mutableStateOf("") }
    var locationName by remember { mutableStateOf("") }

    val isEditing = reminderId != null
    val screenTitle = if (isEditing) "Edit Reminder" else "Add Reminder"
    // isShared is true if either sharedLatString or sharedLngString has come through the nav args
    // (even if empty string from the navigation construction, it indicates share attempt)
    val isAttemptedShare = sharedLatString != null || sharedLngString != null
    val hasSharedCoords = !sharedLatString.isNullOrEmpty() && !sharedLngString.isNullOrEmpty()


    LaunchedEffect(key1 = reminderId, key2 = sharedLatString, key3 = sharedLngString) {
        if (isEditing) {
            viewModel.getReminderById(reminderId!!)?.let { reminder ->
                title = reminder.title
                notes = reminder.notes ?: ""
                latitudeString = reminder.latitude?.toString() ?: ""
                longitudeString = reminder.longitude?.toString() ?: ""
                locationName = reminder.locationName ?: ""
            }
        } else if (hasSharedCoords) { // If we actually got coordinates
            title = ""
            notes = ""
            latitudeString = sharedLatString!!
            longitudeString = sharedLngString!!
            locationName = ""
        } else if (isAttemptedShare) { // Share happened, but no coords (or only one)
            title = ""
            notes = ""
            latitudeString = sharedLatString ?: ""
            longitudeString = sharedLngString ?: ""
            locationName = ""
        }
        else { // New reminder, not from share
            title = ""
            notes = ""
            latitudeString = ""
            longitudeString = ""
            locationName = ""
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(screenTitle) }) },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (Optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Location (Optional)", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(value = locationName, onValueChange = { locationName = it }, label = { Text("Location Name (e.g., Home, Work)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = latitudeString, onValueChange = { latitudeString = it }, label = { Text("Latitude") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = longitudeString, onValueChange = { longitudeString = it }, label = { Text("Longitude") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    if (title.isNotBlank() || isAttemptedShare) {
                        val currentLatitude = latitudeString.toDoubleOrNull()
                        val currentLongitude = longitudeString.toDoubleOrNull()
                        val finalTitle = if (title.isBlank() && isAttemptedShare && !isEditing) "Shared Location Reminder" else title

                        if (isEditing) {
                            viewModel.updateReminder(reminderId!!, finalTitle, notes.ifBlank { null }, currentLatitude, currentLongitude, locationName.ifBlank { null })
                        } else {
                            viewModel.addReminder(finalTitle, notes.ifBlank { null }, currentLatitude, currentLongitude, locationName.ifBlank { null })
                        }
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save Reminder") }
        }
    }
}

// --- Previews ---
@Preview(showBackground = true)
@Composable
fun ReminderListScreenPreview() { RappelerTheme { ReminderListScreen(rememberNavController(), viewModel()) } }
@Preview(showBackground = true)
@Composable
fun ReminderItemPreview() { RappelerTheme { ReminderItem(Reminder(title="Preview", notes="Notes"), {}) } }
@Preview(showBackground = true, name = "Add Reminder")
@Composable
fun AddReminderScreenPreview() { RappelerTheme { AddEditReminderScreen(rememberNavController(), viewModel(), null, null, null) } }
@Preview(showBackground = true, name = "Add Reminder Shared Failed Parse")
@Composable
fun AddReminderScreenSharedFailedPreview() { RappelerTheme { AddEditReminderScreen(rememberNavController(), viewModel(), null, "", "") } } // Simulates failed parse but share action
@Preview(showBackground = true, name = "Edit Reminder")
@Composable
fun EditReminderScreenPreview() { RappelerTheme { AddEditReminderScreen(rememberNavController(), viewModel(), "dummyId", null, null) } }

