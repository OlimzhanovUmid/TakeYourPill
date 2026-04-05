# TakeYourPill MVP — Agent Team Design

**Date:** 2026-04-05  
**Project:** TakeYourPill — KMP (Compose Multiplatform) medication tracking app  
**Spec source:** `TechnicalSpec.md`

---

## 1. Цель

Разработать MVP приложения TakeYourPill силами команды специализированных агентов, используя подход «сначала весь дизайн, затем реализация» (Approach 2: параллельный дизайн → фундамент → параллельная реализация фич).

---

## 2. Текущее состояние проекта

- **Модули:** `:sharedUI` (KMP commonMain/androidMain/iosMain) + `:androidApp` (entry point) + `:iosApp`
- **Стек:** Compose Multiplatform 1.10.3, Navigation 3 (type-safe), Room 2.8.4, Koin 4.2.0, kotlinx-datetime 0.7.1
- **Уже готово:** MVI-утилиты (`StateHolder`, `EventProcessor`, `EffectProducer`, `MessageSender`, `TextSource`), тема (`AppTheme`, MaterialKolor), `App.kt` — scaffold без навигации
- **Не реализовано:** DB, навигация, все экраны, уведомления, DI-модули

---

## 3. Команда агентов

| Агент | Специализация |
|---|---|
| `material-design-architect` | Полная дизайн-система MD3 + спецификация всех экранов |
| `navigation-architect` | Граф навигации, экраны, маршруты, Bottom Nav, диалоги |
| `feature-developer` | Реализация фич по ТЗ + дизайн-спек + навигация |

---

## 4. Фазы разработки

### Фаза 0 — Параллельный дизайн

Два агента запускаются **одновременно**, оба читают `TechnicalSpec.md`:

| Агент | Задача | Артефакт |
|---|---|---|
| `material-design-architect` | Дизайн-система MD3 + спецификация всех 6 экранов | `docs/design/ui-spec.md` |
| `navigation-architect` | Полный граф навигации, маршруты, Bottom Nav, диалоги | `docs/design/navigation-spec.md` |

**Вход для `material-design-architect`:**
- `TechnicalSpec.md`
- Аудитория: все возрасты, особый UX для пожилых (крупные элементы)
- Локализация: Узбекский (латиница) + Русский
- Экраны: Schedule, MedicineCabinet, AddStep1, AddStep2, PharmacyList, NotificationScreen

**Вход для `navigation-architect`:**
- `TechnicalSpec.md`
- Framework: Compose Navigation 3 (type-safe, `@Serializable` routes)
- Bottom Nav: 3 таба (Расписание, Аптечка, Аптеки)
- Отдельный граф для NotificationScreen (вход через системное уведомление)

---

### Фаза 1 — Foundation (один `feature-developer`, последовательно)

Читает `TechnicalSpec.md` + `docs/design/ui-spec.md` + `docs/design/navigation-spec.md`.

Реализует:

**Room Database (`core/database`):**
- `AppDatabase` (`@Database`)
- `MedicineEntity` (id, name, manufacturer, form, currentQuantity, minThreshold)
- `ScheduleEntity` (id, medicineId FK, dosage, remindTime, mealRelation enum)
- `PharmacyEntity` (id, name, address, phone, mapsUrl, lastPrice)
- DAOs: `MedicineDao`, `ScheduleDao`, `PharmacyDao`

**Koin DI (`di/`):**
- `databaseModule` — `AppDatabase`, все DAOs
- `repositoryModule` — заглушки репозиториев (интерфейс + Room-реализация)
- `viewModelModule` — регистрация всех ViewModels (заглушки)
- Инициализация в `androidMain` и `iosMain`

**Notification Infrastructure:**
- `expect interface NotificationScheduler` в `commonMain`
- `actual class` в `androidMain` — AlarmManager + `SCHEDULE_EXACT_ALARM`
- `actual class` в `iosMain` — UserNotifications framework

**Navigation Wiring (`App.kt`):**
- `NavHost` с Bottom Navigation (3 таба)
- Пустые графы для всех 4 фич (заглушки-composable)
- `NotificationRoute` доступен вне Bottom Nav

---

### Фаза 2 — Параллельная реализация фич (4 × `feature-developer`)

Каждый агент запускается **одновременно** после завершения Фазы 1.  
Входные данные для каждого: `TechnicalSpec.md` + `ui-spec.md` + `navigation-spec.md` + описание своей фичи ниже.

#### feature-developer #1 — Аптечка + Добавление препарата

**Экраны:** `MedicineCabinetRoute`, `AddMedicineStep1Route`, `AddMedicineStep2Route`

- `MedicineCabinetScreen` — список препаратов с `LazyColumn`, индикатор Low Stock (красный когда `currentQuantity <= minThreshold`), FAB для добавления
- `AddMedicineStep1Screen` — ручной ввод (название, форма, производитель) + кнопка «Вставить из буфера» для парсинга структурированного текста Oson Apteka (Название / Аптека / Цена / Координаты / Телефон)
- `AddMedicineStep2Screen` — дозировка, выбор времени (Утро/Обед/Вечер/Ночь или точное время), связь с едой (BEFORE/DURING/AFTER/NONE), количество в упаковке + автоматический расчёт даты окончания

