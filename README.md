# Лабораторна робота 4 — Room Database

## Тема: Голосування (Варіант 4)

Баранова Анастасія, АІ-231

Багатоекранний Android-застосунок «Голосування» з локальним збереженням даних за допомогою Room.

## Що реалізовано в ЛР 4

- Додано бібліотеку Room з використанням KSP
- Створено `VoteOptionEntity` — Entity-клас для таблиці `vote_options`
- Створено `VoteOptionDao` з методами через Flow
- Створено `AppDatabase` з singleton-патерном
- Реалізовано `VoteOptionRepository` як проміжний шар між ViewModel і DAO
- Переписано `VoteViewModel` — дані отримуються через Repository, а не зі списку в пам'яті
- Дані зберігаються після закриття та повторного запуску застосунку

## Функціональність

- Перегляд списку варіантів для голосування
- Додавання нового варіанту
- Голосування за варіант (лічильник голосів)
- Автоматичне сортування за кількістю голосів
- Відображення лідера у заголовку 🏆
- Видалення варіанту
- Збереження даних між запусками (Room + SQLite)

## Архітектура

Проєкт побудований за багатошаровою схемою:

```
UI → ViewModel → Repository → DAO → Room → SQLite
```

Зворотній потік даних:

```
SQLite → Room → DAO → Repository → ViewModel → UI State → UI
```

UI не працює напряму з базою даних. Екрани отримують тільки готовий стан і callback-функції.

## Структура проєкту

```
com.example.votingapp
├── data
│   ├── local
│   │   ├── dao
│   │   │   └── VoteOptionDao.kt
│   │   ├── database
│   │   │   └── AppDatabase.kt
│   │   └── entity
│   │       └── VoteOptionEntity.kt
│   └── repository
│       └── VoteOptionRepository.kt
├── model
│   └── VoteOption.kt
├── navigation
│   ├── AppNavigation.kt
│   └── AppRoutes.kt
├── ui
│   ├── screens
│   │   ├── VoteListScreen.kt
│   │   ├── AddVoteScreen.kt
│   │   └── VoteDetailsScreen.kt
│   └── theme
│       └── Theme.kt
├── viewmodel
│   ├── VoteViewModel.kt
│   └── VoteViewModelFactory.kt
└── MainActivity.kt
```

## Основні компоненти

### VoteOptionEntity

`VoteOptionEntity` описує таблицю варіантів голосування у локальній базі даних.

```kotlin
@Entity(tableName = "vote_options")
data class VoteOptionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val votes: Int = 0
)
```

### VoteOptionDao

`VoteOptionDao` містить методи для роботи з таблицею `vote_options`.

```kotlin
@Dao
interface VoteOptionDao {
    @Query("SELECT * FROM vote_options ORDER BY votes DESC")
    fun getAllOptions(): Flow<List<VoteOptionEntity>>

    @Query("SELECT * FROM vote_options WHERE id = :id")
    fun getOptionById(id: Int): Flow<VoteOptionEntity?>

    @Query("SELECT * FROM vote_options WHERE id = :id")
    suspend fun getOptionByIdOnce(id: Int): VoteOptionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOption(option: VoteOptionEntity)

    @Update
    suspend fun updateOption(option: VoteOptionEntity)

    @Query("DELETE FROM vote_options WHERE id = :id")
    suspend fun deleteById(id: Int)
}
```

### AppDatabase

`AppDatabase` створює Room-базу даних і надає доступ до `VoteOptionDao`.

```kotlin
@Database(entities = [VoteOptionEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun voteOptionDao(): VoteOptionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "voting_database"
                ).fallbackToDestructiveMigration().build()
                    .also { INSTANCE = it }
            }
        }
    }
}
```

### VoteOptionRepository

`VoteOptionRepository` є проміжним шаром між `ViewModel` і DAO.

```kotlin
class VoteOptionRepository(private val dao: VoteOptionDao) {
    val allOptions = dao.getAllOptions()
    fun getOptionById(id: Int) = dao.getOptionById(id)
    suspend fun addOption(option: VoteOptionEntity) = dao.insertOption(option)
    suspend fun vote(id: Int) {
        val current = dao.getOptionByIdOnce(id) ?: return
        dao.updateOption(current.copy(votes = current.votes + 1))
    }
    suspend fun deleteOption(id: Int) = dao.deleteById(id)
}
```

## Навігація

У проєкті використовується Navigation Compose.

Основні маршрути:

```kotlin
object AppRoutes {
    const val VOTE_LIST = "vote_list"
    const val ADD_VOTE = "add_vote"
    const val VOTE_DETAILS = "vote_details/{optionId}"

    fun voteDetails(optionId: Int) = "vote_details/$optionId"
}
```

Під час переходу між екранами передається тільки `id` варіанту. Повні дані завантажуються з Room через ViewModel і Repository.

## Локальне збереження даних

Після додавання Room варіанти голосування зберігаються у локальній SQLite-базі даних.

- Назва бази даних: `voting_database`
- Назва таблиці: `vote_options`

Структура таблиці:

```
vote_options
├── id      INTEGER PRIMARY KEY AUTOINCREMENT
├── title   TEXT
├── description TEXT
└── votes   INTEGER
```

Після закриття та повторного запуску застосунку варіанти залишаються у списку.

## Технології

- Kotlin
- Jetpack Compose
- Navigation Compose
- ViewModel
- StateFlow
- Kotlin Coroutines
- Room
- SQLite
- KSP
- Repository pattern
- Material 3

## Підключення залежностей

```toml
[versions]
room = "2.6.1"
ksp = "2.1.0-1.0.29"

[libraries]
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

[plugins]
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
}
```
