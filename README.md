# Storylab

Офлайн-генератор коротких художественных историй для Android 9 и новее. Выберите жанр и длину, введите имя и характер героя, укажите место действия и нажмите «Создать историю». Текст можно править прямо в поле результата.

Генерация выполняется на Java по шести сюжетным схемам. Подсказки «Место действия» показывают обстановки, для которых есть отдельные сюжеты. Например, в детективе выбор между музеем и маяком меняет загадку. Произвольное название места попадёт в текст выбранной истории.

## Проверка на компьютере

Нужен JDK 17 или новее. Из корня проекта выполните команды ниже в терминале. Android SDK и Gradle для этого запуска не требуются.

```sh
javac --release 17 -encoding UTF-8 -d build/desktop app/src/main/java/ru/storylab/StoryGenerator.java desktop/src/main/java/ru/storylab/DesktopServer.java
jar --create --file build/storylab-desktop.jar --main-class ru.storylab.DesktopServer -C build/desktop . -C app/src/main/assets .
java -jar build/storylab-desktop.jar
```

Откройте в браузере адрес `http://127.0.0.1:8080`. Страница и генератор работают на вашем компьютере без интернета. Чтобы остановить сервер, нажмите Ctrl+C в терминале. Если порт занят, укажите другой, например `java -jar build/storylab-desktop.jar 8081`, и откройте адрес, который выведет команда.

## Сборка и проверка Android

Нужны JDK 17, Gradle 8.9 и Android SDK с пакетами `platforms;android-35` и `build-tools;34.0.0`. Укажите каталог SDK в `ANDROID_HOME`.

```sh
bash checks/check-generator.sh
gradle :app:assembleDebug
```

Установочный файл находится в `app/build/outputs/apk/debug/app-debug.apk`. В GitHub Actions процесс **Android APK** публикует тот же файл как артефакт `storylab-android-debug`.
