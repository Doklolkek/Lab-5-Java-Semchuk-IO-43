package ua.kpi.comsys.polyglot.java;

import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Базовий Java-репозиторій сирих логів.
 * {@link #fetchLogChunk} може повернути null, якщо чанк невідомий.
 */
public class JavaServerLogRepository {

    /** Відомі чанки: ключ = "serverId:chunkIndex" */
    private final Map<String, String> storage = Map.of(
            "srv-01:0", "INFO start WARN disk ERROR db INFO ok",
            "srv-01:1", "INFO ping WARN latency INFO ok",
            "srv-01:2", "ERROR timeout ERROR retry WARN queue",
            "srv-01:3", "INFO healthy",
            "srv-02:0", "WARN memory ERROR oom INFO restart",
            "srv-02:1", "INFO bootstrap WARN config"
    );

    /**
     * Повертає сирий текст чанка або null, якщо даних немає.
     * Імітує блокуючий I/O (150–250 мс).
     *
     * @param serverId   ідентифікатор сервера (не null)
     * @param chunkIndex індекс чанка
     * @return текст логів або null
     */
    public @Nullable String fetchLogChunk(String serverId, int chunkIndex) {
        try {
            int delay = ThreadLocalRandom.current().nextInt(150, 251);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while fetching log chunk", e);
        }
        return storage.get(serverId + ":" + chunkIndex);
    }

    /**
     * Регіон кластера (ніколи не null).
     */
    public String getClusterRegion() {
        return "EU-WEST-COMSYS";
    }
}
