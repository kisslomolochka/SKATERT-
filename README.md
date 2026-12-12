# Скатерть — Android

Android-приложение на Kotlin + Jetpack Compose по концепции из ТЗ (версия 0.3).

## Реализовано в MVP
- Нижняя навигация: Главная, Рецепты, Создать, Общение, Профиль.
- Главная лента с рецептом дня и блоком обсуждений.
- Каталог с поиском по названию, категории, автору и ингредиентам.
- Карточка рецепта с описанием, ингредиентами и этапами приготовления.
- Форма создания рецепта; избранное; профиль-заглушка; демо-лента обсуждений.
- Фирменная светлая палитра ТЗ: `#263B52`, `#F5EFE4`, `#B8794D`, `#A9BDCA`, `#E2E9EC`.
- Основа MVVM (ViewModel + StateFlow), Android Internet permission, SQL-схема Supabase и GitHub Actions для APK.

## Важный статус
Это стартовый MVP-каркас, а не полностью готовая production-социальная платформа. Сейчас рецепты и действия работают в демонстрационном режиме и хранятся в памяти приложения — после перезапуска они сбрасываются. Реальная регистрация/авторизация, подтверждение email, облачная синхронизация, Supabase Storage, подписки, лайки, комментарии, уведомления, модерация, загрузка медиа и полноценные фильтры требуют подключения и реализации backend-интеграции. Не публикуйте как готовый облачный сервис до выполнения этих пунктов и проверки RLS.

## Сборка APK
Требования: Android Studio Ladybug или новее, JDK 17, Android SDK 35. Откройте проект в Android Studio и дождитесь Gradle Sync, затем выполните `gradle assembleDebug` (или Build → Build APK). APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions
1. Создайте пустой репозиторий GitHub.
2. Загрузите содержимое этой папки в ветку `main`.
3. Откройте Actions → **Android APK**. Workflow автоматически соберёт debug APK при push, pull request или ручном запуске.
4. Скачайте `skatert-debug-apk` в Artifacts завершившегося запуска.

Для публикации в Google Play потребуется отдельная release-сборка, подпись keystore и безопасная настройка GitHub Secrets. Debug APK предназначен для тестирования, не для публикации в магазине.

## Supabase
1. Создайте проект Supabase.
2. Выполните `supabase/schema.sql` в SQL Editor.
3. Настройте политики RLS и приватность, bucket(ы) Storage и подтверждение email.
4. Никогда не помещайте `service_role` key в Android-приложение. Используйте только anon/publishable key после проверки RLS.

## Структура
- `app/src/main/java/ru/skatert/app/MainActivity.kt` — Compose UI, экраны и ViewModel.
- `supabase/schema.sql` — PostgreSQL схема, связи, индексы и базовые RLS-политики.
- `.github/workflows/android.yml` — автоматическая сборка APK.


## Фирменный логотип и иконка
- Основной логотип: `branding/skatert-logo.png`.
- Квадратная иллюстрация: `branding/skatert-logo-artwork.png`.
- Иконка Android уже подключена: `app/src/main/res/mipmap-nodpi/ic_launcher.webp`.
- Изображение для экранов приложения: `app/src/main/res/drawable-nodpi/skatert_logo.png`.

Если переносите файлы вручную в другой репозиторий, сохраните указанную структуру каталогов. Иконка назначена в `app/src/main/AndroidManifest.xml`.
