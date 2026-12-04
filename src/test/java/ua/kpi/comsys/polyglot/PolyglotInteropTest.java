package ua.kpi.comsys.polyglot;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import ua.kpi.comsys.polyglot.java.JavaServerLogRepository;
import ua.kpi.comsys.polyglot.java.LogAnalysisReport;
import ua.kpi.comsys.polyglot.java.LogChunkRequest;
import ua.kpi.comsys.polyglot.kotlin.RepositoryExtensionsKt;
import ua.kpi.comsys.polyglot.kotlin.ServerTelemetryProcessor;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Java-Kotlin polyglot interop")
class PolyglotInteropTest {

    @Test
    @DisplayName("валідація LogChunkRequest")
    void validatesRequest() {
        assertThrows(NullPointerException.class,
                () -> new LogChunkRequest(null, 0, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new LogChunkRequest("srv", -1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new LogChunkRequest("srv", 5, 2));
    }

    @Test
    @DisplayName("extension clusterBadge викликається з Java")
    void extensionFromJava() {
        var repo = new JavaServerLogRepository();
        String badge = RepositoryExtensionsKt.clusterBadge(repo);
        assertTrue(badge.contains("EU-WEST-COMSYS"));
    }

    @Test
    @Timeout(value = 15, unit = TimeUnit.SECONDS)
    @DisplayName("analyzeLogsAsync повертає звіт")
    void asyncAnalysis() throws Exception {
        var repo = new JavaServerLogRepository();
        var service = new ServerTelemetryProcessor(repo);

        LogAnalysisReport report = service.analyzeLogsAsync("srv-01", 0, 2).get();

        assertEquals("srv-01", report.serverId());
        assertTrue(report.totalErrors() >= 1);
        assertTrue(report.totalWarnings() >= 1);
        assertTrue(report.durationMs() >= 0);
    }

    @Test
    @Timeout(value = 15, unit = TimeUnit.SECONDS)
    @DisplayName("невідомі чанки не ламають аналіз (null → порожній рядок)")
    void unknownChunksFallback() throws Exception {
        var repo = new JavaServerLogRepository();
        var service = new ServerTelemetryProcessor(repo);

        // чанки 10..12 відсутні в репозиторії → 0 помилок
        LogAnalysisReport report = service.analyzeLogsAsync("unknown-srv", 10, 12).get();
        assertEquals(0, report.totalErrors());
        assertEquals(0, report.totalWarnings());
    }

    @Test
    @DisplayName("компактний конструктор record")
    void recordConstruction() {
        LogChunkRequest req = new LogChunkRequest("srv-01", 0, 3);
        assertEquals("srv-01", req.serverId());
        assertEquals(0, req.startChunk());
        assertEquals(3, req.endChunk());
    }
}
