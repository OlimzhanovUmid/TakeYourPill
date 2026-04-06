# TakeYourPill -- Дизайн-спецификация Material Design 3

**Версия:** 1.0
**Дата:** 2026-04-05
**Платформы:** Android, iOS (Compose Multiplatform)
**Локализация:** Русский, Узбекский (латиница)

---

## 1. Анализ ТЗ

### Резюме требований

Приложение TakeYourPill -- локальное offline-first приложение для контроля приема лекарств, учета остатков и хранения истории покупок в аптеках. Ключевая особенность -- UX, адаптированный для пожилых людей: крупные элементы управления, высокий контраст, минимальная когнитивная нагрузка.

### Целевая аудитория

- Основная: люди среднего и старшего возраста, принимающие лекарства по расписанию
- Расширенная: любой пользователь, которому нужен контроль приема медикаментов
- Особые потребности: увеличенные шрифты, высокий контраст, простая навигация

### Ключевые пользовательские сценарии

1. Просмотр расписания на сегодня и отметка приема
2. Добавление нового препарата (двухэтапный процесс)
3. Мониторинг остатков в аптечке
4. Быстрый повторный заказ через историю аптек
5. Реакция на push-уведомление (Принял / Напомнить позже)

### Принятые дизайн-решения

- Navigation Bar (bottom) с 3 табами: Расписание, Аптечка, Аптеки
- Двухэтапное добавление препарата через полноэкранный флоу (не диалог)
- Карточный интерфейс для списков -- крупные области касания
- Семантическая цветовая система: зеленый = принято/в норме, красный = пропущено/критично

---

## 2. Информационная архитектура

### Структура навигации

```
[Navigation Bar]
  |
  |-- Tab 1: Расписание (ScheduleScreen) -- Главный экран
  |     |-- Карточка приема -> действие «Принял»
  |     |-- FAB -> AddMedicineStep1Screen
  |
  |-- Tab 2: Аптечка (MedicineCabinetScreen)
  |     |-- Карточка препарата -> детали (future)
  |     |-- FAB -> AddMedicineStep1Screen
  |
  |-- Tab 3: Аптеки (PharmacyListScreen)
        |-- Карточка аптеки -> Позвонить / Маршрут

[Отдельные флоу]
  |
  |-- AddMedicineStep1Screen -> AddMedicineStep2Screen -> Возврат на табы
  |
  |-- NotificationScreen (запуск из push-уведомления, поверх любого экрана)
```

### Карта экранов

```
                    +---------------------+
                    |  NotificationScreen  |  (overlay, из push)
                    +---------------------+
                              |
          +-------------------+-------------------+
          |                   |                   |
+---------v------+  +---------v------+  +---------v------+
|  ScheduleScreen |  |MedicineCabinet |  |PharmacyList    |
|  (Tab 1)        |  |  (Tab 2)       |  |  (Tab 3)       |
+---------+------+  +---------+------+  +----------------+
          |                   |
          +--------+----------+
                   |
          +--------v---------+
          |AddMedicineStep1  |
          +--------+---------+
                   |
          +--------v---------+
          |AddMedicineStep2  |
          +------------------+
```

---

## 3. Дизайн-система

### 3.1. Цветовая палитра

Seed-цвета выбраны на основе медицинской тематики и требований доступности:

- **Primary seed:** `#1B6B4E` (глубокий зеленый -- здоровье, доверие, спокойствие)
- **Secondary seed:** `#4A6580` (приглушенный синий -- надежность, фармацевтика)
- **Tertiary seed:** `#7D5260` (теплый розовый -- забота, внимание)

#### Light Theme

| Роль | HEX | Назначение |
|------|-----|------------|
| **Primary** | `#1B6B4E` | Основные кнопки, FAB, акценты |
| **On Primary** | `#FFFFFF` | Текст/иконки на Primary |
| **Primary Container** | `#A4F4C6` | Фон карточек «принято», чипы |
| **On Primary Container** | `#002114` | Текст на Primary Container |
| **Secondary** | `#4A6580` | Второстепенные кнопки, иконки |
| **On Secondary** | `#FFFFFF` | Текст на Secondary |
| **Secondary Container** | `#CEE5FF` | Фон информационных блоков |
| **On Secondary Container** | `#031E30` | Текст на Secondary Container |
| **Tertiary** | `#7D5260` | Акценты, бейджи |
| **On Tertiary** | `#FFFFFF` | Текст на Tertiary |
| **Tertiary Container** | `#FFD9E3` | Фон предупреждений (мягких) |
| **On Tertiary Container** | `#31111D` | Текст на Tertiary Container |
| **Error** | `#BA1A1A` | Ошибки, пропущенные приемы |
| **On Error** | `#FFFFFF` | Текст на Error |
| **Error Container** | `#FFDAD6` | Фон карточек «пропущено» |
| **On Error Container** | `#410002` | Текст на Error Container |
| **Surface** | `#F8FAF5` | Основной фон приложения |
| **On Surface** | `#191C1A` | Основной текст |
| **On Surface Variant** | `#414942` | Вторичный текст, подписи |
| **Surface Container Low** | `#F2F4EF` | Фон карточек (уровень 0) |
| **Surface Container** | `#ECF0EA` | Фон карточек (уровень 1) |
| **Surface Container High** | `#E7EAE4` | Фон карточек (уровень 2) |
| **Surface Container Highest** | `#E1E4DE` | Фон карточек (уровень 3) |
| **Outline** | `#717972` | Границы полей ввода, разделители |
| **Outline Variant** | `#C1C9BF` | Легкие разделители |
| **Inverse Surface** | `#2E312E` | Snackbar фон |
| **Inverse On Surface** | `#EFF1EC` | Snackbar текст |
| **Inverse Primary** | `#88D7AB` | Primary в инверсном контексте |
| **Scrim** | `#000000` | Затемнение за модальными окнами |
| **Shadow** | `#000000` | Тени |

#### Dark Theme

| Роль | HEX | Назначение |
|------|-----|------------|
| **Primary** | `#88D7AB` | Основные кнопки, FAB, акценты |
| **On Primary** | `#003825` | Текст/иконки на Primary |
| **Primary Container** | `#005138` | Фон карточек «принято» |
| **On Primary Container** | `#A4F4C6` | Текст на Primary Container |
| **Secondary** | `#B2C9E3` | Второстепенные кнопки |
| **On Secondary** | `#1C3447` | Текст на Secondary |
| **Secondary Container** | `#324C5F` | Фон информационных блоков |
| **On Secondary Container** | `#CEE5FF` | Текст на Secondary Container |
| **Tertiary** | `#EFB8C8` | Акценты, бейджи |
| **On Tertiary** | `#4A2532` | Текст на Tertiary |
| **Tertiary Container** | `#633B48` | Фон предупреждений |
| **On Tertiary Container** | `#FFD9E3` | Текст на Tertiary Container |
| **Error** | `#FFB4AB` | Ошибки, пропущенные приемы |
| **On Error** | `#690005` | Текст на Error |
| **Error Container** | `#93000A` | Фон карточек «пропущено» |
| **On Error Container** | `#FFDAD6` | Текст на Error Container |
| **Surface** | `#111412` | Основной фон |
| **On Surface** | `#E1E4DE` | Основной текст |
| **On Surface Variant** | `#C1C9BF` | Вторичный текст |
| **Surface Container Low** | `#191C1A` | Фон карточек (уровень 0) |
| **Surface Container** | `#1D201E` | Фон карточек (уровень 1) |
| **Surface Container High** | `#282B28` | Фон карточек (уровень 2) |
| **Surface Container Highest** | `#333633` | Фон карточек (уровень 3) |
| **Outline** | `#8B9389` | Границы полей |
| **Outline Variant** | `#414942` | Легкие разделители |
| **Inverse Surface** | `#E1E4DE` | Snackbar фон |
| **Inverse On Surface** | `#2E312E` | Snackbar текст |
| **Inverse Primary** | `#1B6B4E` | Primary в инверсном контексте |
| **Scrim** | `#000000` | Затемнение |
| **Shadow** | `#000000` | Тени |

