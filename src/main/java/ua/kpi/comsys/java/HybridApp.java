package ua.kpi.comsys.java;

import ua.kpi.comsys.polyglot.java.JavaServerLogRepository;
import ua.kpi.comsys.polyglot.java.LogAnalysisReport;
import ua.kpi.comsys.polyglot.kotlin.RepositoryExtensionsKt;
import ua.kpi.comsys.polyglot.kotlin.ServerTelemetryProcessor;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

/**
 * Java 25 клієнт, що демонструє інтероп з Kotlin:
 * extension-функція, сервіс на корутинах, CompletableFuture-фасад.
 */
public class HybridApp {

    public static void main(String[] args) throws IOException {
        System.out.println("=== Java 25 - Kotlin Polyglot Interop Application ===");

        // 1. Java-репозиторій
        JavaServerLogRepository repo = new JavaServerLogRepository();

        // 2. Kotlin extension як статичний метод *Kt-класу
        String badge = RepositoryExtensionsKt.clusterBadge(repo);
        System.out.println("Extension Result: " + badge);

        // 3. Kotlin-сервіс
        ServerTelemetryProcessor service = new ServerTelemetryProcessor(repo);

        // 4. Асинхронний фасад з дефолтними аргументами (start=0, end=5)
        // @Throws(IOException) з Kotlin → checked exception на боці Java
        CompletableFuture<LogAnalysisReport> future =
                service.analyzeLogsAsync("srv-01");

        LogAnalysisReport result = future.join();
        System.out.println("Processed result: " + result);
        System.out.println("Errors=" + result.totalErrors()
                + ", Warnings=" + result.totalWarnings()
                + ", DurationMs=" + result.durationMs());
    }
}