**MVI:**
- `MedicineCabinetViewModel` : `StateHolder<MedicineCabinetState>`, `EventProcessor<MedicineCabinetEvent>`, `EffectProducer<MedicineCabinetEffect>`, `MessageSender`
- `AddMedicineViewModel` (единый для обоих шагов, `SavedStateHandle` для формы)

#### feature-developer #2 — Расписание

**Экран:** `ScheduleRoute`

- Список приёмов на сегодня, сгруппированных по времени
- Цветовая индикация: зелёный (принят), красный (пропущен), нейтральный (предстоит)
- Поддержка `kotlinx-datetime` для расчёта пропущенных приёмов

**MVI:** `ScheduleViewModel` : `StateHolder<ScheduleState>`, `EventProcessor<ScheduleEvent>`, `EffectProducer<ScheduleEffect>`, `MessageSender`

#### feature-developer #3 — История аптек

**Экран:** `PharmacyListRoute`

- Список аптек с именем, адресом, последней ценой
- Кнопка «Позвонить» → `tel:` intent
- Кнопка «Маршрут» → `geo:` / deep link в Google Maps или Яндекс.Карты
- Добавление аптеки из данных, распознанных на `AddMedicineStep1` (авто-сохранение)

**MVI:** `PharmacyListViewModel` : `StateHolder<PharmacyListState>`, `EventProcessor<PharmacyListEvent>`, `EffectProducer<PharmacyListEffect>`, `MessageSender`

#### feature-developer #4 — Уведомления

**Экран:** `NotificationRoute(scheduleId: Long)` — запускается из системного уведомления

- Отображает название препарата, дозировку, время, связь с едой
- Кнопка «Принял» — списывает дозу из `currentQuantity`, помечает приём как выполненный
- Кнопка «Напомнить позже» — перепланирует уведомление через 15 мин
- Проверка на low-stock после списания → уведомление если `currentQuantity <= minThreshold`
- Подключение `NotificationScheduler` (expect/actual из Foundation)

**MVI:** `NotificationViewModel` : `StateHolder<NotificationState>`, `EventProcessor<NotificationEvent>`, `EffectProducer<NotificationEffect>`, `MessageSender`

---

## 5. Структура пакетов (sharedUI/commonMain)

```
com.uolimzhanov.takeyourpill/
├── core/
│   ├── database/          ← AppDatabase, entities, DAOs
│   ├── domain/            ← Result<T,E>, DataError, shared domain models
│   └── presentation/      ← StateHolder, EventProcessor, EffectProducer, MessageSender, TextSource
│                            (переносится из ui/viewmodels/)
├── feature/
│   ├── medicine/
│   │   ├── domain/        ← Medicine, Schedule, MedicineRepository interface
│   │   ├── data/          ← RoomMedicineRepository, mappers
│   │   └── presentation/  ← ViewModels, States, Events, Effects, Screens
│   ├── pharmacy/
│   │   ├── domain/
│   │   ├── data/
│   │   └── presentation/
│   ├── schedule/
│   │   ├── domain/
│   │   ├── data/
│   │   └── presentation/
│   └── notification/
│       ├── domain/        ← NotificationScheduler interface (expect/actual)
│       └── presentation/  ← NotificationScreen
├── di/                    ← databaseModule, repositoryModule, viewModelModule
├── navigation/            ← Routes (@Serializable), NavGraph wiring
└── theme/                 ← AppTheme, Color (уже есть)
```

---

## 6. MVI-контракт (все ViewModels)

```kotlin
class XxxViewModel(...) : ViewModel(),
    StateHolder<XxxState>     by StateHolderImpl(XxxState()),
    EventProcessor<XxxEvent>,
    EffectProducer<XxxEffect> by UiEffectProducer(),
    MessageSender             by UiMessageSender()
```

`TextSource` расширяется для поддержки строковых ресурсов (локализация RU/UZ):
```kotlin
sealed interface TextSource {
    data class Plain(val text: String) : TextSource
    data class StringResource(val id: org.jetbrains.compose.resources.StringResource) : TextSource
}
```

---

## 7. Навигационные маршруты

```kotlin
@Serializable data object ScheduleRoute
@Serializable data object MedicineCabinetRoute
@Serializable data object AddMedicineStep1Route
@Serializable data class  AddMedicineStep2Route(val medicineId: Long? = null)
@Serializable data object PharmacyListRoute
@Serializable data class  NotificationRoute(val scheduleId: Long)
```

---

## 8. Нефункциональные требования (MVP)

- **Offline-first:** все операции через Room, без сети
- **Шифрование:** SQLCipher для `AppDatabase` (настраивается в Foundation)
- **Уведомления:** `SCHEDULE_EXACT_ALARM` permission + Doze mode handling (Android)
- **Доступность:** min touch target 48dp, поддержка системного масштабирования шрифтов
- **Локализация:** RU + UZ (латиница) через Compose Resources strings