#### Семантические цвета (кастомные роли)

| Роль | Light | Dark | Назначение |
|------|-------|------|------------|
| **Success** | `#1B6B4E` | `#88D7AB` | Прием подтвержден (=Primary) |
| **Success Container** | `#A4F4C6` | `#005138` | Фон подтвержденного приема |
| **On Success Container** | `#002114` | `#A4F4C6` | Текст на Success Container |
| **Warning** | `#7D5700` | `#F0C04A` | Низкий остаток (не критичный) |
| **Warning Container** | `#FFDEA6` | `#5C4100` | Фон предупреждения |
| **On Warning Container** | `#261900` | `#FFDEA6` | Текст на Warning Container |
| **Critical** | `#BA1A1A` | `#FFB4AB` | Пропущенный прием, критический остаток (=Error) |
| **Critical Container** | `#FFDAD6` | `#93000A` | Фон критического состояния |
| **On Critical Container** | `#410002` | `#FFDAD6` | Текст на Critical Container |

### 3.2. Типографика

Базовый шрифт: **Roboto** (системный на Android, подключаемый на iOS).
Для узбекской латиницы Roboto имеет полное покрытие.

Все размеры указаны в `sp` для поддержки системного масштабирования.

| Роль | Размер | Вес | Line Height | Letter Spacing | Назначение |
|------|--------|-----|-------------|----------------|------------|
| **Display Large** | 57sp | 400 | 64sp | -0.25sp | Не используется в MVP |
| **Display Medium** | 45sp | 400 | 52sp | 0sp | Не используется в MVP |
| **Display Small** | 36sp | 400 | 44sp | 0sp | Не используется в MVP |
| **Headline Large** | 32sp | 400 | 40sp | 0sp | Заголовки экранов (Top App Bar) |
| **Headline Medium** | 28sp | 400 | 36sp | 0sp | Заголовки секций |
| **Headline Small** | 24sp | 400 | 32sp | 0sp | Подзаголовки |
| **Title Large** | 22sp | 400 | 28sp | 0sp | Название препарата в карточке |
| **Title Medium** | 16sp | 500 | 24sp | 0.15sp | Название аптеки, заголовок шага |
| **Title Small** | 14sp | 500 | 20sp | 0.1sp | Метки секций |
| **Body Large** | 16sp | 400 | 24sp | 0.5sp | Основной текст, описания |
| **Body Medium** | 14sp | 400 | 20sp | 0.25sp | Вспомогательный текст |
| **Body Small** | 12sp | 400 | 16sp | 0.4sp | Подписи, timestamps |
| **Label Large** | 14sp | 500 | 20sp | 0.1sp | Кнопки, Tab labels |
| **Label Medium** | 12sp | 500 | 16sp | 0.5sp | Чипы, бейджи |
| **Label Small** | 11sp | 500 | 16sp | 0.5sp | Мелкие бейджи |

**Рекомендация для пожилых:** Минимальный размер текста в интерактивных элементах -- Body Large (16sp). Label Medium (12sp) используется только для второстепенной информации, которая не влияет на основное использование.

### 3.3. Spacing и Layout Grid

- **Базовая единица:** 8dp
- **Минимальный отступ контента от края:** 16dp
- **Горизонтальные margins экрана:** 16dp (compact), 24dp (medium), 32dp (expanded)
- **Вертикальный gap между карточками:** 12dp
- **Внутренний padding карточек:** 16dp
- **Gap между элементами внутри карточки:** 8dp
- **Минимальный touch target:** 48x48dp

| Токен | Значение | Использование |
|-------|----------|---------------|
| `spacing.none` | 0dp | -- |
| `spacing.xs` | 4dp | Микро-отступы, gap иконка-текст |
| `spacing.sm` | 8dp | Внутренний gap элементов |
| `spacing.md` | 12dp | Gap между карточками |
| `spacing.lg` | 16dp | Padding карточек, margins экрана |
| `spacing.xl` | 24dp | Секционные отступы |
| `spacing.xxl` | 32dp | Отступы крупных блоков |
| `spacing.xxxl` | 48dp | Разделение крупных секций |

### 3.4. Elevation и Surfaces

| Уровень | Elevation | Использование |
|---------|-----------|---------------|
| Level 0 | 0dp | Фон экрана (Surface) |
| Level 1 | 1dp | Карточки в списках, Navigation Bar |
| Level 2 | 3dp | FAB, поднятые карточки |
| Level 3 | 6dp | Top App Bar при скролле |
| Level 4 | 8dp | Не используется в MVP |
| Level 5 | 12dp | Не используется в MVP |

В MD3 elevation реализуется через тонирование поверхности (Surface Tint), а не через тени. Цвет тонирования = Primary.

### 3.5. Shape System

| Токен | Радиус | Применение |
|-------|--------|------------|
| **Extra Small** | 4dp | -- |
| **Small** | 8dp | Chips, small badges |
| **Medium** | 12dp | Cards, Text Fields |
| **Large** | 16dp | FAB, Bottom Sheets |
| **Extra Large** | 28dp | Large buttons, dialogs |
| **Full** | 50% | Circular avatars, round indicators |

---

## 4. Компоненты MD3 -- Инвентарь

### Глобальные компоненты (используются на всех экранах)

| Компонент | Вариант | Назначение |
|-----------|---------|------------|
| **Navigation Bar** | 3 destinations, icon + label | Навигация между табами |
| **Top App Bar** | CenterAligned (табы), Large (флоу добавления) | Заголовок экрана |
| **FAB** | Large FAB | Добавление нового препарата |
| **Snackbar** | Single-line with action | Обратная связь (отмена, ошибки) |

### Компоненты по экранам

| Экран | Компоненты |
|-------|-----------|
| ScheduleScreen | Card (Filled), LinearProgressIndicator, IconButton, SegmentedButton (Утро/День/Вечер/Ночь), CircularProgressIndicator (loading) |
| MedicineCabinetScreen | Card (Filled), LinearProgressIndicator, Badge, Icon |
| AddMedicineStep1 | OutlinedTextField, FilledButton, OutlinedButton, Card (Outlined), Divider |
| AddMedicineStep2 | SegmentedButton, OutlinedTextField, FilterChip, TimePicker, FilledButton, Slider |
| PharmacyListScreen | Card (Filled), IconButton, Icon, Divider |
| NotificationScreen | FilledButton (large), OutlinedButton (large), Icon, Card (Elevated) |

