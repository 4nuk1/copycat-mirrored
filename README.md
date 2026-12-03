# Copycat Schematic Fix 1.1.0

Отдельный мод-дополнение для Minecraft 1.21.1 / NeoForge 21.1.219 / Create 6.0.10.

## Исправление

Create 6.0.10 в `StructureTransform.apply(BlockState)` сначала передаёт состояние
зарегистрированному `BlockTransformer` или блоку `TransformableBlock`. В этой ветке
кастомный трансформер Copycat-блока может вернуть состояние с неверным направлением.

Mixin перехватывает результат `StructureTransform.apply(BlockState)`. Только для
Copycat-блоков он пересчитывает направленные свойства (`DirectionProperty`) из
исходного внешнего BlockState: сначала применяет `Mirror.mirror`, затем вращение,
если оно входит в тот же `StructureTransform`. Остальные свойства берутся из
результата Create и не изменяются.

Материал внутри BlockEntity этот фикс не трогает. Обычные блоки не затрагиваются.

## Сборка через GitHub Actions

1. Создай отдельный GitHub-репозиторий и загрузи в него содержимое этого проекта.
2. Проверь, что `.github/workflows/build.yml` находится в корне репозитория.
3. Выполни `git push` или запусти workflow вручную во вкладке Actions.
4. Скачай artifact `copycat-schematic-fix`.

JAR собирается в `build/libs/`.

## Среда

- Minecraft 1.21.1
- NeoForge 21.1.219
- Java 21
- Create 6.0.10
- Gradle 8.10.2

Локальная Gradle-компиляция в среде подготовки не выполнялась. Компиляцию необходимо
подтвердить первым запуском GitHub Actions.
