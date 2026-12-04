package ua.kpi.comsys.polyglot.kotlin

import ua.kpi.comsys.polyglot.java.JavaServerLogRepository

/**
 * Extension-функція для Java-репозиторію.
 * З Java викликається як статичний метод:
 * RepositoryExtensionsKt.clusterBadge(repo)
 */
fun JavaServerLogRepository.clusterBadge(): String =
    "=== CLUSTER: ${getClusterRegion()} ==="
