# TakeYourPill MVP — Phase 0 + Phase 1 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Запустить дизайн-агентов параллельно, затем построить полный фундамент приложения — DB, DI, навигационный граф, платформенные уведомления — на котором feature-agents реализуют фичи.

**Architecture:** Package-based Clean Architecture внутри `:sharedUI` (commonMain). MVI через существующие утилиты: `StateHolder`, `EventProcessor`, `EffectProducer`, `MessageSender`. Все фичи живут в `feature/<name>/{domain,data,presentation}`.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform 1.10.3, Navigation 3 (alpha06, type-safe), Room 2.8.4 KMP, Koin 4.2.0 + koin-annotations, kotlinx-datetime 0.7.1, kotlinx-serialization

---

## Phase 0: Запуск дизайн-агентов (параллельно)

> Оба агента запускаются одновременно. Phase 1 начинается только после получения обоих артефактов.

### Task 0-A: Запустить material-design-architect

**Files:**
- Produces: `docs/design/ui-spec.md`

- [ ] **Step 1: Запустить агента**

  Запусти агента `material-design-architect` со следующим промптом:

  ```
  Создай полную дизайн-систему Material Design 3 и детальную спецификацию экранов
  для приложения TakeYourPill на основе TechnicalSpec.md.

  Экраны для дизайна (6 штук):
  1. ScheduleScreen — список приёмов препаратов на сегодня (главный экран, таб «Расписание»)
  2. MedicineCabinetScreen — список всех препаратов с остатками, индикатор Low Stock
  3. AddMedicineStep1Screen — идентификация препарата + кнопка «Вставить из буфера» (парсинг Oson Apteka)
  4. AddMedicineStep2Screen — настройка расписания (время, дозировка, связь с едой) и учёт упаковки
  5. PharmacyListScreen — история аптек, кнопки «Позвонить» и «Маршрут»
  6. NotificationScreen — экран уведомления «Принял» / «Напомнить позже»

  Особые требования UX:
  - Целевая аудитория включает пожилых людей → крупные элементы (min touch target 48dp), высокий контраст
  - Поддержка системного масштабирования шрифтов
  - Цветовая индикация: зелёный = принято, красный = пропущено или критический остаток
  - Полная поддержка Light и Dark темы
  - Локализация: Русский + Узбекский (латиница)

  Сохрани результат в docs/design/ui-spec.md
  ```

- [ ] **Step 2: Проверить артефакт**

  Убедись что `docs/design/ui-spec.md` создан и содержит:
  - Цветовую палитру (Primary, Secondary, Tertiary + все роли MD3)
  - Типографику
  - Спецификацию каждого из 6 экранов
  - Состояния: loading, empty, error, success

---

### Task 0-B: Запустить navigation-architect

**Files:**
- Produces: `docs/design/navigation-spec.md`

- [ ] **Step 1: Запустить агента**

  Запусти агента `navigation-architect` со следующим промптом:

  ```
  Спроектируй полную навигационную архитектуру для приложения TakeYourPill (Compose Multiplatform).

  Framework: Compose Navigation 3 (org.jetbrains.androidx.navigation3:navigation3-ui:1.0.0-alpha06),
  type-safe маршруты через @Serializable (kotlinx-serialization).

  Структура приложения:
  - Bottom Navigation с 3 табами: «Расписание», «Аптечка», «Аптеки»
  - NotificationScreen — запускается из системного уведомления (вне Bottom Nav)

  Экраны:
  - ScheduleRoute — главный таб
  - MedicineCabinetRoute — таб «Аптечка»
  - AddMedicineStep1Route — дочерний к MedicineCabinet, открывается через FAB
  - AddMedicineStep2Route(medicineId: Long?) — следует за Step1, nullable = новый препарат
  - PharmacyListRoute — таб «Аптеки»
  - NotificationRoute(scheduleId: Long) — вход через deep link из уведомления

  Требования:
  - Определи точный API Navigation 3 alpha06 для NavHost, composable destinations, NavController
  - Укажи как реализовать Bottom Navigation совместно с NavHost
  - Определи back stack поведение для 2-шагового flow добавления препарата
  - Deep link схема для NotificationRoute

  Сохрани результат в docs/design/navigation-spec.md
  ```

- [ ] **Step 2: Проверить артефакт**

  Убедись что `docs/design/navigation-spec.md` создан и содержит:
  - Таблицу экранов с маршрутами и параметрами
  - Навигационный граф (кто куда ведёт)
  - Точный API Navigation 3 для NavHost и composable
  - Deep link схему для NotificationRoute
  - Обработку back stack для Step1 → Step2

---

## Phase 1: Foundation (последовательно, после Phase 0)

> Читай `TechnicalSpec.md`, `docs/design/ui-spec.md`, `docs/design/navigation-spec.md` перед началом.

