package ua.kpi.comsys.polyglot.kotlin

import java.io.IOException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.future.future
import kotlinx.coroutines.runBlocking
import ua.kpi.comsys.polyglot.java.JavaServerLogRepository
import ua.kpi.comsys.polyglot.java.LogAnalysisReport
import ua.kpi.comsys.polyglot.java.LogChunkRequest

/**
 * Kotlin-сервіс аналітики логів.
 * Паралельно читає чанки на диспатчері поверх Virtual Threads.
 */
class ServerTelemetryProcessor(
    private val repository: JavaServerLogRepository
) {
    /** Диспатчер корутин поверх віртуальних потоків Java (Loom). */
    private val loomDispatcher: CoroutineDispatcher =
        Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()

    /**
     * Паралельний аналіз діапазону чанків.
     * Null від Java-репозиторію обробляється через Elvis (порожній рядок).
     */
    suspend fun analyzeServerLogs(request: LogChunkRequest): LogAnalysisReport = coroutineScope {
        val startTime = System.currentTimeMillis()

        val chunkJobs = (request.startChunk()..request.endChunk()).map { index ->
            async(loomDispatcher) {
                // Java може повернути null - замінюємо на порожній рядок
                val chunk: String = repository.fetchLogChunk(request.serverId(), index) ?: ""
                val errors = countOccurrences(chunk, "ERROR")
                val warnings = countOccurrences(chunk, "WARN")
                errors to warnings
            }
        }

        val pairs = chunkJobs.awaitAll()
        val totalErrors = pairs.sumOf { it.first }
        val totalWarnings = pairs.sumOf { it.second }

        LogAnalysisReport(
            request.serverId(),
            totalErrors,
            totalWarnings,
            System.currentTimeMillis() - startTime
        )
    }

    /**
     * Java-friendly фасад: CompletableFuture + дефолтні аргументи.
     * З Java: ServerTelemetryProcessor.analyzeLogsAsync(service, "srv-01")
     * або з усіма параметрами.
     */
    @JvmOverloads
    @Throws(IOException::class)
    fun analyzeLogsAsync(
        serverId: String,
        startChunk: Int = 0,
        endChunk: Int = 5
    ): CompletableFuture<LogAnalysisReport> {
        if (serverId.isBlank()) {
            throw IOException("serverId must not be blank")
        }
        val request = LogChunkRequest(serverId, startChunk, endChunk)
        return kotlinx.coroutines.CoroutineScope(loomDispatcher).future {
            analyzeServerLogs(request)
        }
    }

    private fun countOccurrences(text: String, word: String): Int =
        text.split("\\s+".toRegex()).count { it.equals(word, ignoreCase = true) }

    companion object {
        /**
         * Статичний вхід для ідіоматичного виклику з Java без .Companion.
         */
        @JvmStatic
        @JvmOverloads
        @Throws(IOException::class)
        fun analyzeLogsAsync(
            processor: ServerTelemetryProcessor,
            serverId: String,
            startChunk: Int = 0,
            endChunk: Int = 5
        ): CompletableFuture<LogAnalysisReport> =
            processor.analyzeLogsAsync(serverId, startChunk, endChunk)
    }
}
