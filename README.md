# QA Automation — web + Android

Итоговый проект по дисциплине «Тестирование сервисов и приложений». Автоматизированные функциональные тесты публичного сайта [The Internet](https://the-internet.herokuapp.com/) и официального приложения [Wikipedia Android](https://www.mediawiki.org/wiki/Wikimedia_Apps/FAQ/Android).

## 1. Стек и архитектура

| Компонент | Версия / назначение |
|---|---|
| Java | JDK 17+ (рекомендуется Temurin 21) |
| Maven | 3.9.9 или совместимая 3.9.x |
| Selenium WebDriver | 4.34.0; Selenium Manager управляет драйверами |
| Appium Java Client | 9.5.0 (совместим с Selenium 4.34.0) |
| TestNG | 7.11.0 |
| Maven Surefire | 3.5.3, запуск наборов и отчёты |
| Appium Server | 2.19.0 |
| UiAutomator2 | 4.2.9 |
| Android | рекомендуется эмулятор API 34, x86_64, Google APIs |
| Wikipedia APK | рекомендуемая фиксированная сборка 2.7.50559-r-2025-11-24 |

Selenium Manager используется вместо дополнительной библиотеки WebDriverManager: ChromeDriver/GeckoDriver автоматически подбирается для установленного браузера. Версии Selenium закреплены через BOM во избежание конфликтов транзитивных зависимостей Appium.

Структура:

```text
src/test/java/qa/
├── base/          # Жизненный цикл браузера и AndroidDriver
├── config/        # config.properties и -D параметры
├── driver/        # DriverFactory
├── pages/
│   ├── web/       # HomePage и отдельные Page Object разделов
│   └── mobile/    # Home, Search, Article
├── tests/
│   ├── web/       # SiteTests
│   └── mobile/    # WikipediaTests
└── util/          # Evidence: скриншоты и источники страницы
src/test/resources/
├── config.properties
└── suites/        # web.xml, mobile.xml, all.xml
.github/workflows/web-tests.yml
docs/              # Тест-план и результаты выполненной проверки
pom.xml
```

Page Object отвечает за локаторы и действия; тесты — за сценарии и assert. Каждый метод получает новую сессию драйвера через @BeforeMethod; @AfterMethod(alwaysRun=true) закрывает драйвер и при ошибке сохраняет диагностические материалы. Используются явные ожидания WebDriverWait; неявное ожидание равно нулю, Thread.sleep отсутствует. DataProvider расширяет покрытие без копирования тестов.

## 2. Покрытие

| ID | Сценарий | Проверка | Запусков |
|---|---|---|---:|
| WEB-01 | Главная и навигация | Заголовок главной и раздела Checkboxes | 1 |
| WEB-02 | Чекбоксы | Выбор, снятие выбора, независимость флажков | 1 |
| WEB-03 | Dropdown | Выбор каждого из двух значений | 2 |
| WEB-04 | Add/Remove Elements | Добавление двух и удаление двух элементов | 1 |
| WEB-05 | Числовой ввод | 0, положительное и отрицательное числа | 3 |
| WEB-06 | Dynamic Loading | Скрытый и динамически созданный результат | 2 |
| WEB-07 | JavaScript Confirm | Подтверждение и отмена | 2 |
| MOB-01 | Главный экран | Доступность поиска и появление поля ввода | 1 |
| MOB-02 | Поиск | Ожидаемые результаты по неполным запросам | 2 |
| MOB-03 | Открытие статьи | Заголовок и наличие WebView | 2 |
| MOB-04 | Смена запроса | Новый запрос и новый ожидаемый результат | 1 |
| **Итого** | **11 сценариев** | **18 запусков с параметризацией** | **18** |

## 3. Подготовка Windows 11

1. Установите JDK 21: https://adoptium.net/
2. Установите Maven 3.9.x: https://maven.apache.org/download.cgi
3. Добавьте в PATH каталог `bin` Maven и JDK. JAVA_HOME должен указывать на корень JDK, не на bin.
4. Установите Google Chrome (или Firefox).
5. Откройте корень проекта (где pom.xml) в IntelliJ IDEA, VS Code или PowerShell.
6. Проверьте:

```powershell
java -version
javac -version
mvn -version
```

Для загрузки Maven-зависимостей, драйверов и обращения к сайту необходим доступ к интернету.

## 4. Веб-тесты

В PowerShell из корня проекта:

```powershell
mvn clean test -Pweb
```

По умолчанию профиль web, Chrome headless, публичный URL. Для видимого браузера:

```powershell
mvn test -Pweb "-Dweb.headless=false"
```

Firefox:

```powershell
mvn test -Pweb "-Dweb.browser=firefox" "-Dweb.headless=false"
```

Если загрузка драйверов недоступна, скачайте совместимый ChromeDriver из Chrome for Testing (https://googlechromelabs.github.io/chrome-for-testing/) и задайте путь:

```powershell
mvn test -Pweb "-Dweb.driverPath=C:/tools/chromedriver.exe" "-Dweb.binary=C:/Program Files/Google/Chrome/Application/chrome.exe"
```

При нестабильной сети можно увеличить ожидания; не изменяйте тестовые ожидания результата:

```powershell
mvn test -Pweb "-Dweb.waitSeconds=45" "-Dweb.pageLoadSeconds=90"
```

## 5. Мобильное окружение

### 5.1. Android Studio и SDK

Скачайте Android Studio: https://developer.android.com/studio.

В SDK Manager установите Android SDK Platform 34, Android SDK Platform-Tools, Android SDK Build-Tools, Android Emulator, Android SDK Command-line Tools (latest). В Device Manager создайте Pixel 6 / Google APIs / Android 14 (API 34), x86_64, 2–4 ГБ RAM; запустите эмулятор. В Windows должна быть включена аппаратная виртуализация; для эмулятора используйте поддерживаемый гипервизор (Windows Hypervisor Platform).

Установите переменные среды через Windows или для текущей сессии PowerShell:

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path += ";$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:ANDROID_HOME\cmdline-tools\latest\bin"
adb version
adb devices
```

Для реального устройства включите USB-отладку, подтвердите подключение и убедитесь, что adb devices показывает статус device (не unauthorized/offline). Рекомендуется отдельное тестовое устройство.

### 5.2. Appium

Установите Node.js 22 LTS (https://nodejs.org/), затем:

```powershell
node -v
npm -v
npm install -g appium@2.19.0
appium driver install uiautomator2@4.2.9
appium driver list --installed
appium driver doctor uiautomator2
```

В отдельном терминале с теми же переменными окружения запустите сервер:

```powershell
appium --address 127.0.0.1 --port 4723
```

Проверьте в другом терминале:

```powershell
Invoke-RestMethod http://127.0.0.1:4723/status
```

Не закрывайте сервер до завершения тестов.

### 5.3. Wikipedia

Официальные APK Wikimedia: https://releases.wikimedia.org/mobile/android/wikipedia/stable/

Для воспроизводимости локаторов выбрана конкретная версия, ресурсы которой были сверены с исходным кодом:
https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-2.7.50559-r-2025-11-24.apk

Используйте эту сборку только в выделенном тестовом эмуляторе. Для актуальной версии приложение может потребовать адаптации локаторов. APK не включён в репозиторий.

```powershell
New-Item -ItemType Directory -Force apps
Invoke-WebRequest -Uri "https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-2.7.50559-r-2025-11-24.apk" -OutFile apps/wikipedia.apk
adb install -r apps/wikipedia.apk
adb shell pm path org.wikipedia
adb shell am start -n org.wikipedia/org.wikipedia.main.MainActivity
```

На эмуляторе задайте английский язык интерфейса (English US), в Wikipedia оставьте английский первым языком поиска. Пройдите приветственные экраны, закройте предложения войти в аккаунт или необязательные подсказки, убедитесь, что главный экран и поиск доступны. Интернет необходим для получения реальных статей. Не используйте основной телефон с личными данными.

Appium: appPackage=org.wikipedia; appActivity=org.wikipedia.main.MainActivity. Установлен noReset=true, чтобы не повторять onboarding; forceAppLaunch=true и shouldTerminateApp=true обеспечивают новую сессию приложения для каждого теста. Опционально APK может быть задан через mobile.apk. Не смешивайте несколько эмуляторов без указания UDID.

## 6. Запуск мобильных тестов

```powershell
adb devices
mvn test -Pmobile "-Dmobile.udid=emulator-5554"
```

Замените emulator-5554 на реальный вывод adb devices. Если устройство одно, можно просто:

```powershell
mvn test -Pmobile
```

Если требуется установка APK силами Appium, задайте путь:

```powershell
mvn test -Pmobile "-Dmobile.apk=apps/wikipedia.apk" "-Dmobile.udid=emulator-5554"
```

Запуск всех наборов, если браузер, эмулятор и Appium готовы:

```powershell
mvn clean test -Pall "-Dmobile.udid=emulator-5554"
```

Альтернатива: открыть suites/web.xml или mobile.xml как TestNG suite в IntelliJ IDEA. Проект должен быть импортирован как Maven-проект.

## 7. Конфигурация

Значения по умолчанию: src/test/resources/config.properties. Системное свойство -D имеет приоритет.

| Параметр | Значение по умолчанию |
|---|---|
| web.baseUrl | https://the-internet.herokuapp.com/ |
| web.browser | chrome |
| web.headless | true |
| web.waitSeconds | 20 |
| web.pageLoadSeconds | 45 |
| web.binary / web.driverPath | пусто, автоматический подбор |
| mobile.serverUrl | http://127.0.0.1:4723 |
| mobile.deviceName | Android Emulator |
| mobile.udid | пусто |
| mobile.appPackage | org.wikipedia |
| mobile.appActivity | org.wikipedia.main.MainActivity |
| mobile.apk | пусто (приложение установлено заранее) |
| mobile.waitSeconds | 35 |

Профили независимы, параллельность отключена: один Android-эмулятор не должен обслуживать несколько конкурирующих сессий.

## 8. Отчёт и проверка

Surefire: `target/surefire-reports/` (текстовые и XML-отчёты, TestNG HTML при его создании). Скриншоты и исходный HTML/XML при падении: `target/evidence/`. В CI веб-отчёты сохраняются как artifacts.

Фактические результаты разработки описаны в docs/VERIFICATION.md. В приложенном локальном отчёте проверены все 12 веб-запусков на сохранённых оригинальных HTML/JS публичного сайта. Это не заменяет проверку на живом URL. Мобильный набор скомпилирован, но требует реальный эмулятор; фактический прогон необходимо выполнить по разделу 6.

При падениях мобильных тестов:
- проверить adb devices, статус Appium, интернет, English Wikipedia;
- проверить, что нет приветственного экрана или всплывающего диалога;
- открыть сохранённый XML и Appium Inspector, сверить resource-id;
- при новой версии APK сверить Page Objects с XML приложения и зафиксировать новую версию в отчёте.

Не выдавайте пример или локальный отчёт за реальный прогон на устройстве. После запуска добавьте в docs реальные скриншоты и отчёты.

## 9. GitHub и сдача

Создайте пустой репозиторий `qa-automation-project`, откройте терминал в корне проекта:

```powershell
git init
git add .
git commit -m "Implement Selenium and Appium UI tests"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/qa-automation-project.git
git push -u origin main
```

Замените YOUR_USERNAME на свой логин. После push в Actions будет доступен веб-прогон GitHub Actions. Мобильные тесты запускаются локально на Android-эмуляторе; CI не подменяет их веб-тестами.

Перед отправкой ссылки ментору:
1. Выполните веб-набор на публичном сайте, сохраните результаты.
2. Выполните мобильный набор, сохраните результаты.
3. Проверьте README и отсутствие APK, секретов, личных данных в Git.
4. Отправьте ссылку на репозиторий.

## Источники и инструменты

- The Internet: https://the-internet.herokuapp.com/
- Selenium: https://www.selenium.dev/documentation/
- TestNG: https://testng.org/
- Appium: https://appium.io/docs/en/2.19/
- Appium Java Client: https://github.com/appium/java-client
- Wikimedia, исходники фиксированной версии: https://github.com/wikimedia/apps-android-wikipedia/tree/r/2.7.50559-r-2025-11-24
- Android Studio: https://developer.android.com/studio