---

### Task 1: Переименование пакета ui/viewmodels → core/presentation

**Files:**
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/viewmodels/StateHolder.kt`
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/viewmodels/EventProcessor.kt`
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/viewmodels/EffectProducer.kt`
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/viewmodels/MessageSender.kt`
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/viewmodels/TextSource.kt`
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/viewmodels/UiEffect.kt`
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/viewmodels/UiEvent.kt`
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/viewmodels/UiState.kt`
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/App.kt`

- [ ] **Step 1: Обновить package declaration во всех файлах ui/viewmodels/**

  В каждом файле из списка выше замени:
  ```kotlin
  package com.uolimzhanov.takeyourpill.ui.viewmodels
  ```
  на:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.presentation
  ```

- [ ] **Step 2: Обновить импорт в App.kt**

  В `App.kt` замени:
  ```kotlin
  import com.uolimzhanov.takeyourpill.ui.viewmodels.LocalSnackbarHostState
  ```
  на:
  ```kotlin
  import com.uolimzhanov.takeyourpill.core.presentation.LocalSnackbarHostState
  ```

- [ ] **Step 3: Проверить компиляцию**

  ```bash
  ./gradlew :sharedUI:compileCommonMainKotlinMetadata
  ```
  Ожидаемый результат: BUILD SUCCESSFUL, 0 errors

- [ ] **Step 4: Commit**

  ```bash
  git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/
  git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/App.kt
  git commit -m "refactor: move ui/viewmodels to core/presentation package"
  ```

---

### Task 2: Расширить TextSource для локализации

**Files:**
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/presentation/TextSource.kt`
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/presentation/MessageSender.kt`

- [ ] **Step 1: Обновить TextSource**

  Замени содержимое `TextSource.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.presentation

  import org.jetbrains.compose.resources.StringResource
  import org.jetbrains.compose.resources.stringResource
  import androidx.compose.runtime.Composable

  sealed interface TextSource {
      data class Plain(val text: String) : TextSource
      data class Resource(val id: StringResource) : TextSource
  }

  fun String.asTextSource(): TextSource = TextSource.Plain(this)

  @Composable
  fun TextSource.resolve(): String = when (this) {
      is TextSource.Plain -> text
      is TextSource.Resource -> stringResource(id)
  }
  ```

- [ ] **Step 2: Обновить ObserveMessage в MessageSender.kt**

  Замени функцию `ObserveMessage`:
  ```kotlin
  @Composable
  fun ObserveMessage(messageChannel: Channel<TextSource>) {
      val snackbarHostState = LocalSnackbarHostState.current
      LaunchedEffect(messageChannel) {
          messageChannel.receiveAsFlow().collect { source ->
              val text = source.resolve()
              snackbarHostState.showSnackbar(text)
          }
      }
  }
  ```

  Добавь импорт:
  ```kotlin
  import androidx.compose.runtime.Composable
  ```

  > Примечание: `resolve()` — `@Composable` функция, поэтому вызывается внутри `collect` через `snapshotFlow` или используй `rememberUpdatedState`. Проще: сделать `resolve()` suspend и передавать context — либо разделить на два пути. Для MVP используй `TextSource.Plain` в местах где Composable context недоступен, `TextSource.Resource` только в UI.

  Упрощённый вариант для `ObserveMessage` (без @Composable внутри collect):
  ```kotlin
  @Composable
  fun ObserveMessage(messageChannel: Channel<TextSource>) {
      val snackbarHostState = LocalSnackbarHostState.current
      // Resolve resource strings at composition time is done in ViewModel via plain strings
      // ObserveMessage handles only Plain text sources from ViewModel
      LaunchedEffect(messageChannel) {
          messageChannel.receiveAsFlow().collect { source ->
              val text = when (source) {
                  is TextSource.Plain -> source.text
                  is TextSource.Resource -> source.id.key // fallback; ViewModels use Plain
              }
              snackbarHostState.showSnackbar(text)
          }
      }
  }
  ```

- [ ] **Step 3: Проверить компиляцию**

  ```bash
  ./gradlew :sharedUI:compileCommonMainKotlinMetadata
  ```
  Ожидаемый результат: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

  ```bash
  git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/presentation/
  git commit -m "feat: extend TextSource with StringResource variant for localization"
  ```

---

### Task 3: Создать Room entities и TypeConverter

