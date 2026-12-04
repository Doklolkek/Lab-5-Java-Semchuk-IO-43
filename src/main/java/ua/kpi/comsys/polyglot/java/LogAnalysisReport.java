package ua.kpi.comsys.polyglot.java;

/**
 * Результат аналізу логів сервера.
 *
 * @param serverId      ідентифікатор сервера
 * @param totalErrors   кількість ERROR
 * @param totalWarnings кількість WARN
 * @param durationMs    час аналізу в мілісекундах
 */
public record LogAnalysisReport(
        String serverId,
        int totalErrors,
        int totalWarnings,
        long durationMs
) {
}