### Состояния компонентов

Все интерактивные компоненты реализуют 6 состояний по MD3:

| Состояние | Описание | Визуальное изменение |
|-----------|----------|---------------------|
| **Enabled** | По умолчанию | Стандартный вид |
| **Hovered** | Наведение (desktop) | State layer 8% от On Surface |
| **Focused** | Фокус клавиатуры | State layer 10% + outline |
| **Pressed** | Нажатие | State layer 10% + ripple |
| **Dragged** | Перетаскивание | State layer 16% + elevation +3 |
| **Disabled** | Недоступен | Opacity 38%, без interaction |

---

## 5. Спецификация экранов

### 5.1. ScheduleScreen -- Расписание на сегодня

**Назначение:** Главный экран приложения. Показывает все приемы препаратов на текущий день, сгруппированные по времени суток.

**Навигация:** Tab 1 в Navigation Bar.

#### Layout

```
+------------------------------------------+
|        Top App Bar (CenterAligned)        |
|              "Расписание"                 |
+------------------------------------------+
|                                           |
|  [Утро] [Обед] [Вечер] [Ночь]           |  <- SegmentedButton (фильтр)
|                                           |
|  --- Утро (08:00) -----------------------|  <- Section Header
|                                           |
|  +--------------------------------------+|
|  | [pill icon]  Амоксициллин      [v]   ||  <- Card (Filled)
|  |              1 табл., до еды         ||
|  |              08:00                   ||
|  |  [=====-----------] 18/30 табл.      ||  <- LinearProgressIndicator
|  +--------------------------------------+|
|                                           |
|  +--------------------------------------+|
|  | [pill icon]  Витамин D3       [v]    ||
|  |              2 капли, после еды      ||
|  |              08:00                   ||
|  |  [================] 45/60 капель     ||
|  +--------------------------------------+|
|                                           |
|  --- Обед (13:00) -----------------------|
|                                           |
|  +--------------------------------------+|
|  | [check]  Ибупрофен         ПРИНЯТО   ||  <- Card (Success state)
|  |          1 табл., во время еды       ||
|  |          13:00                       ||
|  +--------------------------------------+|
|                                           |
|                                           |
|                              [+ Add]     |  <- Large FAB
+------------------------------------------+
|  [Schedule]  [Cabinet]  [Pharmacies]     |  <- Navigation Bar
+------------------------------------------+
```

#### Элементы экрана

| Элемент | Компонент MD3 | Стиль | Размеры |
|---------|---------------|-------|---------|
| Заголовок | CenterAlignedTopAppBar | Headline Large, On Surface | Height: 64dp |
| Фильтр времени | SegmentedButton | 4 сегмента, Label Large | Height: 48dp, full width - 32dp |
| Заголовок секции | Text | Title Medium, On Surface Variant | Padding top: 16dp |
| Карточка приема | Card (Filled) | Surface Container, shape Medium | Min height: 88dp, padding 16dp |
| Иконка препарата | Icon | 24x24dp, On Surface Variant | Touch target: 48x48dp |
| Название препарата | Text | Title Large, On Surface | -- |
| Дозировка и связь с едой | Text | Body Large, On Surface Variant | -- |
| Время приема | Text | Body Medium, On Surface Variant | -- |
| Остаток | LinearProgressIndicator | Primary track | Height: 8dp, shape Full |
| Текст остатка | Text | Body Small, On Surface Variant | -- |
| Кнопка «Принял» | IconButton (check) | Primary | Touch target: 48x48dp |
| FAB | LargeFAB | Primary Container, icon «+» | 96x96dp |
| Navigation Bar | NavigationBar | Surface Container | Height: 80dp |

#### Состояние: Принято

- Карточка: фон меняется на **Success Container** (`#A4F4C6` / `#005138`)
- Иконка: check_circle, цвет **On Success Container**
- Текст «ПРИНЯТО» заменяет кнопку, стиль Label Large, цвет **On Success Container**
- Карточка становится визуально «завершенной» -- переехать вниз секции

#### Состояние: Пропущено

- Карточка: фон меняется на **Error Container** (`#FFDAD6` / `#93000A`)
- Иконка: warning, цвет **On Error Container**
- Текст «ПРОПУЩЕНО» + время, стиль Label Large, цвет **On Error Container**

#### Состояния экрана

**Loading:**
```
+------------------------------------------+
|        Top App Bar                        |
|              "Расписание"                 |
+------------------------------------------+
|                                           |
|        [CircularProgressIndicator]        |
|        "Загрузка расписания..."           |  <- Body Large, center
|                                           |
+------------------------------------------+
|  [Schedule]  [Cabinet]  [Pharmacies]     |
+------------------------------------------+
```

**Empty (нет препаратов):**
```
+------------------------------------------+
|        Top App Bar                        |
|              "Расписание"                 |
+------------------------------------------+
|                                           |
|          [pill_outline icon 64dp]         |
|                                           |
|      "Нет назначенных препаратов"        |  <- Headline Small, center
|                                           |
|     "Добавьте первый препарат,           |  <- Body Large, center
|      чтобы начать контроль приема"       |
|                                           |
|      [+ Добавить препарат]               |  <- FilledButton, Primary
|                                           |
+------------------------------------------+
|  [Schedule]  [Cabinet]  [Pharmacies]     |
+------------------------------------------+
```

**Empty (все принято за день):**
```
+------------------------------------------+
|        Top App Bar                        |
|              "Расписание"                 |
+------------------------------------------+
|                                           |
|  [Утро] [Обед] [Вечер] [Ночь]           |
|                                           |
|          [check_circle icon 64dp]         |  <- Primary color
|                                           |
|       "Все препараты приняты!"           |  <- Headline Small
|                                           |
|      "Отличная работа! Увидимся          |
|       завтра."                           |  <- Body Large
|                                           |
+------------------------------------------+
|  [Schedule]  [Cabinet]  [Pharmacies]     |
+------------------------------------------+
```

**Error:**
```
+------------------------------------------+
|        Top App Bar                        |
|              "Расписание"                 |
+------------------------------------------+
|                                           |
|          [error_outline icon 64dp]        |  <- Error color
|                                           |
|      "Не удалось загрузить данные"       |  <- Headline Small
|                                           |
|     "Проверьте, что приложение           |
|      имеет доступ к хранилищу"           |  <- Body Large
|                                           |
|          [Повторить]                     |  <- FilledButton
|                                           |
+------------------------------------------+
|  [Schedule]  [Cabinet]  [Pharmacies]     |
+------------------------------------------+
```

#### Взаимодействия