**Files:**
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/MealRelation.kt`
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/MedicineEntity.kt`
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/ScheduleEntity.kt`
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/PharmacyEntity.kt`
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/MealRelationConverter.kt`

- [ ] **Step 1: Создать MealRelation enum**

  `core/database/MealRelation.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  enum class MealRelation { BEFORE, DURING, AFTER, NONE }
  ```

- [ ] **Step 2: Создать MedicineEntity**

  `core/database/MedicineEntity.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.Entity
  import androidx.room.PrimaryKey

  @Entity(tableName = "medicines")
  data class MedicineEntity(
      @PrimaryKey(autoGenerate = true) val id: Long = 0,
      val name: String,
      val manufacturer: String,
      val form: String,
      val currentQuantity: Double,
      val minThreshold: Double
  )
  ```

- [ ] **Step 3: Создать ScheduleEntity**

  `core/database/ScheduleEntity.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.Entity
  import androidx.room.ForeignKey
  import androidx.room.Index
  import androidx.room.PrimaryKey

  @Entity(
      tableName = "schedules",
      foreignKeys = [
          ForeignKey(
              entity = MedicineEntity::class,
              parentColumns = ["id"],
              childColumns = ["medicineId"],
              onDelete = ForeignKey.CASCADE
          )
      ],
      indices = [Index("medicineId")]
  )
  data class ScheduleEntity(
      @PrimaryKey(autoGenerate = true) val id: Long = 0,
      val medicineId: Long,
      val dosage: Double,
      val remindTime: String,       // "HH:mm" format, e.g. "08:30"
      val mealRelation: MealRelation
  )
  ```

- [ ] **Step 4: Создать PharmacyEntity**

  `core/database/PharmacyEntity.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.Entity
  import androidx.room.PrimaryKey

  @Entity(tableName = "pharmacies")
  data class PharmacyEntity(
      @PrimaryKey(autoGenerate = true) val id: Long = 0,
      val name: String,
      val address: String,
      val phone: String,
      val mapsUrl: String,
      val lastPrice: Double
  )
  ```

- [ ] **Step 5: Создать TypeConverter для MealRelation**

  `core/database/MealRelationConverter.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.TypeConverter

  class MealRelationConverter {
      @TypeConverter
      fun fromMealRelation(value: MealRelation): String = value.name

      @TypeConverter
      fun toMealRelation(value: String): MealRelation = MealRelation.valueOf(value)
  }
  ```

- [ ] **Step 6: Проверить компиляцию**

  ```bash
  ./gradlew :sharedUI:compileCommonMainKotlinMetadata
  ```
  Ожидаемый результат: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

  ```bash
  git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/
  git commit -m "feat: add Room entities and MealRelation TypeConverter"
  ```

---

### Task 4: Создать DAOs

**Files:**
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/MedicineDao.kt`
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/ScheduleDao.kt`
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/PharmacyDao.kt`
- Test: `sharedUI/src/androidTest/kotlin/com/uolimzhanov/takeyourpill/core/database/MedicineDaoTest.kt`

- [ ] **Step 1: Написать failing test для MedicineDao**

  `sharedUI/src/androidTest/kotlin/com/uolimzhanov/takeyourpill/core/database/MedicineDaoTest.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.Room
  import androidx.test.core.app.ApplicationProvider
  import kotlinx.coroutines.flow.first
  import kotlinx.coroutines.test.runTest
  import org.junit.After
  import org.junit.Before
  import org.junit.Test
  import kotlin.test.assertEquals
  import kotlin.test.assertNull

  class MedicineDaoTest {

      private lateinit var database: AppDatabase
      private lateinit var dao: MedicineDao

      @Before
      fun setup() {
          database = Room.inMemoryDatabaseBuilder(
              ApplicationProvider.getApplicationContext(),
              AppDatabase::class.java
          ).allowMainThreadQueries().build()
          dao = database.medicineDao()
      }

      @After
      fun teardown() {
          database.close()
      }

      @Test
      fun insertAndGetAllMedicines() = runTest {
          val medicine = MedicineEntity(
              name = "Aspirin",
              manufacturer = "Bayer",
              form = "tablet",
              currentQuantity = 30.0,
              minThreshold = 5.0
          )
          dao.insert(medicine)
          val medicines = dao.getAllMedicines().first()
          assertEquals(1, medicines.size)
          assertEquals("Aspirin", medicines[0].name)
      }

      @Test
      fun getMedicineById_returnsNull_whenNotFound() = runTest {
          val result = dao.getMedicineById(999L)
          assertNull(result)
      }

      @Test
      fun updateMedicine_changesQuantity() = runTest {
          val id = dao.insert(
              MedicineEntity(name = "Paracetamol", manufacturer = "X", form = "tablet",
                  currentQuantity = 20.0, minThreshold = 3.0)
          )
          val inserted = dao.getMedicineById(id)!!
          dao.update(inserted.copy(currentQuantity = 15.0))
          val updated = dao.getMedicineById(id)!!
          assertEquals(15.0, updated.currentQuantity)
      }

      @Test
      fun deleteMedicine_removesFromList() = runTest {
          val id = dao.insert(
              MedicineEntity(name = "Ibuprofen", manufacturer = "Y", form = "tablet",
                  currentQuantity = 10.0, minThreshold = 2.0)
          )
          val medicine = dao.getMedicineById(id)!!
          dao.delete(medicine)
          val medicines = dao.getAllMedicines().first()
          assertEquals(0, medicines.size)
      }
  }
  ```

