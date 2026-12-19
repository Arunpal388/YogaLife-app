package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.LocalAppPreferences
import com.example.data.local.PreferencesManager
import com.example.data.local.YogaLifeDatabase
import com.example.data.repository.YogaCloudRepository
import com.example.localization.LocalAppStrings
import com.example.localization.stringsForLanguage
import com.example.navigation.YogaLifeAppShell
import com.example.notifications.ReminderNotificationHelper
import com.example.presentation.YogaLifeViewModel
import com.example.presentation.auth.AuthOnboardingScreen
import com.example.presentation.auth.SplashScreen
import com.example.ui.theme.YogaLifeTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderNotificationHelper.ensureChannel(this)
        setContent {
            YogaLifeRoot()
        }
    }
}

@Composable
private fun YogaLifeRoot() {
    val context = LocalContext.current
    val preferencesManager = remember(context) { PreferencesManager(context.applicationContext) }
    val localPrefs by preferencesManager.preferencesFlow.collectAsStateWithLifecycle(initialValue = LocalAppPreferences())

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val strings = remember(localPrefs.languageCode) { stringsForLanguage(localPrefs.languageCode) }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        YogaLifeTheme(darkTheme = localPrefs.darkMode) {
            if (showSplash) {
                SplashScreen(onFinished = { showSplash = false })
            } else {
                val user = currentUser
                if (user == null) {
                    AuthOnboardingScreen(
                        onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                    )
                } else {
                    val uid = user.uid
                    key(uid) {
                        val yogaViewModel: YogaLifeViewModel = viewModel(
                            key = uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY]) {
                                        "APPLICATION_KEY missing from CreationExtras"
                                    }
                                    val databaseId = app.getString(R.string.firestore_database_id)
                                    val firestore = FirebaseFirestore.getInstance(databaseId)
                                    val roomDb = YogaLifeDatabase.getInstance(app)
                                    val repo = YogaCloudRepository(firestore, roomDb)
                                    YogaLifeViewModel(
                                        repository = repo,
                                        preferencesManager = PreferencesManager(app),
                                        currentUserId = uid
                                    )
                                }
                            }
                        )
                        YogaLifeAppShell(viewModel = yogaViewModel)
                    }
                }
            }
        }
    }
}
