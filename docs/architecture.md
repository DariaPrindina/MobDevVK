# Устройство MobDevVK

Приложение состоит из одного модуля `app`. [MainActivity](../app/src/main/java/com/example/mobdevvk/presentation/MainActivity.kt) создаёт дерево Compose с темой и навигацией.

| Пакет | Ответственность |
| --- | --- |
| [presentation](../app/src/main/java/com/example/mobdevvk/presentation) | Маршруты, ViewModel, состояния экранов, компоненты Compose и обработка действий пользователя. |
| [domain](../app/src/main/java/com/example/mobdevvk/domain) | Модели, контракты репозиториев и правила выбора связанных приложений. |
| [data](../app/src/main/java/com/example/mobdevvk/data) | Запросы Retrofit, DTO, реализации репозиториев, преобразование моделей и хранение в Room. |
| [di](../app/src/main/java/com/example/mobdevvk/di) | Модули Hilt, которые связывают интерфейсы с реализациями и создают сетевые и локальные зависимости. |

## От нажатия до карточки

1. [AppNavHost](../app/src/main/java/com/example/mobdevvk/presentation/navigation/AppNavHost.kt) открывает AppDetailsRoute с идентификатором приложения. [AppDetailsViewModel](../app/src/main/java/com/example/mobdevvk/presentation/appdetails/AppDetailsViewModel.kt) извлекает appId из SavedStateHandle. При создании она вызывает loadApp(), который устанавливает Loading и запускает две корутины в viewModelScope.
2. refreshAppDetails() вызывает loadAppDetails(appId). [AppDetailsRepositoryImpl](../app/src/main/java/com/example/mobdevvk/data/AppDetailsRepositoryImpl.kt) получает DTO через [AppApi](../app/src/main/java/com/example/mobdevvk/data/AppApi.kt) по GET catalog/{id}, преобразует его, сохраняет прежний признак вишлиста и записывает результат в Room.
3. observeAppDetails() во ViewModel сначала получает похожие приложения и витрину через [GetRelatedAppsUseCase](../app/src/main/java/com/example/mobdevvk/domain/GetRelatedAppsUseCase.kt). Затем подписывается на AppDetailsRepository.observeAppDetails(appId). Источник карточки — Flow из [AppDetailsDao](../app/src/main/java/com/example/mobdevvk/data/local/AppDetailsDao.kt). Репозиторий отбрасывает null и преобразует запись в [AppDetails](../app/src/main/java/com/example/mobdevvk/domain/AppDetails.kt).
4. При каждой эмиссии ViewModel создаёт или обновляет Content в MutableStateFlow. Ошибка обновления из сети оставляет уже показанный Content на экране. Если данных ещё нет, появляется Error с повторным вызовом loadApp().
5. [AppDetailsScreen](../app/src/main/java/com/example/mobdevvk/presentation/appdetails/AppDetailsScreen.kt) читает state через collectAsStateWithLifecycle(). При изменении значения Compose повторно выполняет зависящие от него части интерфейса. [AppDetailsContent](../app/src/main/java/com/example/mobdevvk/presentation/appdetails/AppDetailsContent.kt) передаёт непустой screenshotUrlList в [ScreenshotsList](../app/src/main/java/com/example/mobdevvk/presentation/appdetails/ScreenshotsList.kt). Одноразовые сообщения для Snackbar идут отдельно через events.

## Как создаётся ViewModel

Внутри composable<AppDetailsRoute> вызов hiltViewModel() получает AppDetailsViewModel для текущей записи навигации. Hilt использует @HiltViewModel и конструктор с @Inject. SavedStateHandle содержит аргументы маршрута. Для AppDetailsRepository метод bindAppDetailsRepository в [DataModule](../app/src/main/java/com/example/mobdevvk/di/DataModule.kt) выбирает AppDetailsRepositoryImpl. Его конструктор получает API из [NetworkModule](../app/src/main/java/com/example/mobdevvk/di/NetworkModule.kt), DAO из [DatabaseModule](../app/src/main/java/com/example/mobdevvk/di/DatabaseModule.kt) и мапперы. Третий параметр ViewModel, GetRelatedAppsUseCase, Hilt создаёт через его @Inject-конструктор с AppRepository.