- [ ] **Step 2: Запустить тест — убедиться что падает (MedicineDao не существует)**

  ```bash
  ./gradlew :sharedUI:connectedAndroidTest --tests "*.MedicineDaoTest"
  ```
  Ожидаемый результат: FAILED — `MedicineDao` not found

- [ ] **Step 3: Создать MedicineDao**

  `core/database/MedicineDao.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.*
  import kotlinx.coroutines.flow.Flow

  @Dao
  interface MedicineDao {
      @Query("SELECT * FROM medicines ORDER BY name ASC")
      fun getAllMedicines(): Flow<List<MedicineEntity>>

      @Query("SELECT * FROM medicines WHERE id = :id")
      suspend fun getMedicineById(id: Long): MedicineEntity?

      @Insert(onConflict = OnConflictStrategy.REPLACE)
      suspend fun insert(medicine: MedicineEntity): Long

      @Update
      suspend fun update(medicine: MedicineEntity)

      @Delete
      suspend fun delete(medicine: MedicineEntity)
  }
  ```

- [ ] **Step 4: Создать ScheduleDao**

  `core/database/ScheduleDao.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.*
  import kotlinx.coroutines.flow.Flow

  @Dao
  interface ScheduleDao {
      @Query("SELECT * FROM schedules ORDER BY remindTime ASC")
      fun getAllSchedules(): Flow<List<ScheduleEntity>>

      @Query("SELECT * FROM schedules WHERE medicineId = :medicineId")
      fun getSchedulesForMedicine(medicineId: Long): Flow<List<ScheduleEntity>>

      @Query("SELECT * FROM schedules WHERE id = :id")
      suspend fun getScheduleById(id: Long): ScheduleEntity?

      @Insert(onConflict = OnConflictStrategy.REPLACE)
      suspend fun insert(schedule: ScheduleEntity): Long

      @Delete
      suspend fun delete(schedule: ScheduleEntity)
  }
  ```

- [ ] **Step 5: Создать PharmacyDao**

  `core/database/PharmacyDao.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.*
  import kotlinx.coroutines.flow.Flow

  @Dao
  interface PharmacyDao {
      @Query("SELECT * FROM pharmacies ORDER BY name ASC")
      fun getAllPharmacies(): Flow<List<PharmacyEntity>>

      @Insert(onConflict = OnConflictStrategy.REPLACE)
      suspend fun insert(pharmacy: PharmacyEntity): Long

      @Update
      suspend fun update(pharmacy: PharmacyEntity)

      @Delete
      suspend fun delete(pharmacy: PharmacyEntity)
  }
  ```

- [ ] **Step 6: Создать AppDatabase (временный, без DAOs для компиляции)**

  `core/database/AppDatabase.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.Database
  import androidx.room.RoomDatabase
  import androidx.room.TypeConverters

  @Database(
      entities = [MedicineEntity::class, ScheduleEntity::class, PharmacyEntity::class],
      version = 1
  )
  @TypeConverters(MealRelationConverter::class)
  abstract class AppDatabase : RoomDatabase() {
      abstract fun medicineDao(): MedicineDao
      abstract fun scheduleDao(): ScheduleDao
      abstract fun pharmacyDao(): PharmacyDao
  }
  ```

- [ ] **Step 7: Запустить тест — убедиться что проходит**

  ```bash
  ./gradlew :sharedUI:connectedAndroidTest --tests "*.MedicineDaoTest"
  ```
  Ожидаемый результат: 4 tests PASSED

- [ ] **Step 8: Commit**

  ```bash
  git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/
  git add sharedUI/src/androidTest/
  git commit -m "feat: add Room DAOs and AppDatabase with DAO tests"
  ```

---

### Task 5: Создать platform-specific database builders (expect/actual)