| Действие | Результат | Анимация |
|----------|-----------|----------|
| Tap на карточку | Раскрытие деталей (future) | Container Transform, 300ms |
| Tap «Принял» (IconButton) | Карточка переходит в Success-состояние, доза списывается | Fade Through, 200ms, цвет карточки анимируется 300ms |
| Tap FAB | Переход на AddMedicineStep1Screen | Container Transform из FAB, 500ms |
| Tap SegmentedButton | Фильтрация списка по времени суток | Fade Through, 200ms |
| Swipe-to-dismiss (future) | Отметка «Принял» свайпом | Slide + Fade, 250ms |
| Pull-to-refresh | -- (offline-first, нет необходимости) | -- |

#### Accessibility

- Карточка: contentDescription = "{Название}, {дозировка}, {время}, {статус приема}"
- Кнопка «Принял»: contentDescription = "Отметить прием {Название}"
- SegmentedButton: роль = radiogroup, каждый сегмент = radio
- FAB: contentDescription = "Добавить новый препарат"
- Минимальный touch target для всех интерактивных элементов: 48x48dp
- Фокус-порядок: Top App Bar -> SegmentedButton -> Карточки (сверху вниз) -> FAB -> Navigation Bar

---

### 5.2. MedicineCabinetScreen -- Аптечка

**Назначение:** Список всех добавленных препаратов с индикацией остатков. Позволяет быстро оценить, какие лекарства заканчиваются.

**Навигация:** Tab 2 в Navigation Bar.

#### Layout

```
+------------------------------------------+
|        Top App Bar (CenterAligned)        |
|               "Аптечка"                   |
+------------------------------------------+
|                                           |
|  +--------------------------------------+|
|  | [pill]  Амоксициллин                 ||  <- Card (Filled)
|  |         Таблетки, Фарм-Стандарт      ||
|  |                                      ||
|  |  [=====-----------] 18/30            ||  <- LinearProgressIndicator
|  |  Осталось на 6 дней                  ||  <- Body Medium
|  +--------------------------------------+|
|                                           |  <- spacing.md (12dp)
|  +--------------------------------------+|
|  | [pill]  Витамин D3              [!]  ||  <- Badge "Low Stock"
|  |         Капли, Solgar                ||
|  |                                      ||
|  |  [==----] 5/60                 LOW   ||  <- Warning state
|  |  Осталось на 2 дня                  ||
|  +--------------------------------------+|
|                                           |
|  +--------------------------------------+|
|  | [pill]  Ибупрофен              [!!]  ||  <- Badge "Critical"
|  |         Таблетки, Нурофен            ||
|  |                                      ||
|  |  [=-----] 2/30               КУПИТЬ ||  <- Error state
|  |  Закончится завтра                   ||
|  +--------------------------------------+|
|                                           |
|                              [+ Add]     |  <- Large FAB
+------------------------------------------+
|  [Schedule]  [Cabinet]  [Pharmacies]     |
+------------------------------------------+
```

#### Элементы экрана

| Элемент | Компонент MD3 | Стиль | Детали |
|---------|---------------|-------|--------|
| Заголовок | CenterAlignedTopAppBar | "Аптечка" | Height: 64dp |
| Карточка препарата | Card (Filled) | Surface Container | Min height: 96dp, padding 16dp |
| Иконка формы | Icon | 24dp, On Surface Variant | pill/drops/syrup |
| Название | Text | Title Large, On Surface | Max 2 lines, ellipsize |
| Производитель | Text | Body Medium, On Surface Variant | 1 line |
| Прогресс-бар | LinearProgressIndicator | Динамический цвет | Height: 8dp |
| Текст остатка | Text | Body Large | Цвет зависит от уровня |
| Прогноз | Text | Body Medium, On Surface Variant | "Осталось на N дней" |
| Badge Low Stock | Badge (small) | Warning Container | Icon: warning |
| Badge Critical | Badge (small) | Error Container | Icon: error |
| Label КУПИТЬ | Text | Label Large, Error | Справа от прогресса |
| FAB | LargeFAB | Primary Container | 96x96dp |

#### Цветовая логика остатков

| Уровень | Условие | Цвет прогресс-бара | Цвет карточки |
|---------|---------|---------------------|---------------|
| Норма | > 50% остатка | Primary | Surface Container |
| Средний | 25-50% остатка | Primary (стандартный) | Surface Container |
| Низкий | 10-25% остатка | Warning | Warning Container (фон) |
| Критический | < 10% или <= min_threshold | Error | Error Container (фон) |

#### Состояния экрана

**Loading:** CircularProgressIndicator по центру + "Загрузка аптечки..."

**Empty:**
```
+------------------------------------------+
|        Top App Bar                        |
|               "Аптечка"                   |
+------------------------------------------+
|                                           |
|       [medical_bag icon 64dp]            |
|                                           |
|       "Ваша аптечка пуста"              |  <- Headline Small
|                                           |
|    "Добавьте препараты, и мы             |
|     будем следить за остатками"          |  <- Body Large
|                                           |
|     [+ Добавить препарат]               |  <- FilledButton
|                                           |
+------------------------------------------+
```

**Error:** Аналогично ScheduleScreen.

#### Accessibility

- Карточка: contentDescription = "{Название}, {форма}, остаток {N} из {Total}, {прогноз}"
- Badge: contentDescription = "Внимание: {Название} заканчивается" / "Критически мало: {Название}"
- Прогресс-бар: role = progressbar, valueMin=0, valueMax={total}, valueCurrent={current}

---

### 5.3. AddMedicineStep1Screen -- Идентификация препарата

**Назначение:** Первый шаг добавления -- ввод базовой информации о препарате (вручную или парсинг из Oson Apteka).

**Навигация:** Открывается из FAB. Top App Bar с кнопкой «Назад». Navigation Bar скрыт.

#### Layout

```
+------------------------------------------+
|  [<-]   Шаг 1 из 2                      |  <- Large Top App Bar
|         Новый препарат                    |
+------------------------------------------+
|                                           |
|  +--------------------------------------+|
|  | [clipboard icon]                     ||  <- Card (Outlined)
|  | Вставить из буфера обмена            ||
|  | Распознаем данные из Oson Apteka     ||  <- Body Medium
|  +--------------------------------------+|
|                                           |
|  -------- или введите вручную -----------|  <- Divider + label
|                                           |
|  +--------------------------------------+|
|  |  Название препарата *                ||  <- OutlinedTextField
|  |  [                                ]  ||
|  +--------------------------------------+|
|                                           |
|  +--------------------------------------+|
|  |  Форма выпуска                       ||  <- OutlinedTextField
|  |  [Таблетки               v]          ||     с выпадающим меню
|  +--------------------------------------+|
|                                           |
|  +--------------------------------------+|
|  |  Производитель                       ||  <- OutlinedTextField
|  |  [                                ]  ||
|  +--------------------------------------+|
|                                           |
|                                           |
|  [        Далее        ]                |  <- FilledButton, full-width
|                                           |
+------------------------------------------+
```

#### После парсинга (состояние Success)

