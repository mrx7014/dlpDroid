package com.dlpdroid.app.feature.commands

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dlpdroid.app.core.database.CommandTemplateDao
import com.dlpdroid.app.core.database.CommandTemplateEntity
import com.dlpdroid.app.core.database.HistoryDao
import com.dlpdroid.app.core.database.HistoryItemEntity
import com.dlpdroid.app.core.datastore.SettingsRepository
import com.dlpdroid.app.core.model.CommandTemplate
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.DownloadMode
import com.dlpdroid.app.core.storage.CookieManagerStore
import com.dlpdroid.app.core.storage.DownloadArchiveManager
import com.dlpdroid.app.core.storage.OutputFileExporter
import com.dlpdroid.app.core.ytdlp.YtDlpCommandBuilder
import com.dlpdroid.app.core.ytdlp.YtDlpEngine
import com.dlpdroid.app.core.ytdlp.YtDlpErrorMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

data class CustomCommandsUiState(
    val urlInput: String = "",
    val rawArgs: String = "-f bv*+ba/b --merge-output-format mp4",
    val templates: List<CommandTemplate> = emptyList(),
    val isRunning: Boolean = false,
    val lastExitCode: Int? = null,
    val consoleLines: List<String> = emptyList(),
    val isSaveDialogOpen: Boolean = false,
)

sealed interface CustomCommandsEvent {
    data object TemplateSaved : CustomCommandsEvent
    data class Finished(val exitCode: Int) : CustomCommandsEvent
}