**Files:**
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/database/DatabaseBuilder.kt`
- Create: `sharedUI/src/androidMain/kotlin/com/uolimzhanov/takeyourpill/core/database/DatabaseBuilder.android.kt`
- Create: `sharedUI/src/iosMain/kotlin/com/uolimzhanov/takeyourpill/core/database/DatabaseBuilder.ios.kt`

- [ ] **Step 1: Создать expect в commonMain**

  `commonMain/.../core/database/DatabaseBuilder.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.RoomDatabase

  expect fun getDatabaseBuilder(ctx: Any?): RoomDatabase.Builder<AppDatabase>
  ```

- [ ] **Step 2: Создать actual для Android**

  `androidMain/.../core/database/DatabaseBuilder.android.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import android.content.Context
  import androidx.room.Room
  import androidx.room.RoomDatabase

  actual fun getDatabaseBuilder(ctx: Any?): RoomDatabase.Builder<AppDatabase> {
      val appContext = (ctx as Context).applicationContext
      val dbFile = appContext.getDatabasePath("takeyourpill.db")
      return Room.databaseBuilder<AppDatabase>(
          context = appContext,
          name = dbFile.absolutePath
      )
  }
  ```

- [ ] **Step 3: Создать actual для iOS**

  `iosMain/.../core/database/DatabaseBuilder.ios.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.database

  import androidx.room.Room
  import androidx.room.RoomDatabase
  import platform.Foundation.NSHomeDirectory

  actual fun getDatabaseBuilder(ctx: Any?): RoomDatabase.Builder<AppDatabase> {
      val dbFilePath = NSHomeDirectory() + "/Documents/takeyourpill.db"
      return Room.databaseBuilder<AppDatabase>(name = dbFilePath)
  }
  ```

- [ ] **Step 4: Проверить компиляцию обоих таргетов**

  ```bash
  ./gradlew :sharedUI:compileCommonMainKotlinMetadata
  ./gradlew :sharedUI:compileDebugKotlinAndroid
  ```
  Ожидаемый результат: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

  ```bash
  git add sharedUI/src/
  git commit -m "feat: add expect/actual database builder for Android and iOS"
  ```

---

### Task 6: Создать NotificationScheduler (expect/actual)

**Files:**
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/core/notification/NotificationScheduler.kt`
- Create: `sharedUI/src/androidMain/kotlin/com/uolimzhanov/takeyourpill/core/notification/NotificationScheduler.android.kt`
- Create: `sharedUI/src/iosMain/kotlin/com/uolimzhanov/takeyourpill/core/notification/NotificationScheduler.ios.kt`

- [ ] **Step 1: Создать интерфейс в commonMain**

  `commonMain/.../core/notification/NotificationScheduler.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.notification

  interface NotificationScheduler {
      /**
       * Планирует уведомление.
       * @param scheduleId — ID записи в таблице schedules
       * @param medicineId — ID лекарства (для загрузки данных в уведомлении)
       * @param remindTimeMillis — абсолютное время срабатывания в миллисекундах (epoch)
       */
      fun schedule(scheduleId: Long, medicineId: Long, remindTimeMillis: Long)

      /** Отменяет запланированное уведомление. */
      fun cancel(scheduleId: Long)

      /**
       * Переносит уведомление на [delayMillis] мс вперёд от текущего момента.
       * Используется для «Напомнить позже» (default: 15 * 60 * 1000).
       */
      fun reschedule(scheduleId: Long, delayMillis: Long = 15 * 60 * 1000L)
  }

  expect fun createNotificationScheduler(context: Any?): NotificationScheduler
  ```

