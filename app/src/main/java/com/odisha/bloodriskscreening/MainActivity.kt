package com.odisha.bloodrisk

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.odisha.bloodrisk.ui.AboutScreen
import com.odisha.bloodrisk.ui.AccountScreen
import com.odisha.bloodrisk.ui.HealthScreen
import com.odisha.bloodrisk.ui.HistoryScreen
import com.odisha.bloodrisk.ui.Maroon
import com.odisha.bloodrisk.ui.PinkLight
import com.odisha.bloodrisk.ui.ResultScreen
import com.odisha.bloodrisk.ui.Screen
import com.odisha.bloodrisk.ui.ScreeningViewModel
import com.odisha.bloodrisk.ui.WelcomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Maroon,
                    onPrimary = Color.White,
                    background = PinkLight,
                    surface = Color.White,
                )
            ) {
                App()
            }
        }
    }
}

@Composable
private fun App(vm: ScreeningViewModel = viewModel()) {
    val ctx = LocalContext.current

    BackHandler { if (!vm.back()) (ctx as? Activity)?.finish() }

    LaunchedEffect(vm.toast) {
        vm.toast?.let {
            Toast.makeText(ctx, it, Toast.LENGTH_SHORT).show()
            vm.toastShown()
        }
    }

    when (vm.screen) {
        Screen.WELCOME -> WelcomeScreen(onStart = { vm.getStarted() })

        Screen.ACCOUNT -> AccountScreen(
            form = vm.form,
            onChange = { vm.updateForm(it) },
            onBack = { vm.back() },
            onContinue = { vm.continueFromAccount() },
            onLogin = { vm.login() },
        )

        Screen.HEALTH -> HealthScreen(
            form = vm.form,
            loading = vm.loading,
            error = vm.error,
            onChange = { vm.updateForm(it) },
            onBack = { vm.back() },
            onSubmit = { vm.submit() },
        )

        Screen.RESULT -> vm.report?.let {
            ResultScreen(
                r = it,
                saved = vm.reportSaved,
                onBack = { vm.back() },
                onSave = { vm.saveReport() },
                onTestAgain = { vm.testAgain() },
            )
        }

        Screen.HISTORY -> HistoryScreen(
            reports = vm.history,
            onOpen = { vm.openSaved(it) },
            onClear = { vm.clearHistory() },
            onHome = { vm.goHome() },
            onHistory = { vm.openHistory() },
            onAbout = { vm.openAbout() },
        )

        Screen.ABOUT -> AboutScreen(
            onBack = { vm.back() },
            onHome = { vm.goHome() },
            onHistory = { vm.openHistory() },
            onAbout = { vm.openAbout() },
        )
    }
}