@HiltViewModel
class CustomCommandsViewModel @Inject constructor(
    private val templateDao: CommandTemplateDao,
    private val historyDao: HistoryDao,
    private val settingsRepository: SettingsRepository,
    private val cookieManagerStore: CookieManagerStore,
    private val archiveManager: DownloadArchiveManager,
    private val outputFileExporter: OutputFileExporter,
    private val ytDlpEngine: YtDlpEngine,
    private val json: Json,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomCommandsUiState())
    val uiState: StateFlow<CustomCommandsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CustomCommandsEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<CustomCommandsEvent> = _events.asSharedFlow()

    private var runJob: Job? = null
    private var activeProcessId: String? = null

    init {
        viewModelScope.launch {
            seedBuiltInTemplatesIfEmpty()
            templateDao.observeAll().collect { entities ->
                _uiState.update { it.copy(templates = entities.map { e -> e.toDomain() }) }
            }
        }
    }

    fun onUrlChanged(url: String) {
        _uiState.update { it.copy(urlInput = url) }
    }

    fun onRawArgsChanged(args: String) {
        _uiState.update { it.copy(rawArgs = args) }
    }

    fun appendFlag(flag: String) {
        _uiState.update { state ->
            val trimmed = state.rawArgs.trim()
            val next = if (trimmed.isEmpty()) flag else "$trimmed $flag"
            state.copy(rawArgs = next)
        }
    }

    fun applyTemplate(template: CommandTemplate) {
        _uiState.update { it.copy(rawArgs = template.arguments) }
    }

    fun openSaveTemplateDialog() {
        _uiState.update { it.copy(isSaveDialogOpen = true) }
    }

    fun dismissSaveTemplateDialog() {
        _uiState.update { it.copy(isSaveDialogOpen = false) }
    }

    fun saveTemplate(name: String, description: String) {
        val cleanName = name.trim()
        val args = _uiState.value.rawArgs.trim()
        if (cleanName.isEmpty() || args.isEmpty()) return
        viewModelScope.launch {
            templateDao.upsert(
                CommandTemplateEntity(
                    id = UUID.randomUUID().toString(),
                    name = cleanName,
                    description = description.trim(),
                    arguments = args,
                    isBuiltIn = false,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            _uiState.update { it.copy(isSaveDialogOpen = false) }
            _events.tryEmit(CustomCommandsEvent.TemplateSaved)
        }
    }

    fun deleteTemplate(templateId: String) {
        viewModelScope.launch {
            templateDao.deleteById(templateId)
        }
    }

    fun clearConsole() {
        _uiState.update { it.copy(consoleLines = emptyList(), lastExitCode = null) }
    }

    fun runCommand() {
        if (_uiState.value.isRunning) return
        val url = _uiState.value.urlInput.trim()
        val rawArgs = _uiState.value.rawArgs.trim()
        if (url.isBlank() && rawArgs.isBlank()) return

        val processId = "custom_${UUID.randomUUID()}"
        activeProcessId = processId

        runJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRunning = true,
                    lastExitCode = null,
                    consoleLines = emptyList(),
                )
            }
            val stagingDir = outputFileExporter.createStagingDir(processId)
            try {
                val settings = settingsRepository.getSnapshot()
                val config = DownloadConfig(
                    url = url,
                    mode = DownloadMode.CUSTOM,
                    customRawArgs = rawArgs,
                    filenameTemplate = settings.filenameTemplate,
                    proxyUrl = settings.proxyUrl,
                    rateLimit = settings.rateLimit,
                    retries = settings.retries,
                    concurrentFragments = settings.concurrentFragments,
                    cookiesFilePath = cookieManagerStore.getCookiesPathIfPresent(),
                    useDownloadArchive = settings.useDownloadArchive,
                )
                val archivePath = if (settings.useDownloadArchive) archiveManager.getArchivePath() else null
                val spec = YtDlpCommandBuilder.buildDownloadCommand(
                    config = config,
                    stagingDir = stagingDir.absolutePath,
                    archiveFilePath = archivePath,
                )
                appendConsoleLine("$ ${spec.toDisplayCommand()}")

                val response = ytDlpEngine.executeDownload(
                    processId = processId,
                    commandSpec = spec,
                ) { _, _, line ->
                    val clean = line.trim()
                    if (clean.isNotEmpty()) {
                        appendConsoleLine(clean)
                    }
                }

                if (response.err.isNotBlank()) {
                    response.err.lines().filter { it.isNotBlank() }.forEach(::appendConsoleLine)
                }

                // Export any generated output files from staging dir to user storage
                val exportedFiles = outputFileExporter.exportStagingFiles(
                    stagingDirPath = stagingDir.absolutePath,
                    saveTreeUri = settings.saveTreeUri,
                    isAudioOnly = false,
                )
                if (exportedFiles.isNotEmpty()) {
                    val now = System.currentTimeMillis()
                    val configJson = json.encodeToString(DownloadConfig.serializer(), config)
                    exportedFiles.forEach { file ->
                        appendConsoleLine("[dlpDroid] Saved: ${file.fileName}")
                        historyDao.insert(
                            HistoryItemEntity(
                                id = UUID.randomUUID().toString(),
                                title = file.fileName.substringBeforeLast('.'),
                                channel = "",
                                sourceUrl = url,
                                thumbnailUrl = "",
                                fileUri = file.uri,
                                filePath = file.absolutePath,
                                fileName = file.fileName,
                                mimeType = file.mimeType,
                                fileSizeBytes = file.sizeBytes,
                                durationSeconds = 0L,
                                isAudioOnly = file.mimeType.startsWith("audio/"),
                                formatLabel = "Custom",
                                downloadedAt = now,
                                configJson = configJson,
                            ),
                        )
                    }
                }

                val exitCode = response.exitCode
                _uiState.update { it.copy(isRunning = false, lastExitCode = exitCode) }
                _events.tryEmit(CustomCommandsEvent.Finished(exitCode))
            } catch (ce: CancellationException) {
                ytDlpEngine.cancelProcess(processId)
                appendConsoleLine("[dlpDroid] Canceled by user.")
                _uiState.update { it.copy(isRunning = false, lastExitCode = -1) }
                throw ce
            } catch (t: Throwable) {
                val mapped = YtDlpErrorMapper.map(t)
                appendConsoleLine("ERROR: ${mapped.rawDetails.ifBlank { t.message.orEmpty() }}")
                _uiState.update { it.copy(isRunning = false, lastExitCode = 1) }
                _events.tryEmit(CustomCommandsEvent.Finished(1))
            } finally {
                outputFileExporter.cleanupStagingDir(stagingDir.absolutePath)
                activeProcessId = null
            }
        }
    }

    fun stopCommand() {
        val id = activeProcessId
        if (id != null) {
            ytDlpEngine.cancelProcess(id)
        }
        runJob?.cancel()
        runJob = null
        _uiState.update { it.copy(isRunning = false) }
    }

    private fun appendConsoleLine(line: String) {
        _uiState.update { state ->
            state.copy(consoleLines = (state.consoleLines + line).takeLast(600))
        }
    }

    private suspend fun seedBuiltInTemplatesIfEmpty() = withContext(Dispatchers.IO) {
        if (templateDao.count() > 0) return@withContext
        val now = System.currentTimeMillis()
        val presets = listOf(
            CommandTemplateEntity(
                id = "builtin_best_mp4_subs",
                name = "Best MP4 + Embedded Subtitles",
                description = "Best video+audio merged to MP4 with embedded EN/AR subtitles, thumbnail & metadata",
                arguments = "-f bv*+ba/b --merge-output-format mp4 --write-subs --write-auto-subs --sub-langs en,ar --embed-subs --embed-thumbnail --embed-metadata",
                isBuiltIn = true,
                createdAt = now - 4,
            ),
            CommandTemplateEntity(
                id = "builtin_flac_audio",
                name = "Lossless FLAC Audio",
                description = "Extract best audio stream into FLAC with embedded cover art & tags",
                arguments = "-x --audio-format flac --embed-thumbnail --embed-metadata",
                isBuiltIn = true,
                createdAt = now - 3,
            ),
            CommandTemplateEntity(
                id = "builtin_aria2c_1080p",
                name = "Fast 1080p (aria2c)",
                description = "Multi-connection 1080p MP4 download accelerated with libaria2c.so",
                arguments = "-f \"bv*[height<=1080]+ba/b[height<=1080]\" --merge-output-format mp4 --downloader libaria2c.so --downloader-args \"aria2c:-x 16 -s 16 -k 1M\"",
                isBuiltIn = true,
                createdAt = now - 2,
            ),
            CommandTemplateEntity(
                id = "builtin_metadata_subs",
                name = "Metadata, Thumbnail & SRT",
                description = "Download info JSON, thumbnail image, and SRT subtitles without media",
                arguments = "--skip-download --write-info-json --write-thumbnail --write-subs --convert-subs srt",
                isBuiltIn = true,
                createdAt = now - 1,
            ),
        )
        templateDao.upsertAll(presets)
    }
}