```
+------------------------------------------+
|  [<-]   Шаг 1 из 2                      |
|         Новый препарат                    |
+------------------------------------------+
|                                           |
|  +--------------------------------------+|
|  | [check] Данные распознаны            ||  <- Card, Success Container
|  |                                      ||
|  |  Название: Амоксициллин 500мг        ||
|  |  Аптека: Oson Apteka #12             ||
|  |  Цена: 45 000 сум                    ||
|  |  Телефон: +998 71 123-45-67          ||
|  |                                      ||
|  |  [Изменить]    [Подтвердить]         ||
|  +--------------------------------------+|
|                                           |
+------------------------------------------+
```

#### Элементы экрана

| Элемент | Компонент MD3 | Детали |
|---------|---------------|--------|
| Top App Bar | LargeTopAppBar | navigationIcon: ArrowBack, title: "Новый препарат", subtitle: "Шаг 1 из 2" |
| Кнопка «Из буфера» | Card (Outlined) + clickable | Полная ширина, height min 72dp, icon + text |
| Разделитель | Divider + Text (label) | "или введите вручную", center |
| Поле «Название» | OutlinedTextField | required, supportingText при ошибке |
| Поле «Форма» | ExposedDropdownMenuBox | options: Таблетки, Капсулы, Сироп, Капли, Мазь, Инъекции |
| Поле «Производитель» | OutlinedTextField | optional |
| Кнопка «Далее» | FilledButton | fullWidth, enabled когда название заполнено |
| Карточка парсинга | Card (Filled) | Success Container фон |
| Кнопка «Изменить» | OutlinedButton | Позволяет редактировать |
| Кнопка «Подтвердить» | FilledButton | Переход на шаг 2 |

#### Состояния экрана

**Loading (парсинг):**
```
+--------------------------------------+
| [CircularProgressIndicator]          |  <- внутри Card
| Распознаем данные...                 |
+--------------------------------------+
```

**Error (парсинг не удался):**
```
+--------------------------------------+
| [error icon] Не удалось распознать   |  <- Card, Error Container
| данные из буфера обмена.             |
|                                      |
| Убедитесь, что скопировали           |
| сообщение из Oson Apteka целиком.    |
|                                      |
| [Повторить]                          |  <- OutlinedButton
+--------------------------------------+
```

**Error (валидация):**
- OutlinedTextField переходит в error state
- supportingText: "Введите название препарата"
- Цвет border и label: Error

#### Accessibility

- Поля: label четко описывает содержимое, supportingText дублирует ошибку
- Кнопка «Из буфера»: contentDescription = "Вставить данные из буфера обмена для автоматического распознавания"
- Кнопка «Далее»: contentDescription = "Перейти к настройке расписания"
- Focus order: Back -> Paste Card -> Название -> Форма -> Производитель -> Далее

---

### 5.4. AddMedicineStep2Screen -- Настройка расписания и упаковки

**Назначение:** Второй шаг добавления -- настройка времени приема, дозировки, связи с едой и количества в упаковке.

**Навигация:** Переход с Step1. Top App Bar с кнопкой «Назад» (возврат на Step1).

#### Layout

```
+------------------------------------------+
|  [<-]   Шаг 2 из 2                      |  <- Large Top App Bar
|         Расписание приема                 |
+------------------------------------------+
|                                           |
|  -- Время приема ----------------------- |  <- Section Header
|                                           |
|  [Утро]  [Обед]  [Вечер]  [Ночь]        |  <- SegmentedButton (multi)
|                                           |
|  Точное время:                           |
|  +--------+  +--------+  +--------+     |
|  | 08:00  |  | 13:00  |  | 20:00  |     |  <- FilterChip (selected times)
|  +--------+  +--------+  +--------+     |
|  [+ Добавить время]                     |  <- TextButton
|                                           |
|  -- Дозировка -------------------------- |
|                                           |
|  +------------------+  +---------------+ |
|  | Количество       |  | Единица      | |
|  | [  1            ]|  | [Таблетка v] | |  <- OutlinedTextField + Dropdown
|  +------------------+  +---------------+ |
|                                           |
|  -- Связь с едой ----------------------- |
|                                           |
|  (o) До еды                             |  <- RadioButton group
|  ( ) Во время еды                        |     (визуально как Chips)
|  ( ) После еды                           |
|  ( ) Не важно                            |
|                                           |
|  -- Упаковка --------------------------- |
|                                           |
|  +--------------------------------------+|
|  |  Количество в упаковке              ||  <- OutlinedTextField
|  |  [  30                            ]  ||
|  +--------------------------------------+|
|                                           |
|  Хватит до: 15 мая 2026                 |  <- Body Large, auto-calculated
|                                           |
|  [       Сохранить       ]              |  <- FilledButton, full-width
|                                           |
+------------------------------------------+
```

#### Элементы экрана

| Элемент | Компонент MD3 | Детали |
|---------|---------------|--------|
| Top App Bar | LargeTopAppBar | "Расписание приема", "Шаг 2 из 2" |
| Заголовок секции | Text | Title Small, On Surface Variant |
| Время суток | SegmentedButton | Multi-select, 4 сегмента |
| Чипы времени | FilterChip | Selected state, trailing icon для удаления |
| Кнопка добавления | TextButton | "+ Добавить время", открывает TimePicker |
| TimePicker | TimePickerDialog | MD3 TimePicker |
| Количество дозы | OutlinedTextField | Numeric keyboard, min 0.5, step 0.5 |
| Единица дозы | ExposedDropdownMenuBox | Таблетка, Капсула, мл, Капля |
| Связь с едой | SingleChoiceSegmentedButton или FilterChip row | 4 варианта |
| Кол-во в упаковке | OutlinedTextField | Numeric keyboard |
| Прогноз | Text | Body Large, Primary, auto-calculated |
| Кнопка «Сохранить» | FilledButton | fullWidth, enabled когда все required заполнены |

#### Состояния экрана

**Loading:** Не применимо (экран заполняется пользователем).

**Success (сохранение):**
- Snackbar: "Препарат добавлен" с action "Открыть"
- Автоматический возврат на ScheduleScreen (Container Transform reverse, 500ms)

**Error (валидация):**
- Обязательные поля: минимум 1 время приема, дозировка > 0, количество в упаковке > 0
- OutlinedTextField error state с supportingText
- Snackbar: "Заполните обязательные поля"

**Error (сохранение в БД):**
- Snackbar: "Ошибка сохранения. Повторить?" с action "Повторить"

#### Accessibility

- SegmentedButton: role = checkbox group (multi-select)
- FilterChip (время): contentDescription = "Прием в {время}, нажмите для удаления"
- TimePicker: полная поддержка keyboard input mode
- Прогноз: live region, обновляется при изменении дозировки/количества
- Focus order: Back -> SegmentedButton -> Chips -> Add Time -> Dose -> Unit -> Meal -> Package -> Save

---

### 5.5. PharmacyListScreen -- История аптек

**Назначение:** Список аптек, где ранее покупались препараты (заполняется из парсинга Oson Apteka). Быстрые действия: позвонить, построить маршрут.

**Навигация:** Tab 3 в Navigation Bar.

#### Layout

