package com.example.aigrammarchecker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aigrammarchecker.ui.CheckState
import com.example.aigrammarchecker.ui.CheckerViewModel
import com.example.aigrammarchecker.ui.components.DiffText
import com.example.aigrammarchecker.ui.components.DotsLoader
import com.example.aigrammarchecker.ui.theme.AIGrammarCheckerTheme

class ProcessTextActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString().orEmpty()
        val readOnly = intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false)
        enableEdgeToEdge()
        setContent {
            AIGrammarCheckerTheme {
                ProcessTextSheet(
                    text = text,
                    readOnly = readOnly,
                    onReplace = { corrected ->
                        setResult(Activity.RESULT_OK,
                            Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, corrected))
                        finish()
                    },
                    onDismiss = { finish() },
                    onOpenApp = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun ProcessTextSheet(
    text: String,
    readOnly: Boolean,
    onReplace: (String) -> Unit,
    onDismiss: () -> Unit,
    onOpenApp: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val vm: CheckerViewModel = viewModel(factory = CheckerViewModel.factory(context))
    var shown by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        shown = true
        if (vm.hasKey && text.isNotBlank()) vm.check(text)
    }

    Box(Modifier.fillMaxSize()) {

        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable { onDismiss() }
        )

        AnimatedVisibility(
            visible = shown,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn()
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding().navigationBarsPadding()

                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null, onClick = {}
                    )
            ) {
                Column(Modifier.padding(20.dp).heightIn(max = 480.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.sheet_title), style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                    Spacer(Modifier.height(8.dp))

                    when {
                        text.isBlank() -> Text(stringResource(R.string.error_no_text))

                        !vm.hasKey -> {
                            Text(stringResource(R.string.setup_required),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = onOpenApp, modifier = Modifier.fillMaxWidth()){ Text(stringResource(R.string.btn_setup_key)) }
                        }

                        else -> when (val s = vm.state) {
                            is CheckState.Idle, is CheckState.Loading -> DotsLoader()

                            is CheckState.Failed -> {
                                Text(s.message,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { vm.check(text) }) { Text(stringResource(R.string.btn_retry)) }
                            }

                            is CheckState.Done -> {
                                if (s.changes == 0) {
                                    Text(stringResource(R.string.result_no_errors_short),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.secondary)
                                } else {
                                    Text("${s.changes} ${editsWord(s.changes)}",
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 26.sp,
                                        color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(Modifier.height(10.dp))
                                Box(
                                    Modifier
                                        .weight(1f, fill = false)
                                        .verticalScroll(rememberScrollState())
                                ) { DiffText(s.parts) }
                                Spacer(Modifier.height(14.dp))
                                Row {
                                    if (!readOnly) {
                                        Button(
                                            onClick = { onReplace(s.corrected) },
                                            modifier = Modifier.weight(1f)
                                        ) {Text(stringResource(R.string.btn_replace)) }
                                        Spacer(Modifier.padding(start = 8.dp))
                                    }
                                    OutlinedButton(onClick = {
                                        clipboard.setText(AnnotatedString(s.corrected))
                                    }) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = null)
                                        Spacer(Modifier.padding(start = 6.dp))
                                        Text(stringResource(R.string.btn_copy))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = onOpenApp, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.btn_open_app)) }
                }
            }
        }
    }
}

@Composable
private fun editsWord(n: Int): String {
    val res = when {
        n % 10 == 1 && n % 100 != 11 -> R.string.edit_word_singular
        n % 10 in 2..4 && n % 100 !in 12..14 -> R.string.edit_word_few
        else -> R.string.edit_word_many
    }
    return stringResource(res)
}