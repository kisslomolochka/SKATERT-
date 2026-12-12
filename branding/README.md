# Фирменные изображения «Скатерть»

- `skatert-logo.png` — основная композиция логотипа с названием и слоганом.
- `skatert-logo-artwork.png` — квадратная иллюстрация без надписи (исходная графика).
- `app/src/main/res/mipmap-nodpi/ic_launcher.webp` — новая иконка приложения Android: загруженное изображение с синей тарелкой и столовыми приборами, уже подключена в AndroidManifest.xml.
- `app/src/main/res/drawable-nodpi/skatert_logo.png` — изображение для использования внутри экранов приложения.

## Куда добавлять в GitHub
Скопируйте папку `branding` в корень репозитория (рядом с `app`, `README.md`, `build.gradle.kts`).
Иконка и drawable должны лежать именно по путям `app/src/main/res/mipmap-nodpi/` и `app/src/main/res/drawable-nodpi/`.
В текущем архиве все файлы уже находятся на нужных местах, а иконка подключена в манифесте.