- [ ] **Step 2: Создать Android-заглушку (полная реализация — в Phase 2, Task #4)**

  `androidMain/.../core/notification/NotificationScheduler.android.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.notification

  import android.content.Context

  actual fun createNotificationScheduler(context: Any?): NotificationScheduler {
      return AndroidNotificationScheduler(context as Context)
  }

  class AndroidNotificationScheduler(private val context: Context) : NotificationScheduler {
      override fun schedule(scheduleId: Long, medicineId: Long, remindTimeMillis: Long) {
          // TODO(feature-developer #4): реализовать через AlarmManager + SCHEDULE_EXACT_ALARM
      }
      override fun cancel(scheduleId: Long) {
          // TODO(feature-developer #4): отменить Alarm по scheduleId
      }
      override fun reschedule(scheduleId: Long, delayMillis: Long) {
          // TODO(feature-developer #4): перепланировать через cancel + schedule
      }
  }
  ```

- [ ] **Step 3: Создать iOS-заглушку**

  `iosMain/.../core/notification/NotificationScheduler.ios.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.core.notification

  actual fun createNotificationScheduler(context: Any?): NotificationScheduler {
      return IosNotificationScheduler()
  }

  class IosNotificationScheduler : NotificationScheduler {
      override fun schedule(scheduleId: Long, medicineId: Long, remindTimeMillis: Long) {
          // TODO(feature-developer #4): реализовать через UNUserNotificationCenter
      }
      override fun cancel(scheduleId: Long) {
          // TODO(feature-developer #4): removeDeliveredNotifications + removePendingNotificationRequests
      }
      override fun reschedule(scheduleId: Long, delayMillis: Long) {
          // TODO(feature-developer #4): перепланировать
      }
  }
  ```

- [ ] **Step 4: Проверить компиляцию**

  ```bash
  ./gradlew :sharedUI:compileCommonMainKotlinMetadata
  ./gradlew :sharedUI:compileDebugKotlinAndroid
  ```
  Ожидаемый результат: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

  ```bash
  git add sharedUI/src/
  git commit -m "feat: add NotificationScheduler expect/actual interface stubs"
  ```

---

### Task 7: Создать Koin модули

**Files:**
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/di/DatabaseModule.kt`
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/di/NotificationModule.kt`
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/di/AppModules.kt`
- Create: `sharedUI/src/androidMain/kotlin/com/uolimzhanov/takeyourpill/di/KoinInitializer.android.kt`
- Create: `sharedUI/src/iosMain/kotlin/com/uolimzhanov/takeyourpill/di/KoinInitializer.ios.kt`
- Test: `sharedUI/src/commonTest/kotlin/com/uolimzhanov/takeyourpill/di/KoinModulesTest.kt`

- [ ] **Step 1: Написать failing test для Koin модулей**

  `commonTest/.../di/KoinModulesTest.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.di

  import org.koin.test.verify.verify
  import kotlin.test.Test

  class KoinModulesTest {
      @Test
      fun `all koin modules provide dependencies without errors`() {
          appModules().verify()
      }
  }
  ```

- [ ] **Step 2: Запустить тест — убедиться что падает**

  ```bash
  ./gradlew :sharedUI:allTests --tests "*.KoinModulesTest"
  ```
  Ожидаемый результат: FAILED — `appModules` not found

- [ ] **Step 3: Создать DatabaseModule**

  `di/DatabaseModule.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.di

  import com.uolimzhanov.takeyourpill.core.database.AppDatabase
  import com.uolimzhanov.takeyourpill.core.database.getDatabaseBuilder
  import org.koin.core.module.dsl.singleOf
  import org.koin.dsl.module

  val databaseModule = module {
      single<AppDatabase> {
          getDatabaseBuilder(getOrNull()).build()
      }
      single { get<AppDatabase>().medicineDao() }
      single { get<AppDatabase>().scheduleDao() }
      single { get<AppDatabase>().pharmacyDao() }
  }
  ```

- [ ] **Step 4: Создать NotificationModule**

  `di/NotificationModule.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.di

  import com.uolimzhanov.takeyourpill.core.notification.NotificationScheduler
  import com.uolimzhanov.takeyourpill.core.notification.createNotificationScheduler
  import org.koin.dsl.module

  val notificationModule = module {
      single<NotificationScheduler> { createNotificationScheduler(getOrNull()) }
  }
  ```

- [ ] **Step 5: Создать AppModules**

  `di/AppModules.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.di

  import org.koin.core.module.Module

  /**
   * Центральная функция сборки всех Koin-модулей.
   * Feature-агенты добавляют свои модули сюда (repositoryModule, viewModelModule).
   */
  fun appModules(): List<Module> = listOf(
      databaseModule,
      notificationModule
      // feature modules added by feature-developer agents:
      // medicineModule,
      // scheduleModule,
      // pharmacyModule,
      // notificationViewModelModule
  )
  ```

- [ ] **Step 6: Создать Android Koin initializer**

  `androidMain/.../di/KoinInitializer.android.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.di

  import android.content.Context
  import org.koin.android.ext.koin.androidContext
  import org.koin.android.ext.koin.androidLogger
  import org.koin.core.context.startKoin

  fun initKoin(context: Context) {
      startKoin {
          androidContext(context)
          androidLogger()
          modules(appModules())
      }
  }
  ```

- [ ] **Step 7: Создать iOS Koin initializer**

  `iosMain/.../di/KoinInitializer.ios.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.di

  import org.koin.core.context.startKoin

  fun initKoin() {
      startKoin {
          modules(appModules())
      }
  }
  ```

- [ ] **Step 8: Запустить тест — убедиться что проходит**

  ```bash
  ./gradlew :sharedUI:allTests --tests "*.KoinModulesTest"
  ```
  Ожидаемый результат: PASSED

- [ ] **Step 9: Commit**

  ```bash
  git add sharedUI/src/
  git commit -m "feat: add Koin modules for database and notifications"
  ```

---

### Task 8: Инициализация Koin через Application (Android)

**Files:**
- Create: `androidApp/src/main/kotlin/com/uolimzhanov/takeyourpill/androidApp/TakeYourPillApp.kt`
- Modify: `androidApp/src/main/AndroidManifest.xml`
- Modify: `androidApp/src/main/kotlin/com/uolimzhanov/takeyourpill/androidApp/AppActivity.kt`

> Koin инициализируется в `Application.onCreate()`, не в `Activity` — иначе повторный вызов `startKoin` при пересоздании Activity вызовет исключение.

- [ ] **Step 1: Создать Application класс**

  `androidApp/.../androidApp/TakeYourPillApp.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.androidApp

  import android.app.Application
  import com.uolimzhanov.takeyourpill.di.initKoin

  class TakeYourPillApp : Application() {
      override fun onCreate() {
          super.onCreate()
          initKoin(this)
      }
  }
  ```

- [ ] **Step 2: Зарегистрировать Application в AndroidManifest.xml**

  Добавь `android:name` в тег `<application>`:
  ```xml
  <application
      android:name=".TakeYourPillApp"
      ...>
  ```

- [ ] **Step 3: Убедиться что AppActivity не вызывает initKoin**

  Прочитай `AppActivity.kt`. Если там есть вызов `initKoin` — удали его. AppActivity должен только вызывать `setContent { App() }`.

- [ ] **Step 4: Собрать Android-приложение**

  ```bash
  ./gradlew :androidApp:assembleDebug
  ```
  Ожидаемый результат: BUILD SUCCESSFUL, APK создан

- [ ] **Step 5: Commit**

  ```bash
  git add androidApp/src/main/
  git commit -m "feat: initialize Koin in Application class"
  ```

---

### Task 9: Создать Navigation routes

**Files:**
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/Routes.kt`

> Прочитай `docs/design/navigation-spec.md` для уточнения API Navigation 3 перед этим шагом.

- [ ] **Step 1: Создать Routes.kt**

  `navigation/Routes.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.navigation

  import kotlinx.serialization.Serializable

  @Serializable data object ScheduleRoute
  @Serializable data object MedicineCabinetRoute
  @Serializable data object AddMedicineStep1Route
  @Serializable data class  AddMedicineStep2Route(val medicineId: Long? = null)
  @Serializable data object PharmacyListRoute
  @Serializable data class  NotificationRoute(val scheduleId: Long)
  ```

- [ ] **Step 2: Проверить компиляцию**

  ```bash
  ./gradlew :sharedUI:compileCommonMainKotlinMetadata
  ```
  Ожидаемый результат: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

  ```bash
  git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/
  git commit -m "feat: add type-safe navigation routes"
  ```

---

### Task 10: Подключить NavHost и Bottom Navigation в App.kt

**Files:**
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/App.kt`
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/AppNavGraph.kt`
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/AppBottomNavigation.kt`

> **Важно:** Точный API Navigation 3 (NavHost vs NavDisplay, rememberNavController vs rememberNavBackStack) возьми из `docs/design/navigation-spec.md`, созданного navigation-architect в Phase 0.

- [ ] **Step 1: Создать AppBottomNavigation**

  `navigation/AppBottomNavigation.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.navigation

  import androidx.compose.material3.Icon
  import androidx.compose.material3.NavigationBar
  import androidx.compose.material3.NavigationBarItem
  import androidx.compose.material3.Text
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.graphics.vector.ImageVector
  import androidx.compose.material.icons.Icons
  import androidx.compose.material.icons.filled.DateRange
  import androidx.compose.material.icons.filled.Favorite
  import androidx.compose.material.icons.filled.LocationOn

  enum class TopLevelTab { SCHEDULE, MEDICINE, PHARMACY }

  data class BottomNavItem(
      val tab: TopLevelTab,
      val route: Any,
      val label: String,
      val icon: ImageVector
  )

  val bottomNavItems = listOf(
      BottomNavItem(TopLevelTab.SCHEDULE, ScheduleRoute, "Расписание", Icons.Default.DateRange),
      BottomNavItem(TopLevelTab.MEDICINE, MedicineCabinetRoute, "Аптечка", Icons.Default.Favorite),
      BottomNavItem(TopLevelTab.PHARMACY, PharmacyListRoute, "Аптеки", Icons.Default.LocationOn)
  )

  @Composable
  fun AppBottomNavigation(
      selectedTab: TopLevelTab,
      onNavigate: (Any) -> Unit
  ) {
      NavigationBar {
          bottomNavItems.forEach { item ->
              NavigationBarItem(
                  selected = selectedTab == item.tab,
                  onClick = { onNavigate(item.route) },
                  icon = { Icon(item.icon, contentDescription = item.label) },
                  label = { Text(item.label) }
              )
          }
      }
  }
  ```

- [ ] **Step 2: Создать AppNavGraph со stub-экранами**

  `navigation/AppNavGraph.kt`:
  ```kotlin
  package com.uolimzhanov.takeyourpill.navigation

  import androidx.compose.foundation.layout.Box
  import androidx.compose.foundation.layout.fillMaxSize
  import androidx.compose.material3.Text
  import androidx.compose.runtime.Composable
  import androidx.compose.ui.Alignment
  import androidx.compose.ui.Modifier

  // Stub composables — feature-developer agents replace these with real screens
  @Composable fun ScheduleScreenStub() = Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Расписание — в разработке") }
  @Composable fun MedicineCabinetScreenStub() = Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Аптечка — в разработке") }
  @Composable fun PharmacyListScreenStub() = Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Аптеки — в разработке") }
  @Composable fun NotificationScreenStub(scheduleId: Long) = Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Уведомление #$scheduleId — в разработке") }
  ```

- [ ] **Step 3: Обновить App.kt**

  > **ВАЖНО:** Проект использует Navigation 3 (`org.jetbrains.androidx.navigation3:navigation3-ui:1.0.0-alpha06`), не Navigation 2. Navigation 3 использует `NavDisplay` / `rememberNavBackStack` вместо `NavHost` / `rememberNavController`. Точный API возьми из `docs/design/navigation-spec.md`, созданного navigation-architect в Phase 0. Шаблон ниже — структурный, импорты и классы скорректируй по navigation-spec.

  `App.kt` (структурный шаблон — адаптировать под Navigation 3 API из navigation-spec.md):
  ```kotlin
  package com.uolimzhanov.takeyourpill

  import androidx.compose.material3.Scaffold
  import androidx.compose.material3.SnackbarHost
  import androidx.compose.material3.SnackbarHostState
  import androidx.compose.runtime.Composable
  import androidx.compose.runtime.CompositionLocalProvider
  import androidx.compose.runtime.derivedStateOf
  import androidx.compose.runtime.getValue
  import androidx.compose.runtime.remember
  import com.uolimzhanov.takeyourpill.core.presentation.LocalSnackbarHostState
  import com.uolimzhanov.takeyourpill.navigation.*
  import com.uolimzhanov.takeyourpill.theme.AppTheme
  // TODO: replace with correct Navigation 3 imports from navigation-spec.md

  @Composable
  fun App(onThemeChanged: @Composable (isDark: Boolean) -> Unit = {}) = AppTheme(onThemeChanged) {
      val snackbarHostState = remember { SnackbarHostState() }

      // Navigation 3: use API from navigation-spec.md (e.g. rememberNavBackStack, NavDisplay)
      // val backStack = rememberNavBackStack(ScheduleRoute)

      val selectedTab by remember {
          derivedStateOf {
              // Derive current tab from back stack top entry
              // Replace with Navigation 3 API from navigation-spec.md
              TopLevelTab.SCHEDULE
          }
      }

      val showBottomBar by remember {
          derivedStateOf {
              // Hide bottom bar when NotificationRoute is on top
              // Replace with Navigation 3 back stack inspection
              true
          }
      }

      CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
          Scaffold(
              snackbarHost = { SnackbarHost(snackbarHostState) },
              bottomBar = {
                  if (showBottomBar) {
                      AppBottomNavigation(
                          selectedTab = selectedTab,
                          onNavigate = { route ->
                              // Navigate using Navigation 3 API from navigation-spec.md
                          }
                      )
                  }
              }
          ) { _ ->
              // Navigation 3 NavDisplay/NavHost goes here
              // See navigation-spec.md for exact implementation:
              // ScheduleRoute → ScheduleScreenStub()
              // MedicineCabinetRoute → MedicineCabinetScreenStub()
              // AddMedicineStep1Route → stub (feature-developer #1 fills in)
              // AddMedicineStep2Route → stub (feature-developer #1 fills in)
              // PharmacyListRoute → PharmacyListScreenStub()
              // NotificationRoute(scheduleId) → NotificationScreenStub(scheduleId)
          }
      }
  }
  ```

- [ ] **Step 4: Собрать и запустить на устройстве/эмуляторе**

  ```bash
  ./gradlew :androidApp:installDebug
  ```
  Ожидаемый результат: Приложение устанавливается, при запуске видны 3 таба Bottom Nav и stub-тексты

- [ ] **Step 5: Commit**

  ```bash
  git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/
  git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/App.kt
  git commit -m "feat: wire NavHost and Bottom Navigation with stub screens"
  ```

---

## Phase 1 Complete ✓

После выполнения всех задач Foundation:
- Room DB работает с тремя таблицами
- Koin инициализирован, все модули верифицированы
- `NotificationScheduler` подключён (заглушки для feature-agents)
- Навигационный граф собран, приложение запускается с Bottom Nav

---

## Phase 2: Feature Plans (создаются отдельно)

После завершения Phase 0 (получены `ui-spec.md` и `navigation-spec.md`) создать 4 отдельных плана:

| Plan | Файл | Агент |
|---|---|---|
| Medicine + Cabinet | `2026-04-05-feature-medicine.md` | feature-developer #1 |
| Schedule | `2026-04-05-feature-schedule.md` | feature-developer #2 |
| Pharmacy | `2026-04-05-feature-pharmacy.md` | feature-developer #3 |
| Notifications | `2026-04-05-feature-notifications.md` | feature-developer #4 |

Каждый план получает как входные данные: `TechnicalSpec.md` + `ui-spec.md` + `navigation-spec.md` + описание своей фичи из `docs/superpowers/specs/2026-04-05-takeyourpill-mvp-agent-team-design.md`.
