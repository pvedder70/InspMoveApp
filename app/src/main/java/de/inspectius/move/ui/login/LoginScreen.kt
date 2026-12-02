package de.inspectius.move.ui.login

import de.inspectius.move.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// TODO: aus Konfiguration / Auswahl beziehen statt hart zu codieren
private const val DEFAULT_COMPANY_ID = 1

@Composable
fun LoginScreen(vm: LoginViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LoginContent(
        state = state,
        onLogin = { user, pass -> vm.login(user, pass, DEFAULT_COMPANY_ID) },
    )
}

/** Zustandslos bezüglich ViewModel -> previewbar und testbar. */
@Composable
fun LoginContent(
    state: LoginUiState,
    onLogin: (username: String, password: String) -> Unit,
) {
   // Surface(Modifier.fillMaxSize(), color = colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (maxWidth > maxHeight) {
                // Querformat (z. B. 854x480): zweigeteilt
                Row(Modifier.fillMaxSize()) {
                    BrandPanel(Modifier
                        .weight(0.42f)
                        .fillMaxHeight())
                    Box(
                        Modifier
                            .weight(0.58f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        LoginForm(state, onLogin, Modifier
                            .widthIn(max = 380.dp)
                            .padding(horizontal = 32.dp))
                    }
                }
            } else {
                // Hochformat: Branding oben, Formular darunter
                Column(Modifier.fillMaxSize()) {
                    BrandPanel(Modifier
                        .fillMaxWidth()
                        .height(200.dp))
                    Box(Modifier
                        .weight(1f)
                        .fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LoginForm(state, onLogin, Modifier
                            .widthIn(max = 420.dp)
                            .padding(24.dp))
                    }
                }
            }
        }
    //}
}

@Composable
private fun BrandPanel(modifier: Modifier = Modifier) {
    val scheme = colorScheme
    Box(
        modifier.background(Brush.linearGradient(listOf(scheme.tertiary,scheme.primary))),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = scheme.onPrimary.copy(alpha = 0.16f),
                modifier = Modifier.size(72.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(36.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Willkommen zurück",
                style = MaterialTheme.typography.headlineMedium,
                color = scheme.onPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Melde dich an, um fortzufahren",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onPrimary.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LoginForm(
    state: LoginUiState,
    onLogin: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var username by rememberSaveable { mutableStateOf("admin") }
    var password by rememberSaveable { mutableStateOf("a12345") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val canSubmit = !state.isLoading && username.isNotBlank() && password.isNotBlank()
    val submit = {
        if (canSubmit) {
            focusManager.clearFocus()
            onLogin(username, password)
        }
    }
    val fieldShape = RoundedCornerShape(12.dp)

    Column(
        modifier
            .semantics{ contentDescription = "hf_no_number"}
            .verticalScroll(rememberScrollState()) // wichtig bei nur 480 px Höhe + Tastatur
            .imePadding()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Anmelden", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(R.string.user_name)) },
            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = stringResource(R.string.enter_user)) },
            singleLine = true,
            enabled = !state.isLoading,
            shape = fieldShape,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password)) },

            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = stringResource(R.string.enter_password)) },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (passwordVisible) "Passwort verbergen" else "Passwort anzeigen",
                    )
                }
            },
            singleLine = true,
            enabled = !state.isLoading,
            shape = fieldShape,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier.fillMaxWidth(),
        )

        AnimatedVisibility(visible = state.error != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    state.error.orEmpty(),
                    color = colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Button(
            onClick = { submit() },
            enabled = canSubmit,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = colorScheme.onPrimary,
                )
            } else {
                Text("Anmelden")
            }
        }
    }
}

@Preview(name = "854x480", widthDp = 854, heightDp = 480)
@Composable
private fun LoginPreview() {
    MaterialTheme { LoginContent(LoginUiState(error = "Benutzername oder Passwort falsch"), { _, _ -> }) }
}

@Preview(name = "Laden", widthDp = 854, heightDp = 480)
@Composable
private fun LoginLoadingPreview() {
    MaterialTheme { LoginContent(LoginUiState(isLoading = true), { _, _ -> }) }
}