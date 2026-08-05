package com.example.aigrammarchecker.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.aigrammarchecker.R
import com.example.aigrammarchecker.data.CheckRecord
import com.example.aigrammarchecker.data.DiffPart
import com.example.aigrammarchecker.data.GeminiClient
import com.example.aigrammarchecker.data.SettingsRepository
import com.example.aigrammarchecker.data.TextDiff
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException

enum class ViewMode { CHANGES, CLEAN, ORIGINAL }

sealed interface CheckState {
    data object Idle : CheckState
    data object Loading : CheckState
    data class Done(
        val original: String,
        val corrected: String,
        val parts: List<DiffPart>,
        val changes: Int
    ) : CheckState
    data class Failed(val message: String) : CheckState
}

class CheckerViewModel(private val settings: SettingsRepository) : ViewModel() {

    var input by mutableStateOf("")
    var state: CheckState by mutableStateOf(CheckState.Idle)
        private set
    var viewMode by mutableStateOf(ViewMode.CHANGES)
    var history by mutableStateOf(settings.loadHistory())
        private set

    val hasKey: Boolean get() = settings.apiKey.isNotBlank()
    val currentKey: String get() = settings.apiKey

    fun saveKey(key: String) { settings.apiKey = key }

    fun check(text: String = input, context: Context? = null) {
        val source = text.trim()
        if (source.isEmpty() || state is CheckState.Loading) return

        input = text
        viewMode = ViewMode.CHANGES
        state = CheckState.Loading

        viewModelScope.launch {
            try {
                val corrected = GeminiClient(settings.apiKey).correct(source)
                val parts = TextDiff.compare(source, corrected)
                val changes = TextDiff.editRegions(parts)
                state = CheckState.Done(source, corrected, parts, changes)
                if (source != corrected) {
                    settings.addHistory(source, corrected)
                    history = settings.loadHistory()
                }
            } catch (e: Exception) {

                state = CheckState.Failed(humanize(e, context))
            }
        }
    }

    fun loadRecord(r: CheckRecord) {
        input = r.original
        val parts = TextDiff.compare(r.original, r.corrected)
        viewMode = ViewMode.CHANGES
        state = CheckState.Done(r.original, r.corrected, parts, TextDiff.editRegions(parts))
    }

    fun clearHistory() {
        settings.clearHistory()
        history = emptyList()
    }

    private fun humanize(e: Exception, context: Context?): String {
        if (context == null) return e.message ?: "Network error"

        return when {
            e.message?.contains("API key not valid", ignoreCase = true) == true ->
                context.getString(R.string.error_invalid_key)
            e.message?.contains("429") == true || e.message?.contains("quota", true) == true ->
                context.getString(R.string.error_quota_exceeded)
            e is SocketTimeoutException ->
                context.getString(R.string.error_timeout)
            else -> e.message ?: context.getString(R.string.error_unknown_network)
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer { CheckerViewModel(SettingsRepository(context.applicationContext)) }
        }
    }
}