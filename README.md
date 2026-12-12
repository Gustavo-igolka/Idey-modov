# Idey-modov

Общая техническая основа для небольших модов Minecraft 1.21.1 на Fabric.

## Технологии
- Minecraft 1.21.1
- Fabric Loader 0.20.1
- Fabric API 0.116.19+1.21.1
- Java 21
- Gradle Wrapper 9.8.2
- Fabric Loom

## Сборка
Нужна установленная Java 21.

Windows:
```bat
gradlew.bat build
```

Linux/macOS:
```bash
./gradlew build
```

Готовый JAR появится в `build/libs/`.

## Структура
- `src/main/java` — общая логика.
- `src/client/java` — клиентская логика и интерфейс.
- `src/main/resources` — метаданные и общие ресурсы.
- `src/client/resources` — клиентские ресурсы.

## Правила репозитория
- `main` хранит только общую основу, без механик конкретных модов.
- Каждый отдельный мод разрабатывается в собственной ветке, созданной от `main`.
- Не создаём отдельные ветки для отдельных файлов: ветка соответствует целому моду.
- В ветке нового мода нужно заменить `mod_id`, `mod_name`, Maven package и entrypoints в `fabric.mod.json`.