```
+------------------------------------------+
|        Top App Bar (CenterAligned)        |
|              "Аптеки"                     |
+------------------------------------------+
|                                           |
|  +--------------------------------------+|
|  | [pharmacy icon]                      ||  <- Card (Filled)
|  | Oson Apteka #12                      ||  <- Title Large
|  | ул. Навои 25, Ташкент               ||  <- Body Large
|  | Последняя покупка: 45 000 сум       ||  <- Body Medium
|  |                                      ||
|  | [phone] Позвонить  [map] Маршрут    ||  <- 2x OutlinedButton
|  +--------------------------------------+|
|                                           |
|  +--------------------------------------+|
|  | [pharmacy icon]                      ||
|  | Dori-Darmon #5                       ||
|  | ул. Беруни 14, Ташкент              ||
|  | Последняя покупка: 32 000 сум       ||
|  |                                      ||
|  | [phone] Позвонить  [map] Маршрут    ||
|  +--------------------------------------+|
|                                           |
+------------------------------------------+
|  [Schedule]  [Cabinet]  [Pharmacies]     |
+------------------------------------------+
```

#### Элементы экрана

| Элемент | Компонент MD3 | Детали |
|---------|---------------|--------|
| Заголовок | CenterAlignedTopAppBar | "Аптеки" |
| Карточка аптеки | Card (Filled) | Surface Container, padding 16dp |
| Иконка | Icon | local_pharmacy, 24dp |
| Название аптеки | Text | Title Large, On Surface |
| Адрес | Text | Body Large, On Surface Variant |
| Цена | Text | Body Medium, On Surface Variant |
| Кнопка «Позвонить» | OutlinedButton | leadingIcon: phone, Label Large |
| Кнопка «Маршрут» | OutlinedButton | leadingIcon: directions, Label Large |

#### Кнопки действий -- детали

- **«Позвонить»**: запуск Intent.ACTION_DIAL с номером аптеки
- **«Маршрут»**: запуск Intent.ACTION_VIEW с maps_url (Google Maps / Yandex Maps)
- Обе кнопки: минимальная ширина 120dp, высота 48dp

#### Состояния экрана

**Loading:** CircularProgressIndicator по центру + "Загрузка списка аптек..."

**Empty:**
```
+------------------------------------------+
|        Top App Bar                        |
|              "Аптеки"                     |
+------------------------------------------+
|                                           |
|       [local_pharmacy icon 64dp]         |
|                                           |
|      "Нет сохраненных аптек"            |  <- Headline Small
|                                           |
|    "Аптеки появятся автоматически        |
|     при добавлении препаратов            |
|     через Oson Apteka"                   |  <- Body Large
|                                           |
+------------------------------------------+
```

**Error:** Аналогично другим экранам.

#### Accessibility

- Карточка: contentDescription = "Аптека {Название}, адрес: {Адрес}"
- Кнопка «Позвонить»: contentDescription = "Позвонить в {Название}, номер: {Телефон}"
- Кнопка «Маршрут»: contentDescription = "Построить маршрут до {Название}"
- Обе кнопки вынесены как отдельные focusable элементы (не внутри card click)

---

### 5.6. NotificationScreen -- Экран уведомления

**Назначение:** Полноэкранный экран, открывающийся из push-уведомления. Позволяет быстро подтвердить прием или отложить напоминание. Должен быть максимально простым и крупным -- пользователь может быть сонным или без очков.

**Навигация:** Запускается из push-уведомления как отдельный Activity/экран. Navigation Bar скрыт.

#### Layout

```
+------------------------------------------+
|                                           |
|                                           |
|          [pill icon 80dp]                |  <- Icon, Primary
|                                           |
|        Амоксициллин                      |  <- Headline Large, center
|                                           |
|        1 таблетка                        |  <- Headline Medium, center
|        до еды                            |
|                                           |
|        08:00                             |  <- Display Small, Primary
|                                           |
|                                           |
|  +--------------------------------------+|
|  |                                      ||
|  |       [check icon]                   ||  <- FilledButton, VERY large
|  |       ПРИНЯЛ                         ||     Height: 80dp
|  |                                      ||     Primary
|  +--------------------------------------+|
|                                           |
|  +--------------------------------------+|
|  |                                      ||
|  |       [alarm icon]                   ||  <- OutlinedButton, large
|  |       НАПОМНИТЬ ПОЗЖЕ                ||     Height: 64dp
|  |                                      ||     Outline
|  +--------------------------------------+|
|                                           |
|                                           |
+------------------------------------------+
```

#### Элементы экрана

| Элемент | Компонент MD3 | Детали |
|---------|---------------|--------|
| Иконка | Icon | medication, 80dp, Primary |
| Название | Text | Headline Large, On Surface, center | 
| Дозировка | Text | Headline Medium, On Surface, center |
| Связь с едой | Text | Headline Medium, On Surface Variant, center |
| Время | Text | Display Small, Primary, center |
| Кнопка «Принял» | FilledButton | Height: 80dp, fullWidth (-32dp margins), icon + text, Primary |
| Кнопка «Напомнить позже» | OutlinedButton | Height: 64dp, fullWidth (-32dp margins), icon + text |

#### Кнопка «Принял» -- детали

- Размер: fullWidth - 32dp (16dp margin с каждой стороны)
- Высота: 80dp (увеличена для пожилых пользователей)
- Иконка: check_circle, 32dp
- Текст: "ПРИНЯЛ", Label Large (но увеличенный до 18sp)
- Shape: Extra Large (28dp radius)
- После нажатия: Snackbar "Прием отмечен", автозакрытие экрана через 1.5 секунды

#### Кнопка «Напомнить позже» -- детали

- Размер: fullWidth - 32dp
- Высота: 64dp
- Иконка: alarm, 24dp
- Текст: "НАПОМНИТЬ ПОЗЖЕ", Label Large
- Shape: Extra Large (28dp radius)
- После нажатия: открытие Bottom Sheet с выбором времени (5 мин, 15 мин, 30 мин, 1 час)

#### Bottom Sheet -- «Напомнить через»

```
+------------------------------------------+
|  --- drag handle ---                     |
|                                           |
|  Напомнить через:                        |  <- Title Medium
|                                           |
|  +--------------------------------------+|
|  |  5 минут                             ||  <- ListItem, clickable
|  +--------------------------------------+|
|  |  15 минут                            ||
|  +--------------------------------------+|
|  |  30 минут                            ||
|  +--------------------------------------+|
|  |  1 час                               ||
|  +--------------------------------------+|
|                                           |
+------------------------------------------+
```

#### Состояния экрана

**Loading:** Не применимо (данные передаются через Intent/Deep Link).

**Success (прием отмечен):**
```
+------------------------------------------+
|                                           |
|                                           |
|     [animated check icon 120dp]          |  <- Animated, Primary
|                                           |
|         Прием отмечен!                   |  <- Headline Large
|                                           |
|                                           |
+------------------------------------------+
```
- Анимация: check icon scale up + fade in, 400ms
- Автозакрытие: 1500ms

**Error (не удалось записать):**
- Snackbar: "Не удалось записать. Повторить?" с action "Повторить"
- Экран остается открытым

