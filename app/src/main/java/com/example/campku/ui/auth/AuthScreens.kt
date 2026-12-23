package com.example.campku.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.campku.CampKuApp
import com.example.campku.R
import com.example.campku.appViewModel
import com.example.campku.data.local.TokenStore
import com.example.campku.ui.components.AppTextField
import com.example.campku.ui.components.LoadingButton
import com.example.campku.ui.components.MessageEffect
import com.example.campku.ui.components.SubScreen
import com.example.campku.ui.theme.ForestBright
import com.example.campku.ui.theme.ForestDeep
import kotlinx.coroutines.launch

@Composable
private fun BrandHeader(subtitle: String) {
    val context = LocalContext.current
    val tokenStore = remember(context) { (context.applicationContext as CampKuApp).container.tokenStore }
    val themeMode by tokenStore.themeModeFlow.collectAsStateWithLifecycle(initialValue = TokenStore.THEME_SYSTEM)
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        TokenStore.THEME_DARK -> true
        TokenStore.THEME_LIGHT -> false
        else -> systemDark
    }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 38.dp, bottomEnd = 38.dp))
            .background(
                Brush.verticalGradient(
                    listOf(ForestDeep, ForestBright),
                ),
            )
            .statusBarsPadding()
            .padding(top = 24.dp, bottom = 52.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Siluet puncak gunung berlapis sebagai karakter identitas CampKu
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val ridge1 = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.70f)
                lineTo(w * 0.25f, h * 0.42f)
                lineTo(w * 0.52f, h * 0.68f)
                lineTo(w * 0.78f, h * 0.34f)
                lineTo(w, h * 0.58f)
                lineTo(w, h)
                close()
            }
            drawPath(ridge1, color = Color.White.copy(alpha = 0.08f))
            val ridge2 = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.16f, h * 0.62f)
                lineTo(w * 0.44f, h * 0.85f)
                lineTo(w * 0.72f, h * 0.54f)
                lineTo(w, h * 0.80f)
                lineTo(w, h)
                close()
            }
            drawPath(ridge2, color = Color.White.copy(alpha = 0.10f))
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 16.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
        ) {
            IconButton(
                onClick = {
                    scope.launch {
                        tokenStore.saveThemeMode(if (isDark) TokenStore.THEME_LIGHT else TokenStore.THEME_DARK)
                    }
                },
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = if (isDark) "Ganti ke Mode Siang" else "Ganti ke Mode Malam",
                    tint = Color.White,
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 8.dp,
                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.7f)),
                modifier = Modifier.size(92.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_campku_logo),
                        contentDescription = "Logo CampKu",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "CampKu",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.88f),
            )
        }
    }
}

@Composable
fun LoginScreen(
    onNavigateRegister: () -> Unit,
    infoMessage: String?,
    onInfoShown: () -> Unit,
) {
    val vm = appViewModel { LoginViewModel(it.authRepository) }
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    MessageEffect(infoMessage, snackbar, onInfoShown)

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            BrandHeader("Sewa alat camping jadi mudah")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-26).dp)
                    .padding(horizontal = 20.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Masuk", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    AppTextField(
                        value = state.email,
                        onValueChange = vm::onEmailChange,
                        label = "Email",
                        error = state.emailError,
                        keyboardType = KeyboardType.Email,
                    )
                    AppTextField(
                        value = state.password,
                        onValueChange = vm::onPasswordChange,
                        label = "Password",
                        error = state.passwordError,
                        isPassword = true,
                    )
                    state.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    LoadingButton("Masuk", onClick = vm::submit, loading = state.loading)
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Belum punya akun?", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = onNavigateRegister) { Text("Daftar") }
                    }
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit, onRegistered: (String) -> Unit) {
    val vm = appViewModel { RegisterViewModel(it.authRepository) }
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let(onRegistered)
    }

    SubScreen(title = "Daftar Akun", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                "Buat akun penyewa untuk melihat alat dan memesan sewa.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start,
            )
            Spacer(Modifier.height(8.dp))
            AppTextField(state.name, { vm.update { copy(name = it) } }, "Nama lengkap", error = state.errors["name"])
            AppTextField(
                state.email, { vm.update { copy(email = it) } }, "Email",
                error = state.errors["email"], keyboardType = KeyboardType.Email,
            )
            AppTextField(
                state.phone, { vm.update { copy(phone = it) } }, "Nomor HP",
                error = state.errors["phone"], keyboardType = KeyboardType.Phone,
            )
            AppTextField(
                state.password, { vm.update { copy(password = it) } }, "Password (min. 6 karakter)",
                error = state.errors["password"], isPassword = true,
            )
            AppTextField(
                state.confirmPassword, { vm.update { copy(confirmPassword = it) } }, "Ulangi password",
                error = state.errors["confirm"], isPassword = true,
            )
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(8.dp))
            LoadingButton("Daftar", onClick = vm::submit, loading = state.loading)
        }
    }
}

