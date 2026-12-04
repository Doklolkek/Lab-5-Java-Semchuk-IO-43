# Лабораторна робота №5
**Технології розробки на платформі Java**  
КПІ ім. Ігоря Сікорського

## Автор
- **Студент:** Семчук Тарас  
- **Група:** ІО-43  
- **Номер залікової книжки:** 4315  

## Розрахунок варіанта
```
V = N mod 3 = 4315 mod 3 = 1
```

**Варіант V=1 - Аналітика розподілених логів та телеметрії вузлів**

## Опис проєкту
Двошаровий Java 25 + Kotlin модуль:

| Шар | Мова | Зміст |
|-----|------|--------|
| Дані | Java | `record` моделі, `JavaServerLogRepository`, JSpecify `@NullMarked` / `@Nullable` |
| Сервіс | Kotlin | корутини на Virtual Threads, null-safety (`?:`), extension, `CompletableFuture`-фасад |
| Клієнт | Java | `HybridApp` - виклик extension і async API без `.Companion` |

Пакет даних/сервісу: `ua.kpi.comsys.polyglot`  
Клієнт: `ua.kpi.comsys.java`

## Структура
```
├── build.gradle.kts          # java + kotlin("jvm") + application
├── gradle/libs.versions.toml # Version Catalog
├── src/main/java/
│   ├── ua/kpi/comsys/polyglot/java/   # records, repository, package-info
│   └── ua/kpi/comsys/java/HybridApp.java
├── src/main/kotlin/
│   └── ua/kpi/comsys/polyglot/kotlin/ # extension + ServerTelemetryProcessor
└── src/test/java/...
```

## Вимоги
- **JDK 25+**
- Gradle Wrapper

## Запуск

**Тести:**
```powershell
.\gradlew test
.\gradlew build
```

**Демо інтеропу (HybridApp):**
```powershell
.\gradlew run
```

**Перевірка major version байткоду (очікується 69 для Java 25):**
```powershell
javap -v build\classes\java\main\ua\kpi\comsys\polyglot\java\LogChunkRequest.class | findstr "major"
```

## Ключові моменти інтеропу
1. `RepositoryExtensionsKt.clusterBadge(repo)` - extension з Java  
2. `service.analyzeLogsAsync("srv-01")` - `@JvmOverloads` + `CompletableFuture`  
3. `repository.fetchLogChunk(...) ?: ""` - обробка null з Java в Kotlin  
4. `Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()` - Loom + coroutines  
