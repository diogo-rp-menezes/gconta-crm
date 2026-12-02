package br.com.gconta.crm.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import br.com.gconta.crm.BuildConfig
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import br.com.gconta.crm.R
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.attemptAutoSignIn
import br.com.gconta.crm.core.onGoogleSignInClicked
import br.com.gconta.crm.ui.components.BentoCard
import com.google.firebase.auth.MultiFactorResolver
import com.google.firebase.auth.TotpMultiFactorGenerator
import com.google.firebase.auth.TotpMultiFactorInfo
import com.google.firebase.Timestamp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun AuthScreen(
    strings: AppStrings,
    currentLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var mfaResolver by remember { mutableStateOf<MultiFactorResolver?>(null) }
    var mfaCode by remember { mutableStateOf("") }
    var mfaLoading by remember { mutableStateOf(false) }
    val localEmulator = BuildConfig.DEBUG && BuildConfig.FIREBASE_EMULATOR_HOST.isNotBlank()

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope,
            onMfaRequired = { resolver -> mfaResolver = resolver }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                )
            )
            .systemBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalance,
                                contentDescription = strings.appTitle,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.appSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("pt" to "PT", "en" to "EN", "es" to "ES").forEach { (code, label) ->
                        FilterChip(
                            selected = currentLanguage == code,
                            onClick = { onLanguageSelected(code) },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("auth_lang_$code")
                        )
                    }
                }
            }

            Image(
                painter = painterResource(id = R.drawable.img_crm_hero_banner),
                contentDescription = strings.signInTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.signInTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.signInSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (mfaResolver != null) {
                        Text(strings.twoFactorChallengeTitle, style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = mfaCode,
                            onValueChange = { value ->
                                if (value.length <= 6 && value.all(Char::isDigit)) {
                                    mfaCode = value
                                    errorMessage = null
                                }
                            },
                            label = { Text(strings.enter6DigitCode) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("firebase_mfa_code_input")
                        )
                        Button(
                            onClick = {
                                val resolver = mfaResolver ?: return@Button
                                val hint = resolver.hints.filterIsInstance<TotpMultiFactorInfo>().firstOrNull()
                                if (hint == null) {
                                    errorMessage = "No TOTP factor is enrolled on this account."
                                    return@Button
                                }
                                mfaLoading = true
                                scope.launch {
                                    try {
                                        val assertion = TotpMultiFactorGenerator.getAssertionForSignIn(hint.uid, mfaCode)
                                        resolver.resolveSignIn(assertion).await()
                                        mfaResolver = null
                                        mfaCode = ""
                                        onAuthSuccess()
                                    } catch (error: Exception) {
                                        errorMessage = strings.twoFactorInvalidCode
                                    } finally {
                                        mfaLoading = false
                                    }
                                }
                            },
                            enabled = mfaCode.length == 6 && !mfaLoading,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("firebase_mfa_verify_button")
                        ) {
                            if (mfaLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            else Text(strings.verify2faCode)
                        }
                        OutlinedButton(
                            onClick = {
                                mfaResolver = null
                                mfaCode = ""
                                errorMessage = null
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) { Text(strings.cancelLabel) }
                    } else if (localEmulator) {
                        var localEmail by remember { mutableStateOf("admin@local.test") }
                        var localPassword by remember { mutableStateOf("localdev123") }
                        OutlinedTextField(
                            value = localEmail,
                            onValueChange = { localEmail = it },
                            label = { Text("E-mail local") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("local_auth_email")
                        )
                        OutlinedTextField(
                            value = localPassword,
                            onValueChange = { localPassword = it },
                            label = { Text("Senha local") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("local_auth_password")
                        )
                        Button(
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    errorMessage = null
                                    try {
                                        val auth = Firebase.auth
                                        val result = try {
                                            auth.signInWithEmailAndPassword(localEmail.trim(), localPassword).await()
                                        } catch (_: Exception) {
                                            auth.createUserWithEmailAndPassword(localEmail.trim(), localPassword).await()
                                        }
                                        val user = result.user ?: error("NÃ£o foi possÃ­vel criar a sessÃ£o local.")
                                        val profileRef = FirebaseFirestore.getInstance(
                                            context.getString(R.string.firestore_database_id)
                                        ).collection("users").document(user.uid)
                                        val existing = profileRef.get().await()
                                        if (!existing.exists()) {
                                            profileRef.set(mapOf(
                                                "userId" to user.uid,
                                                "email" to localEmail.trim(),
                                                "displayName" to "Conta DemonstraÃ§Ã£o Local",
                                                "role" to "ADMIN",
                                                "active" to true,
                                                "twoFactorEnabled" to false,
                                                "emulatorTestUser" to true,
                                                "lgpdConsentAccepted" to true,
                                                "preferredLanguage" to currentLanguage,
                                                "darkMode" to "system",
                                                "createdAt" to FieldValue.serverTimestamp(),
                                                "updatedAt" to FieldValue.serverTimestamp()
                                            )).await()
                                        } else if (existing.getBoolean("emulatorTestUser") == true && existing.getString("role") != "ADMIN") {
                                            profileRef.update(
                                                mapOf(
                                                    "role" to "ADMIN",
                                                    "active" to true,
                                                    "displayName" to "Conta DemonstraÃ§Ã£o Local",
                                                    "updatedAt" to FieldValue.serverTimestamp()
                                                )
                                            ).await()
                                        }
                                        onAuthSuccess()
                                    } catch (error: Exception) {
                                        errorMessage = error.localizedMessage ?: "Falha na autenticaÃ§Ã£o local."
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            },
                            enabled = !isLoading && localEmail.contains("@") && localPassword.length >= 6,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("local_auth_button")
                        ) {
                            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            else Text("Entrar no modo local")
                        }
                    } else Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                },
                                onMfaRequired = { resolver ->
                                    isLoading = false
                                    mfaResolver = resolver
                                }
                            )
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = strings.signInWithGoogle,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.privacyNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TwoFactorChallengeScreen(
    strings: AppStrings,
    userEmail: String,
    onVerifyCode: (String) -> Boolean,
    onSignOut: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var invalidError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        BentoCard(modifier = Modifier.widthIn(max = 460.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = strings.twoFactorChallengeTitle,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = strings.twoFactorChallengeTitle,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = code,
                    onValueChange = {
                        if (it.length <= 6 && it.all { ch -> ch.isDigit() }) {
                            code = it
                            invalidError = false
                        }
                    },
                    label = { Text(strings.enter6DigitCode) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = invalidError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("two_factor_challenge_input")
                )

                if (invalidError) {
                    Text(
                        text = strings.twoFactorInvalidCode,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = {
                        if (!onVerifyCode(code)) {
                            invalidError = true
                        }
                    },
                    enabled = code.length == 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("two_factor_verify_button")
                ) {
                    Text(strings.verify2faCode)
                }

                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("two_factor_sign_out_button")
                ) {
                    Text(strings.signOutLabel)
                }
            }
        }
    }
}

@Composable
fun AccountSuspendedScreen(
    strings: AppStrings,
    userEmail: String,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        BentoCard(modifier = Modifier.widthIn(max = 460.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = strings.accountSuspendedTitle,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = strings.accountSuspendedTitle,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = strings.accountSuspendedBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("suspended_sign_out_button")
                ) {
                    Text(strings.signOutLabel)
                }
            }
        }
    }
}
