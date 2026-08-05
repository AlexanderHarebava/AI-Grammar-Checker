package com.example.aigrammarchecker.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aigrammarchecker.R
import com.example.aigrammarchecker.data.CheckRecord
import com.example.aigrammarchecker.ui.CheckState
import com.example.aigrammarchecker.ui.CheckerViewModel
import com.example.aigrammarchecker.ui.ViewMode
import com.example.aigrammarchecker.ui.components.DiffText
import com.example.aigrammarchecker.ui.components.DotsLoader
import com.example.aigrammarchecker.ui.components.ProofDemo
import com.example.aigrammarchecker.ui.components.Segmented


private fun Modifier.ruledPaper(lineColor: Color) = this.drawBehind {
    val step = 32.dp.toPx()
    var y = step
    while (y < size.height) {
        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
}

@Composable
fun CheckerScreen(vm: CheckerViewModel, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val focus = LocalFocusManager.current
    val state = vm.state

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .ruledPaper(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            .statusBarsPadding().navigationBarsPadding()
    ) {
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(20.dp)) {

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(buildAnnotatedString {
                        withStyle(SpanStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 22.sp)) {
                            append(stringResource(R.string.title_proofreader))
                        }

                    })
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.cd_settings))
                    }
                }
                Spacer(Modifier.height(12.dp))
                ProofDemo()
                Spacer(Modifier.height(20.dp))
            }

            item {
                Surface(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 3.dp
                ) {
                    Column(Modifier.padding(6.dp)) {
                        TextField(
                            value = vm.input,
                            onValueChange = { vm.input = it },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp),
                            placeholder = {
                                Text(stringResource(R.string.input_placeholder), fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic)
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = FontFamily.Serif, fontSize = 17.sp, lineHeight = 26.sp
                            )
                        )
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.symbols_count, vm.input.length),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { clipboard.getText()?.let { vm.input = it.text } }) {
                                Icon(Icons.Outlined.ContentPaste, contentDescription = stringResource(R.string.cd_paste))
                            }
                            IconButton(enabled = vm.input.isNotEmpty(), onClick = { vm.input = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_clear))
                            }
                        }
                        Button(
                            onClick = { focus.clearFocus(); vm.check(context = context) },
                            enabled = vm.input.isNotBlank() && state !is CheckState.Loading,
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text(stringResource(R.string.btn_check), fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(state is CheckState.Loading,
                    enter = fadeIn(), exit = fadeOut()) { DotsLoader() }
            }

            item {
                AnimatedVisibility(
                    state is CheckState.Failed,
                    enter = slideInVertically { it / 4 } + fadeIn(),
                    exit = fadeOut()
                ) {
                    (state as? CheckState.Failed)?.let { failed ->
                        Surface(
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(failed.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(8.dp))
                                Button(onClick = { vm.check() }) { Text(stringResource(R.string.btn_retry)) }
                            }
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(
                    state is CheckState.Done,
                    enter = slideInVertically { it / 4 } + fadeIn(),
                    exit = fadeOut()
                ) {
                    (state as? CheckState.Done)?.let { done ->
                        ResultCard(done, vm, clipboard, context)
                    }
                }
            }

            if (vm.history.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(28.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.history_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { vm.clearHistory() }) { Text(stringResource(R.string.btn_clear_history)) }
                    }
                }
                items(vm.history) { record ->
                    HistoryRow(record) { vm.loadRecord(record) }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ResultCard(
    done: CheckState.Done,
    vm: CheckerViewModel,
    clipboard: ClipboardManager,
    context: Context
) {
    Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            if (done.changes == 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.padding(start = 8.dp))
                    Text(stringResource(R.string.result_no_errors), style = MaterialTheme.typography.titleLarge)
                }
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${done.changes}",
                        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black,
                        fontSize = 44.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.padding(start = 10.dp))
                    Text(editsLabel(done.changes),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 10.dp))
                }
            }

            Spacer(Modifier.height(12.dp))
            Segmented(vm.viewMode) { vm.viewMode = it }
            Spacer(Modifier.height(14.dp))

            when (vm.viewMode) {
                ViewMode.CHANGES -> DiffText(done.parts)
                ViewMode.CLEAN -> Text(done.corrected,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = FontFamily.Serif, fontSize = 17.sp, lineHeight = 28.sp))
                ViewMode.ORIGINAL -> Text(done.original,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = FontFamily.Serif, fontSize = 17.sp, lineHeight = 28.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(16.dp))
            Row {
                OutlinedButton(onClick = {
                    clipboard.setText(AnnotatedString(done.corrected))
                }) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null)
                    Spacer(Modifier.padding(start = 6.dp))
                    Text(stringResource(R.string.btn_copy))
                }
                Spacer(Modifier.padding(start = 8.dp))
                OutlinedButton(onClick = { share(context, done.corrected) }) {
                    Icon(Icons.Outlined.Share, contentDescription = null)
                    Spacer(Modifier.padding(start = 6.dp))
                    Text(stringResource(R.string.btn_share))
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(record: CheckRecord, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                "«${record.original.take(60)}${if (record.original.length > 60) "…" else ""}»",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                "→ ${record.corrected.take(60)}${if (record.corrected.length > 60) "…" else ""}",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Serif),
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun editsLabel(n: Int): String {
    val res = when {
        n % 10 == 1 && n % 100 != 11 -> R.string.edit_label_upper_singular
        n % 10 in 2..4 && n % 100 !in 12..14 -> R.string.edit_label_upper_few
        else -> R.string.edit_label_upper_many
    }
    return stringResource(res)
}

private fun share(context: Context, text: String) {
    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }, null))
}