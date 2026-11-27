package com.nicolasbernal.codebase.ui.screens.student

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.nicolasbernal.codebase.R
import com.nicolasbernal.codebase.data.Cloud
import com.nicolasbernal.codebase.data.UserRole
import com.nicolasbernal.codebase.ui.components.ByteMascot
import com.nicolasbernal.codebase.ui.components.PrimaryButton
import com.nicolasbernal.codebase.ui.components.SecondaryButton
import com.nicolasbernal.codebase.ui.components.showToast
import com.nicolasbernal.codebase.ui.theme.ErrorRed
import com.nicolasbernal.codebase.ui.theme.GreenLight
import com.nicolasbernal.codebase.ui.theme.GreenPrimary
import com.nicolasbernal.codebase.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
// pantalla 2: iniciar sesión o crear cuenta (correo o Google)
fun LoginScreen(onLoggedIn: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // estados de los campos del formulario
    var role by remember { mutableStateOf(UserRole.STUDENT) }
    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    // resultado de Firebase: null = bien
    fun finish(err: String?) {
        loading = false
        if (err == null) onLoggedIn() else error = err
    }

    fun submit() {
        if (email.isBlank() || password.isBlank() || (isRegister && name.isBlank())) {
            error = "Completa todos los campos."
            return
        }
        if (isRegister && password.length < 6) {
            error = "La contraseña debe tener mínimo 6 caracteres."
            return
        }
        error = null
        loading = true
        if (isRegister) Cloud.register(name.trim(), email.trim(), password, role) { finish(it) }
        else Cloud.login(email.trim(), password) { finish(it) }
    }

    fun googleSignIn() {
        error = null
        loading = true
        scope.launch {
            try {
                val option = GetSignInWithGoogleOption.Builder(context.getString(R.string.default_web_client_id)).build()
                val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
                val result = CredentialManager.create(context).getCredential(context, request)
                val cred = result.credential
                if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    Cloud.loginWithGoogle(token, role) { finish(it) }
                } else {
                    loading = false
                    error = "No se pudo leer la cuenta de Google."
                }
            } catch (e: GetCredentialException) {
                loading = false
                showToast(context, "Inicio con Google cancelado o no disponible")
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (isRegister) "Crea tu cuenta" else "Inicia sesión",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            ByteMascot(mascotSize = 64.dp)
        }

        // el rol solo se usa al crear una cuenta nueva (las existentes conservan el suyo)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoleChip("Soy Estudiante", role == UserRole.STUDENT, { role = UserRole.STUDENT }, Modifier.weight(1f))
            RoleChip("Soy Profesor", role == UserRole.TEACHER, { role = UserRole.TEACHER }, Modifier.weight(1f))
        }

        if (isRegister) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        error?.let { Text(it, color = ErrorRed, fontSize = 13.sp) }

        PrimaryButton(
            if (loading) "CARGANDO..." else if (isRegister) "CREAR CUENTA" else "INGRESAR",
            onClick = { if (!loading) submit() },
            enabled = !loading,
        )

        // alternar entre entrar y registrarse
        Text(
            if (isRegister) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Crea una",
            color = GreenPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable { isRegister = !isRegister; error = null },
        )

        Text("o", color = TextSecondary, modifier = Modifier.align(Alignment.CenterHorizontally))
        SecondaryButton("Continuar con Google", onClick = { if (!loading) googleSignIn() })
    }
}

@Composable
// botón para elegir si eres estudiante o profesor
private fun RoleChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) GreenLight else Color.White)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontWeight = FontWeight.Bold,
            color = if (selected) GreenPrimary else TextSecondary,
        )
    }
}