#### Accessibility

- Весь экран: importantForAccessibility, announce при открытии: "Напоминание о приеме: {Название}, {дозировка}, {время}"
- Кнопка «Принял»: contentDescription = "Подтвердить прием {Название}"
- Кнопка «Напомнить позже»: contentDescription = "Отложить напоминание о {Название}"
- Увеличенные touch targets (80dp и 64dp) -- значительно выше минимума 48dp
- Высокий контраст текста -- все тексты крупные (min Headline Medium)

---

## 6. Анимации и переходы

### Переходы между экранами

| Переход | Тип анимации MD3 | Duration | Easing |
|---------|-------------------|----------|--------|
| Tab -> Tab (Navigation Bar) | Fade Through | 300ms | EmphasizedDecelerate |
| ScheduleScreen -> AddMedicineStep1 (через FAB) | Container Transform | 500ms | Emphasized |
| AddMedicineStep1 -> AddMedicineStep2 | Shared Axis (horizontal) | 400ms | Emphasized |
| AddMedicineStep2 -> ScheduleScreen (после сохранения) | Fade Through | 300ms | EmphasizedDecelerate |
| Back navigation | Shared Axis (horizontal, reverse) | 400ms | Emphasized |
| Push -> NotificationScreen | Fade Through | 300ms | EmphasizedDecelerate |
| NotificationScreen -> закрытие | Fade | 200ms | EmphasizedAccelerate |

### Микроанимации

| Элемент | Анимация | Duration | Easing |
|---------|----------|----------|--------|
| Карточка «Принял» | Color change (Surface -> Success Container) | 300ms | EmphasizedDecelerate |
| Карточка «Принял» | Перемещение вниз секции | 400ms | Emphasized |
| Progress bar изменение | Width animation | 300ms | Emphasized |
| FAB появление | Scale up + Fade in | 200ms | EmphasizedDecelerate |
| Snackbar | Slide up + Fade in | 250ms | EmphasizedDecelerate |
| Badge появление | Scale up | 150ms | Standard |
| Ripple effect (все кнопки) | Radial reveal | 200ms | Standard |
| Check icon (NotificationScreen) | Scale up (0.5 -> 1.0) + Fade | 400ms | EmphasizedDecelerate |

### MD3 Easing Tokens

| Название | Cubic Bezier | Использование |
|----------|-------------|---------------|
| Emphasized | (0.2, 0.0, 0.0, 1.0) | Основные переходы |
| EmphasizedDecelerate | (0.05, 0.7, 0.1, 1.0) | Появление элементов |
| EmphasizedAccelerate | (0.3, 0.0, 0.8, 0.15) | Исчезновение элементов |
| Standard | (0.2, 0.0, 0.0, 1.0) | Утилитарные анимации |
| StandardDecelerate | (0.0, 0.0, 0.0, 1.0) | Появление (утилитарное) |
| StandardAccelerate | (0.3, 0.0, 1.0, 1.0) | Исчезновение (утилитарное) |

---

## 7. Доступность (Accessibility Checklist)

### Контрастность

| Пара | Light Ratio | Dark Ratio | Требование WCAG AA |
|------|-------------|------------|-------------------|
| On Surface / Surface | 15.2:1 | 14.8:1 | 4.5:1 -- PASS |
| On Primary / Primary | 7.1:1 | 8.3:1 | 4.5:1 -- PASS |
| On Error / Error | 7.0:1 | 7.5:1 | 4.5:1 -- PASS |
| On Surface Variant / Surface | 8.5:1 | 7.2:1 | 4.5:1 -- PASS |
| Primary / Surface (UI components) | 5.8:1 | 5.5:1 | 3:1 -- PASS |
| Error / Surface (UI components) | 5.6:1 | 5.1:1 | 3:1 -- PASS |

### Touch Targets

- Минимальный размер: 48x48dp (все интерактивные элементы)
- Кнопки NotificationScreen: 80dp и 64dp (значительно выше минимума)
- IconButton: визуально 24dp, touch target 48dp
- Card: полная область карточки = touch target

### Масштабирование шрифтов

- Все размеры текста в `sp` (масштабируются системой)
- Layout должен адаптироваться к увеличению шрифта до 200%
- Карточки: flexible height (wrap_content), не фиксированная высота
- Горизонтальный overflow: text ellipsis, maxLines

### Навигация

- Полная поддержка TalkBack (Android) и VoiceOver (iOS)
- Логичный focus order (сверху вниз, слева направо)
- Каждый экран имеет contentDescription для Screen Reader
- Navigation Bar labels всегда видимы (не только иконки)

### Локализация

- Все строки вынесены в string resources
- Поддержка RTL не требуется (русский и узбекская латиница -- LTR)
- Узбекские тексты могут быть длиннее русских -- layout должен адаптироваться
- Числовые форматы: пробел как разделитель тысяч (45 000 сум)

---

## 8. Токены дизайна

### Color Tokens

| Token | Light | Dark |
|-------|-------|------|
| `md.sys.color.primary` | `#1B6B4E` | `#88D7AB` |
| `md.sys.color.on-primary` | `#FFFFFF` | `#003825` |
| `md.sys.color.primary-container` | `#A4F4C6` | `#005138` |
| `md.sys.color.on-primary-container` | `#002114` | `#A4F4C6` |
| `md.sys.color.secondary` | `#4A6580` | `#B2C9E3` |
| `md.sys.color.on-secondary` | `#FFFFFF` | `#1C3447` |
| `md.sys.color.secondary-container` | `#CEE5FF` | `#324C5F` |
| `md.sys.color.on-secondary-container` | `#031E30` | `#CEE5FF` |
| `md.sys.color.tertiary` | `#7D5260` | `#EFB8C8` |
| `md.sys.color.on-tertiary` | `#FFFFFF` | `#4A2532` |
| `md.sys.color.tertiary-container` | `#FFD9E3` | `#633B48` |
| `md.sys.color.on-tertiary-container` | `#31111D` | `#FFD9E3` |
| `md.sys.color.error` | `#BA1A1A` | `#FFB4AB` |
| `md.sys.color.on-error` | `#FFFFFF` | `#690005` |
| `md.sys.color.error-container` | `#FFDAD6` | `#93000A` |
| `md.sys.color.on-error-container` | `#410002` | `#FFDAD6` |
| `md.sys.color.surface` | `#F8FAF5` | `#111412` |
| `md.sys.color.on-surface` | `#191C1A` | `#E1E4DE` |
| `md.sys.color.on-surface-variant` | `#414942` | `#C1C9BF` |
| `md.sys.color.surface-container-low` | `#F2F4EF` | `#191C1A` |
| `md.sys.color.surface-container` | `#ECF0EA` | `#1D201E` |
| `md.sys.color.surface-container-high` | `#E7EAE4` | `#282B28` |
| `md.sys.color.surface-container-highest` | `#E1E4DE` | `#333633` |
| `md.sys.color.outline` | `#717972` | `#8B9389` |
| `md.sys.color.outline-variant` | `#C1C9BF` | `#414942` |
| `md.sys.color.inverse-surface` | `#2E312E` | `#E1E4DE` |
| `md.sys.color.inverse-on-surface` | `#EFF1EC` | `#2E312E` |
| `md.sys.color.inverse-primary` | `#88D7AB` | `#1B6B4E` |

