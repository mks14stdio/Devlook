# Devlook

Android-клиент для просмотра репозиториев GitHub: список проектов, ветки, коммиты и файлы прямо с телефона.

| Репозитории | Репозиторий | Файл |
| --- | --- | --- |
| ![Список репозиториев](docs/img.png) | ![Экран репозитория](docs/img_1.png) | ![Просмотр файла](docs/img_2.png) |

## Возможности

- Авторизация по GitHub Personal Access Token, токен хранится в зашифрованном виде.
- Список репозиториев пользователя с пагинацией и pull-to-refresh.
- Экран репозитория: описание, язык, звёзды и форки, выбор ветки, шапка последнего коммита, список файлов.
- Навигация по папкам: отдельный экран для каждого каталога с путём в топбаре.
- Просмотр текстовых файлов с нумерацией строк и горизонтальной прокруткой.
- Тёмная и светлая темы Material 3.

## Стек

| Слой | Технологии |
| --- | --- |
| UI | Jetpack Compose, Material 3, Navigation 3, Compose Preview |
| Архитектура | MVVM, `StateFlow`, `Result`, repository pattern |
| DI | Koin 4 |
| Сеть | Retrofit 3, OkHttp 5, kotlinx.serialization |
| Списки | Paging 3 (репозитории) |
| Хранение токена | DataStore + Google Tink (AES/Android Keystore) |
| Язык / сборка | Kotlin 2.2, AGP 9.5, Gradle Kotlin DSL, version catalog |

- `minSdk` — 31 (Android 12), `compileSdk` / `targetSdk` — 37.

## Архитектура

Проект разделён на три слоя, зависимости направлены от `ui` к `domain` и от `data` к `domain`:

```
ru.mks14.devlook
├── domain
│   ├── model          # Repo, Branch, Commit, Content, Session, User
│   └── repository     # интерфейсы репозиториев
├── data
│   ├── network        # Retrofit API, AuthInterceptor, paging source, DTO
│   ├── repository     # реализации интерфейсов
│   ├── session        # DataStore + Tink для токена
│   └── di             # Koin-модули
└── ui
    ├── navigation     # Navigation 3: маршруты и NavDisplay
    ├── screen         # auth, home, repo (экран репозитория и просмотр файлов)
    └── theme          # тема Material 3
```

Ключевые решения:

- `CommitRepository`, `BranchRepository`, `TreeRepository`, `RepoRepository` — доменные интерфейсы, реализации скрывают Retrofit и маппинг DTO → домен.
- Содержимое файла запрашивается через Git Blobs API и декодируется из base64 на стороне data-слоя.
- Все сетевые операции возвращают `Result<T>`, ViewModel сам решает, как показать ошибку.
- `UIState` в каждом экране — sealed-иерархия (`Loading`, `Error`, `Success` и его варианты), экраны полностью stateless и принимают колбэки (`onBranchSelect`, `onContentClick`, `onRetry`).
- Навигация на Navigation 3: маршруты — `@Serializable` `NavKey` (`HomeRoute`, `RepoRoute`, `ContentRoute`), бэкстек живёт в `DevlookNavDisplay`.
- ViewModel создаются через Koin с параметрами (`owner`, `repoName`, `sha`), что позволяет `koinViewModel { parametersOf(...) }` прямо в `entry<Route>`.

## Требования

- Android Studio (последняя стабильная) с Android SDK 37.
- JDK 17+ (используется toolchain, Gradle скачает нужный JDK сам при необходимости).
- Android-устройство или эмулятор с API 31+.
- GitHub Personal Access Token.

## Запуск

```bash
./gradlew assembleDebug
```

На Windows:

```powershell
.\gradlew.bat assembleDebug
```

Либо откройте проект в Android Studio и нажмите Run.

### Токен GitHub

Приложению нужен Personal Access Token:

- **Classic token** — достаточно scope `repo` (доступ к приватным репозиториям, веткам и содержимому).
- **Fine-grained token** — доступ к нужным репозиториям и разрешение `Contents: Read`; без него видны только публичные данные, а открытие приватного репозитория вернёт 404.

Токен вводится на экране входа и сохраняется в зашифрованном DataStore, поэтому повторно вводить его не нужно. Отозвать доступ можно в настройках GitHub в любой момент.
