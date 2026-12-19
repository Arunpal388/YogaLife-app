package com.example.presentation.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LocalAppPreferences
import com.example.domain.models.ManagedContent
import com.example.domain.models.PracticeReminder
import com.example.domain.models.UserProfile
import com.example.localization.LocalAppStrings
import com.example.localization.SupportedLanguages
import com.example.notifications.ReminderNotificationHelper
import com.example.presentation.components.EmptyStateCard
import com.example.presentation.components.WellnessImage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    profile: UserProfile?,
    localPrefs: LocalAppPreferences,
    isAdmin: Boolean,
    onUpdateLevel: (String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenReminders: () -> Unit,
    onOpenPersonalized: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val strings = LocalAppStrings.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showLegalDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val currentLang = remember(localPrefs.languageCode) {
        SupportedLanguages.firstOrNull { it.code == localPrefs.languageCode } ?: SupportedLanguages.first()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(strings.navProfile, style = MaterialTheme.typography.headlineLarge)
        }

        // User Profile Header Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WellnessImage(
                        fallbackRes = R.drawable.img_launcher_yoga_1797593603094,
                        imageUrl = profile?.photoUrl,
                        contentDescription = "Profile avatar",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { "Yoga Practitioner" } ?: "Yoga Practitioner",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (!profile?.email.isNullOrBlank()) {
                            Text(
                                text = profile?.email ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${profile?.experienceLevel ?: "BEGINNER"} • ${profile?.dailyMinutesGoal ?: 20} min/day",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Experience Level Quick Selector
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.experienceLevel, style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("BEGINNER" to strings.beginner, "INTERMEDIATE" to strings.intermediate, "ADVANCED" to strings.advanced)
                            .forEach { (key, label) ->
                                FilterChip(
                                    selected = (profile?.experienceLevel ?: "BEGINNER") == key,
                                    onClick = { onUpdateLevel(key) },
                                    label = { Text(label) }
                                )
                            }
                    }
                }
            }
        }

        // Preferences & Settings Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    SettingsActionRow(
                        icon = Icons.Filled.Language,
                        title = strings.language,
                        subtitle = "${currentLang.nativeName} (${currentLang.englishName})",
                        tag = "settings_language_row",
                        onClick = { showLanguageDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsToggleRow(
                        icon = Icons.Filled.DarkMode,
                        title = strings.darkMode,
                        checked = localPrefs.darkMode,
                        tag = "settings_dark_mode_switch",
                        onCheckedChange = onToggleDarkMode
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsToggleRow(
                        icon = Icons.Filled.VolumeUp,
                        title = "Meditation & Timer Chimes",
                        checked = localPrefs.soundEnabled,
                        tag = "settings_sound_switch",
                        onCheckedChange = onToggleSound
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsActionRow(
                        icon = Icons.Filled.NotificationsActive,
                        title = strings.reminders,
                        subtitle = "Daily yoga, meditation & hydration schedules",
                        tag = "settings_reminders_row",
                        onClick = onOpenReminders
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsActionRow(
                        icon = Icons.Filled.SelfImprovement,
                        title = strings.personalizedPlan,
                        subtitle = "Update daily duration, goals & preferred time",
                        tag = "settings_personalized_row",
                        onClick = onOpenPersonalized
                    )
                    if (isAdmin) {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsActionRow(
                            icon = Icons.Filled.AdminPanelSettings,
                            title = strings.adminPanel,
                            subtitle = "Manage yoga sessions, poses, challenges & articles",
                            tag = "settings_admin_row",
                            onClick = onOpenAdmin
                        )
                    }
                }
            }
        }

        // Legal & About Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    SettingsActionRow(
                        icon = Icons.Filled.Policy,
                        title = strings.privacyPolicy,
                        subtitle = "How YogaLife protects your data",
                        tag = "settings_privacy_row",
                        onClick = {
                            showLegalDialog = strings.privacyPolicy to
                                "YogaLife stores your profile, practice logs, favorites, challenge progress, and reminders privately under your authenticated account in Cloud Firestore. We never sell personal data or share your profile with other users. You can delete your stored account data at any time from Profile."
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsActionRow(
                        icon = Icons.Filled.Info,
                        title = strings.termsConditions,
                        subtitle = "Safe wellness usage guidelines",
                        tag = "settings_terms_row",
                        onClick = {
                            showLegalDialog = strings.termsConditions to
                                "YogaLife provides general yoga, breathing, meditation, and lifestyle education for everyday wellness. Always move within a comfortable range, stop immediately if you feel sharp pain or dizziness, and consult a qualified healthcare professional for medical questions."
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsActionRow(
                        icon = Icons.Filled.Info,
                        title = strings.aboutYogaLife,
                        subtitle = "YogaLife v1.0 • 12 Languages",
                        tag = "settings_about_row",
                        onClick = {
                            showLegalDialog = strings.aboutYogaLife to
                                "YogaLife is your all-in-one sanctuary for Hatha, Vinyasa, Ashtanga, and Restorative yoga, 12+ classic asanas, guided singing-bowl meditation, safe pranayama breathing, structured challenges, and balanced wellness habits."
                        }
                    )
                }
            }
        }

        // Sign Out & Account Deletion
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.signOut)
                }
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("delete_account_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.deleteAccount)
                }
            }
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Choose Language (12)") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(SupportedLanguages, key = { it.code }) { lang ->
                        val selected = lang.code == localPrefs.languageCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectLanguage(lang.code)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(lang.nativeName, style = MaterialTheme.typography.titleMedium)
                                Text(lang.englishName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
            }
        )
    }

    showLegalDialog?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { showLegalDialog = null },
            title = { Text(title) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { showLegalDialog = null }) { Text("Got It") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Account Data?") },
            text = {
                Text("This permanently deletes your YogaLife profile, practice history, favorites, challenge progress, and reminders, and signs you out.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete & Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(
    reminders: List<PracticeReminder>,
    onBack: () -> Unit,
    onCreateReminder: (title: String, type: String, hour: Int, minute: Int) -> Unit,
    onToggleReminder: (PracticeReminder, Boolean) -> Unit,
    onDeleteReminder: (PracticeReminder) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf("Morning Yoga Flow") }
    var type by remember { mutableStateOf("YOGA") }
    var hour by remember { mutableIntStateOf(7) }
    var minute by remember { mutableIntStateOf(0) }
    var permissionGranted by remember { mutableStateOf(Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (granted) {
            ReminderNotificationHelper.showNotification(
                context,
                "YogaLife Reminders Enabled",
                "You'll receive calm daily nudges for your scheduled practices."
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.reminders) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reminders_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Create Daily Reminder", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Reminder Label") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reminder_title_input")
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("YOGA", "MEDITATION", "CHALLENGE", "HYDRATION").forEach { t ->
                                FilterChip(
                                    selected = type == t,
                                    onClick = { type = t },
                                    label = { Text(t.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Time: %02d:%02d".format(hour, minute),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { hour = (hour + 1) % 24 }) { Text("+1 Hr") }
                                OutlinedButton(onClick = { minute = (minute + 15) % 60 }) { Text("+15m") }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    onCreateReminder(title, type, hour, minute)
                                    ReminderNotificationHelper.scheduleDailyReminder(
                                        context,
                                        title.hashCode(),
                                        title,
                                        hour,
                                        minute
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_reminder_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Reminder")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        ReminderNotificationHelper.showNotification(
                                            context,
                                            "YogaLife Practice Time",
                                            "Take a mindful breath and unroll your mat."
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Test")
                            }
                        }
                    }
                }
            }

            if (reminders.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No Reminders Scheduled",
                        subtitle = "Add a gentle morning yoga, meditation, or hydration reminder above."
                    )
                }
            } else {
                items(reminders, key = { it.id }) { rem ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rem.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${rem.reminderType} • %02d:%02d daily".format(rem.hour.toInt(), rem.minute.toInt()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = rem.enabled,
                                onCheckedChange = { enabled ->
                                    onToggleReminder(rem, enabled)
                                    if (enabled) {
                                        ReminderNotificationHelper.scheduleDailyReminder(
                                            context, rem.id.hashCode(), rem.title, rem.hour.toInt(), rem.minute.toInt()
                                        )
                                    } else {
                                        ReminderNotificationHelper.cancelReminder(context, rem.id.hashCode())
                                    }
                                }
                            )
                            IconButton(
                                onClick = {
                                    ReminderNotificationHelper.cancelReminder(context, rem.id.hashCode())
                                    onDeleteReminder(rem)
                                }
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete reminder", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminContentScreen(
    isAdmin: Boolean,
    managedItems: List<ManagedContent>,
    onBack: () -> Unit,
    onCreateContent: (
        contentType: String,
        title: String,
        subtitle: String,
        category: String,
        difficulty: String,
        durationMinutes: Int,
        description: String,
        stepsRaw: String,
        benefitsRaw: String,
        precautionsRaw: String,
        imageUrl: String?,
        videoUrl: String?,
        published: Boolean
    ) -> Unit,
    onTogglePublish: (String, Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    var contentType by remember { mutableStateOf("YOGA_SESSION") }
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Morning Yoga") }
    var difficulty by remember { mutableStateOf("BEGINNER") }
    var durationText by remember { mutableStateOf("15") }
    var description by remember { mutableStateOf("") }
    var stepsRaw by remember { mutableStateOf("") }
    var benefitsRaw by remember { mutableStateOf("") }
    var precautionsRaw by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("") }
    var publishImmediately by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Content Studio") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!isAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    title = "Admin Role Required",
                    subtitle = "Content publishing is restricted to verified administrators by Firebase security rules."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Add New Catalog Content", style = MaterialTheme.typography.titleLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("YOGA_SESSION", "ASANA", "MEDITATION", "CHALLENGE", "ARTICLE", "CATEGORY").forEach { t ->
                                    FilterChip(
                                        selected = contentType == t,
                                        onClick = { contentType = t },
                                        label = { Text(t.replace("_", " ")) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Title (required)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_title_input")
                            )
                            OutlinedTextField(
                                value = subtitle,
                                onValueChange = { subtitle = it },
                                label = { Text("Subtitle / Sanskrit or Hindi Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = category,
                                    onValueChange = { category = it },
                                    label = { Text("Category") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = durationText,
                                    onValueChange = { durationText = it.filter { ch -> ch.isDigit() }.take(3) },
                                    label = { Text("Min / Days") },
                                    singleLine = true,
                                    modifier = Modifier.width(104.dp)
                                )
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("BEGINNER", "INTERMEDIATE", "ADVANCED").forEach { lv ->
                                    FilterChip(
                                        selected = difficulty == lv,
                                        onClick = { difficulty = lv },
                                        label = { Text(lv) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Description") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = stepsRaw,
                                onValueChange = { stepsRaw = it },
                                label = { Text("Steps (one per line)") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = benefitsRaw,
                                onValueChange = { benefitsRaw = it },
                                label = { Text("Benefits (one per line)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = precautionsRaw,
                                onValueChange = { precautionsRaw = it },
                                label = { Text("Precautions (one per line)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = imageUrl,
                                onValueChange = { imageUrl = it },
                                label = { Text("Image URL (optional https://...)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = videoUrl,
                                onValueChange = { videoUrl = it },
                                label = { Text("Video URL (optional https://...)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Publish immediately", style = MaterialTheme.typography.titleSmall)
                                Switch(checked = publishImmediately, onCheckedChange = { publishImmediately = it })
                            }
                            Button(
                                onClick = {
                                    onCreateContent(
                                        contentType,
                                        title,
                                        subtitle,
                                        category,
                                        difficulty,
                                        durationText.toIntOrNull() ?: 15,
                                        description.ifBlank { "Guided wellness content created in Admin Studio." },
                                        stepsRaw,
                                        benefitsRaw,
                                        precautionsRaw,
                                        imageUrl.ifBlank { null },
                                        videoUrl.ifBlank { null },
                                        publishImmediately
                                    )
                                    title = ""
                                    subtitle = ""
                                    description = ""
                                    stepsRaw = ""
                                    benefitsRaw = ""
                                    precautionsRaw = ""
                                    imageUrl = ""
                                    videoUrl = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("admin_publish_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(if (publishImmediately) "Publish Content" else "Save Draft")
                            }
                        }
                    }
                }

                item {
                    Text("Managed Cloud Content (${managedItems.size})", style = MaterialTheme.typography.titleLarge)
                }

                if (managedItems.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Custom Cloud Content Yet",
                            subtitle = "Items you publish above sync in real time to all YogaLife users."
                        )
                    }
                } else {
                    items(managedItems, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${item.contentType} • ${item.category} • ${if (item.published) "Published" else "Draft"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = item.published,
                                    onCheckedChange = { onTogglePublish(item.id, it) }
                                )
                                IconButton(onClick = { onDelete(item.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete managed content", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
