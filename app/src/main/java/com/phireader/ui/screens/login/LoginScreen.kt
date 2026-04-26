package com.phireader.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.phireader.domain.repository.ReadingRepository

@Composable
fun LoginScreen(
    repository: ReadingRepository,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val viewModel = remember { LoginViewModel(repository) }
    val state by viewModel.loginState.collectAsState()
    
    var isRegisterMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state is LoginState.Success) {
            onSuccess()
        }
    }

    Surface(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TopAppBar(title = { Text(if (isRegisterMode) "Create Account" else "Login") }, navigationIcon = null)
            
            if (isRegisterMode) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Email)
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation()
            )
            
            Button(
                onClick = {
                    if (isRegisterMode) {
                        viewModel.register(email.trim(), password.trim(), name.trim())
                    } else {
                        viewModel.login(email.trim(), password.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = state !is LoginState.Loading
            ) {
                Text(if (isRegisterMode) "Register" else "Sign In")
            }
            
            TextButton(
                onClick = { isRegisterMode = !isRegisterMode },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isRegisterMode) "Already have an account? Sign In" else "Don't have an account? Create one")
            }

            if (!isRegisterMode) {
                TextButton(onClick = { viewModel.continueAsGuest() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Continue as guest")
                }
            }
            
            when (state) {
                is LoginState.Loading -> Text(if (isRegisterMode) "Creating account…" else "Signing in…", style = MaterialTheme.typography.body2)
                is LoginState.Error -> Text((state as LoginState.Error).message, color = MaterialTheme.colors.error)
                else -> {}
            }
            
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth(), enabled = state !is LoginState.Loading) {
                Text("Back")
            }
        }
    }
}
