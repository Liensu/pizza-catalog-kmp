# Pizza Catalog — Kotlin Multiplatform / Compose Multiplatform

Интерактивный каталог пиццы для Android и iOS с общим UI на Compose Multiplatform.
Дизайн полностью соответствует Figma-макету, данные загружаются из REST API.

## Функциональность

- **Анимированный splash-экран** — пицца собирается из 8 кусочков при запуске.
- **Карусель пицц** — выбранная пицца в центре, соседние видны по краям экрана;
  при скролле текущая пицца плавно уменьшается, а следующая увеличивается.
- **Выбор размера (S / M / L)** — с анимацией размера пиццы и пересчётом цены;
  выбранный размер сохраняется при перелистывании.
- **Количество и итоговая цена** — пересчёт в реальном времени.
- **Полноэкранный просмотр** — тап по пицце открывает фото на весь экран
  с pinch-to-zoom и панорамированием; двойной тап сбрасывает зум, тап закрывает.
- Все ресурсы (изображения, иконки) экспортированы из Figma-макета.

## Стек

| Слой | Технологии |
| --- | --- |
| UI | Compose Multiplatform (общий для Android и iOS) |
| Архитектура | MVVM: data / domain / presentation |
| Сеть | Ktor Client + kotlinx.serialization |
| Изображения | Coil 3 (OkHttp на Android, Ktor на iOS) |
| Состояние | ViewModel + StateFlow |

API: `https://oursongapp.com/api/pizzas`

## Структура проекта

- `shared/` — общий код: UI, ViewModel, репозиторий, модели.
  - `commonMain/kotlin/.../data` — DTO, маппинг, Ktor-репозиторий.
  - `commonMain/kotlin/.../domain` — доменные модели и расчёт цены.
  - `commonMain/kotlin/.../presentation` — состояние и ViewModel каталога.
  - `commonMain/kotlin/.../App.kt` — весь UI (splash, каталог, карусель, зум).
  - `commonMain/composeResources/drawable` — ассеты из Figma.
- `androidApp/` — точка входа Android.
- `iosApp/` — точка входа iOS (Xcode-проект).

## Запуск

- **Android:** `./gradlew :androidApp:assembleDebug` или запуск конфигурации
  `androidApp` из Android Studio.
- **iOS:** открыть `iosApp/` в Xcode и запустить, либо использовать
  run-конфигурацию iOS в Android Studio (плагин KMP).

## Тесты

```bash
./gradlew :shared:allTests
```

Покрывают маппинг DTO, выбор начального размера, расчёт итоговой цены и
форматирование валюты.
