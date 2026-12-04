package ua.kpi.comsys.polyglot.java;

import java.util.Objects;

/**
 * Запит на аналіз діапазону чанків логів сервера.
 *
 * @param serverId   ідентифікатор сервера (не null)
 * @param startChunk початковий індекс чанка (&gt;= 0)
 * @param endChunk   кінцевий індекс (не менше startChunk)
 */
public record LogChunkRequest(String serverId, int startChunk, int endChunk) {

    public LogChunkRequest {
        Objects.requireNonNull(serverId, "Server ID required");
        if (startChunk < 0 || endChunk < startChunk) {
            throw new IllegalArgumentException("Invalid chunk boundaries");
        }
    }
}
