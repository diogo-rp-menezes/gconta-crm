package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.LocalNotificationHelper
import com.example.core.LocalizationProvider
import com.example.core.UserPreferencesStore
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.data.repository.CrmRepository
import com.example.data.remote.AsaasFunctionsClient
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainShellScreen
import com.example.ui.theme.GContaTheme
import com.example.ui.viewmodel.CrmViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            LocalNotificationHelper.ensureChannelDefault(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Step 1: Configure App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)
        LocalNotificationHelper.ensureChannelDefault(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        enableEdgeToEdge()
        setContent {
            GContaAppRoot()
        }
    }
}

@Composable
fun GContaAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsStore = remember(context) { UserPreferencesStore(context.applicationContext) }
    val currentLanguage by prefsStore.preferredLanguage.collectAsStateWithLifecycle(initialValue = "pt")
    val currentDarkMode by prefsStore.darkMode.collectAsStateWithLifecycle(initialValue = "system")
    val strings = remember(currentLanguage) { LocalizationProvider.forLanguage(currentLanguage) }

    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    GContaTheme(darkModePreference = currentDarkMode) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                strings = strings,
                currentLanguage = currentLanguage,
                onLanguageSelected = { lang ->
                    scope.launch { prefsStore.setLanguage(lang) }
                },
                onAuthSuccess = {}
            )
        } else {
            val uid = user.uid
            val email = user.email.orEmpty()
            key(uid) {
                val crmViewModel: CrmViewModel = viewModel(
                    key = uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val databaseId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(databaseId)
                            val emulatorHost = BuildConfig.FIREBASE_EMULATOR_HOST
                            if (BuildConfig.DEBUG && emulatorHost.isNotBlank()) {
                                auth.useEmulator(emulatorHost, 9099)
                                db.useEmulator(emulatorHost, 8085)
                                FirebaseFunctions.getInstance("us-central1").useEmulator(emulatorHost, 5001)
                            }
                            CrmViewModel(
                                context = app,
                                repository = CrmRepository(db),
                                prefsStore = UserPreferencesStore(app),
                                asaasFunctions = AsaasFunctionsClient(),
                                currentUserId = uid,
                                currentUserEmail = email
                            )
                        }
                    }
                )
                MainShellScreen(
                    strings = strings,
                    crmViewModel = crmViewModel,
                    onSignedOut = {}
                )
            }
        }
    }
}
