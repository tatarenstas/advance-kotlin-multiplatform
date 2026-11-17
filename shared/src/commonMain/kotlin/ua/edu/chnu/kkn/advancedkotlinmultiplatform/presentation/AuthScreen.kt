package ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.jetbrains.compose.resources.stringResource
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.ui.ObserveEvents
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.Res
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.auth_caption
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.auth_hint
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.auth_title
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.password_label
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.sign_in
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.resources.username_label

@Composable
internal fun AuthScreen(
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val passwordFocus = remember { FocusRequester() }

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            AuthEvent.Authenticated -> onAuthenticated()
            is AuthEvent.ShowError -> scope.launch { snackbar.showSnackbar(event.message) }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        if (isTwoPaneLayout()) {
            AuthTwoPane(
                state = state,
                onAction = viewModel::onAction,
                passwordFocus = passwordFocus,
                modifier = Modifier.padding(padding),
            )
        } else {
            AuthSinglePane(
                state = state,
                onAction = viewModel::onAction,
                passwordFocus = passwordFocus,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun AuthSinglePane(
    state: AuthState,
    onAction: (AuthAction) -> Unit,
    passwordFocus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp)
            .widthIn(max = 460.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AuthHeading(centered = true)
        Spacer(Modifier.height(34.dp))
        AuthForm(state, onAction, passwordFocus)
        Spacer(Modifier.height(24.dp))
        SignInButton(state.isLoading, onClick = { onAction(AuthAction.Submit) }, Modifier.fillMaxWidth())
    }
}

@Composable
private fun AuthTwoPane(
    state: AuthState,
    onAction: (AuthAction) -> Unit,
    passwordFocus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxSize().systemBarsPadding()) {
        Column(
            modifier = Modifier
                .weight(0.46f)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(56.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            AuthHeading(centered = false, onContainer = true)
        }
        Box(
            modifier = Modifier
                .weight(0.54f)
                .fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .padding(56.dp),
            ) {
                Text(
                    text = stringResource(Res.string.auth_caption),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(Modifier.height(14.dp))
                AuthForm(state, onAction, passwordFocus)
                Spacer(Modifier.height(28.dp))
                SignInButton(state.isLoading, onClick = { onAction(AuthAction.Submit) })
            }
        }
    }
}

@Composable
private fun AuthHeading(centered: Boolean, onContainer: Boolean = false) {
    val color = if (onContainer) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onBackground
    val alignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    Column(horizontalAlignment = alignment) {
        Text(
            text = stringResource(Res.string.auth_caption),
            style = MaterialTheme.typography.labelLarge,
            color = if (onContainer) color.copy(alpha = 0.72f) else MaterialTheme.colorScheme.secondary,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.auth_title),
            style = MaterialTheme.typography.headlineLarge,
            color = color,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(Res.string.auth_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = color.copy(alpha = 0.68f),
        )
    }
}

@Composable
private fun AuthForm(
    state: AuthState,
    onAction: (AuthAction) -> Unit,
    passwordFocus: FocusRequester,
) {
    OutlinedTextField(
        value = state.username,
        onValueChange = { onAction(AuthAction.UsernameChanged(it)) },
        label = { Text(stringResource(Res.string.username_label)) },
        singleLine = true,
        isError = state.usernameError != null,
        supportingText = state.usernameError?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() }),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = state.password,
        onValueChange = { onAction(AuthAction.PasswordChanged(it)) },
        label = { Text(stringResource(Res.string.password_label)) },
        singleLine = true,
        isError = state.passwordError != null,
        supportingText = state.passwordError?.let { { Text(it) } },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Done,
            keyboardType = KeyboardType.Password,
        ),
        keyboardActions = KeyboardActions(onDone = { onAction(AuthAction.Submit) }),
        modifier = Modifier.fillMaxWidth().focusRequester(passwordFocus),
    )
}

@Composable
private fun SignInButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier.height(54.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.height(22.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Text(stringResource(Res.string.sign_in))
        }
    }
}
