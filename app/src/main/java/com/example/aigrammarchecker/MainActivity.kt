package com.example.aigrammarchecker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aigrammarchecker.ui.CheckerViewModel
import com.example.aigrammarchecker.ui.screens.CheckerScreen
import com.example.aigrammarchecker.ui.screens.KeySetupScreen
import com.example.aigrammarchecker.ui.theme.AIGrammarCheckerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIGrammarCheckerTheme {
                val vm: CheckerViewModel = viewModel(factory = CheckerViewModel.factory(this@MainActivity))
                var hasKey by remember { mutableStateOf(vm.hasKey) }
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (hasKey) {
                        CheckerScreen(vm, onOpenSettings = { hasKey = false })
                    } else {
                        KeySetupScreen(
                            vm,
                            onSaved = { hasKey = true },
                            onCancel = if (vm.hasKey) ({ hasKey = true }) else null
                        )
                    }
                }
            }
        }
    }
}