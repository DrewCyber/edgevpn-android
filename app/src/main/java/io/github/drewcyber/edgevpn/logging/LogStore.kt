package io.github.drewcyber.edgevpn.logging

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

object LogStore {
    private const val LOG_FILE_NAME = "edgevpn_logs.txt"
    private const val MAX_LOG_LINES = 10000
    private const val MAX_FILE_SIZE_BYTES = 1 * 1024 * 1024 // 1MB
    
    private val _logs = MutableStateFlow("")
    val logs: StateFlow<String> = _logs.asStateFlow()
    
    private var logFile: File? = null
    private val scope = CoroutineScope(Dispatchers.IO)
    
    /**
     * Initialize LogStore with application context.
     * Should be called once during app startup.
     */
    fun initialize(context: Context) {
        logFile = File(context.filesDir, LOG_FILE_NAME)
        loadLogs()
    }
    
    /**
     * Load logs from persistent storage
     */
    private fun loadLogs() {
        scope.launch {
            try {
                val file = logFile ?: return@launch
                if (!file.exists()) {
                    file.createNewFile()
                    return@launch
                }
                
                val content = file.readText()
                withContext(Dispatchers.Main) {
                    _logs.value = content
                }
            } catch (e: Exception) {
                // Silent fail - don't crash app if log loading fails
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Append a new log line
     */
    fun append(line: String) {
        if (line.isBlank()) return
        
        _logs.update { current ->
            val newContent = if (current.isBlank()) line.trim()
            else current + "\n" + line.trim()
            
            // Trim logs if exceeding max lines
            val lines = newContent.split("\n")
            if (lines.size > MAX_LOG_LINES) {
                lines.takeLast(MAX_LOG_LINES).joinToString("\n")
            } else {
                newContent
            }
        }
        
        // Save to file asynchronously
        saveToDisk()
    }
    
    /**
     * Clear all logs
     */
    fun clear() {
        _logs.value = ""
        scope.launch {
            try {
                logFile?.writeText("")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Save current logs to disk
     */
    private fun saveToDisk() {
        scope.launch {
            try {
                val file = logFile ?: return@launch
                val content = _logs.value
                
                // Check file size and trim if necessary
                if (content.toByteArray().size > MAX_FILE_SIZE_BYTES) {
                    val lines = content.split("\n")
                    val trimmedContent = lines.takeLast(MAX_LOG_LINES / 2).joinToString("\n")
                    file.writeText(trimmedContent)
                    withContext(Dispatchers.Main) {
                        _logs.value = trimmedContent
                    }
                } else {
                    file.writeText(content)
                }
            } catch (e: Exception) {
                // Silent fail - don't crash app if log saving fails
                e.printStackTrace()
            }
        }
    }
}