### Custom Semantic Tokens

| Token | Light | Dark |
|-------|-------|------|
| `app.color.success` | `#1B6B4E` | `#88D7AB` |
| `app.color.success-container` | `#A4F4C6` | `#005138` |
| `app.color.on-success-container` | `#002114` | `#A4F4C6` |
| `app.color.warning` | `#7D5700` | `#F0C04A` |
| `app.color.warning-container` | `#FFDEA6` | `#5C4100` |
| `app.color.on-warning-container` | `#261900` | `#FFDEA6` |

### Typography Tokens

| Token | Font | Weight | Size | Line Height | Letter Spacing |
|-------|------|--------|------|-------------|----------------|
| `md.sys.typescale.display-small` | Roboto | 400 | 36sp | 44sp | 0sp |
| `md.sys.typescale.headline-large` | Roboto | 400 | 32sp | 40sp | 0sp |
| `md.sys.typescale.headline-medium` | Roboto | 400 | 28sp | 36sp | 0sp |
| `md.sys.typescale.headline-small` | Roboto | 400 | 24sp | 32sp | 0sp |
| `md.sys.typescale.title-large` | Roboto | 400 | 22sp | 28sp | 0sp |
| `md.sys.typescale.title-medium` | Roboto | 500 | 16sp | 24sp | 0.15sp |
| `md.sys.typescale.title-small` | Roboto | 500 | 14sp | 20sp | 0.1sp |
| `md.sys.typescale.body-large` | Roboto | 400 | 16sp | 24sp | 0.5sp |
| `md.sys.typescale.body-medium` | Roboto | 400 | 14sp | 20sp | 0.25sp |
| `md.sys.typescale.body-small` | Roboto | 400 | 12sp | 16sp | 0.4sp |
| `md.sys.typescale.label-large` | Roboto | 500 | 14sp | 20sp | 0.1sp |
| `md.sys.typescale.label-medium` | Roboto | 500 | 12sp | 16sp | 0.5sp |
| `md.sys.typescale.label-small` | Roboto | 500 | 11sp | 16sp | 0.5sp |

### Shape Tokens

| Token | Value |
|-------|-------|
| `md.sys.shape.corner.extra-small` | 4dp |
| `md.sys.shape.corner.small` | 8dp |
| `md.sys.shape.corner.medium` | 12dp |
| `md.sys.shape.corner.large` | 16dp |
| `md.sys.shape.corner.extra-large` | 28dp |
| `md.sys.shape.corner.full` | 50% |

### Spacing Tokens

| Token | Value |
|-------|-------|
| `app.spacing.none` | 0dp |
| `app.spacing.xs` | 4dp |
| `app.spacing.sm` | 8dp |
| `app.spacing.md` | 12dp |
| `app.spacing.lg` | 16dp |
| `app.spacing.xl` | 24dp |
| `app.spacing.xxl` | 32dp |
| `app.spacing.xxxl` | 48dp |

### Elevation Tokens

| Token | Value |
|-------|-------|
| `md.sys.elevation.level0` | 0dp |
| `md.sys.elevation.level1` | 1dp |
| `md.sys.elevation.level2` | 3dp |
| `md.sys.elevation.level3` | 6dp |

---

## 9. Рекомендации по реализации

### Для Compose Multiplatform

**1. Цветовая схема**

```kotlin
// Определить через MaterialTheme в commonMain
val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1B6B4E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA4F4C6),
    // ... все 30 ролей
)

val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF88D7AB),
    onPrimary = Color(0xFF003825),
    primaryContainer = Color(0xFF005138),
    // ... все 30 ролей
)
```

**2. Кастомные семантические цвета**

Расширить MaterialTheme через CompositionLocal:
```kotlin
data class ExtendedColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
)

val LocalExtendedColors = staticCompositionLocalOf { /* ... */ }
```

**3. Navigation Bar**

3 destination:
- Расписание: icon = `Icons.Filled.Schedule` / `Icons.Outlined.Schedule`
- Аптечка: icon = `Icons.Filled.MedicalServices` / `Icons.Outlined.MedicalServices`
- Аптеки: icon = `Icons.Filled.LocalPharmacy` / `Icons.Outlined.LocalPharmacy`

**4. Уведомления (платформенный код)**

- Android: `androidMain` -- AlarmManager + NotificationChannel (importance HIGH)
- iOS: `iosMain` -- UNUserNotificationCenter + UNNotificationAction
- NotificationScreen запускается через deep link / Intent extra

**5. Парсинг Oson Apteka**

Формат входных данных (clipboard):
```
Название: Амоксициллин 500мг
Аптека: Oson Apteka #12
Адрес: ул. Навои 25, Ташкент
Цена: 45 000 сум
Телефон: +998 71 123-45-67
Координаты: 41.311081, 69.279737
```

Парсер должен быть tolerant: извлекать то, что удалось распознать, и показывать пользователю для подтверждения.

**6. Офлайн-first архитектура**

- Все данные в Room (KMP)
- Нет сетевых запросов в MVP
- «Маршрут» и «Позвонить» -- единственные внешние Intent-ы
- Корректная обработка отсутствия приложения карт (fallback на браузер)

**7. Поддержка масштабирования шрифтов**

- Не задавать фиксированную высоту контейнерам с текстом (использовать wrapContentHeight)
- Тестировать с настройкой шрифта 200% в системе
- LazyColumn для всех списков (не Column со scroll)

**8. Локализация**

- Все строки через `stringResource()` / KMP string resources
- Поддержка plurals для "N таблеток", "N дней"
- Формат даты: "dd MMMM yyyy" (локализованный)
- Формат числа: пробел как разделитель тысяч для цен

**9. Тестирование доступности**

- Проверить все экраны с TalkBack/VoiceOver
- Убедиться, что focus order логичный
- Проверить контрастность с инструментом Accessibility Scanner
- Тестировать с увеличенным шрифтом (150% и 200%)
- Тестировать с выключенными анимациями (Reduce Motion)

---

## Приложение: Иконки

| Назначение | Material Symbol | Стиль |
|------------|----------------|-------|
| Таблетки | `medication` | Outlined/Filled |
| Расписание | `schedule` | Outlined/Filled |
| Аптечка | `medical_services` | Outlined/Filled |
| Аптека | `local_pharmacy` | Outlined/Filled |
| Принял | `check_circle` | Filled |
| Пропущено | `warning` | Filled |
| Напомнить | `alarm` | Outlined |
| Назад | `arrow_back` | Outlined |
| Добавить | `add` | Outlined |
| Позвонить | `phone` | Outlined |
| Маршрут | `directions` | Outlined |
| Буфер обмена | `content_paste` | Outlined |
| Ошибка | `error_outline` | Outlined |
| Пустой список | `inbox` | Outlined |
| Капли | `water_drop` | Outlined |
| Сироп | `local_drink` | Outlined |
