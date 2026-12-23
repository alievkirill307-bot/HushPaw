<div align="center">
  <p>
    <img src="photo_LOGO.jpg" alt="Логотип HushPaw" width="220" />
  </p>
  <h1>HushPaw</h1>
  <p>
    Русский |
    <a href="README-en.md">English</a>
  </p>
</div>

**HushPaw** — самостоятельный Android-проект, объединяющий в одном приложении два инструмента: локальный обход DPI на базе ByeDPI и локальный Telegram WS/MTProto-прокси.

Приложение работает полностью на устройстве и не передаёт трафик на удалённые серверы. Оно не является VPN, не шифрует трафик и не скрывает ваш IP-адрес — VPN-режим Android используется только для перенаправления трафика внутри устройства.

<p align="center">
  <img src="Screenshot_2026_demo.jpg" alt="Главный экран HushPaw" width="320" />
</p>

<p align="center"><sub>Главный экран HushPaw: подключение, статус Telegram WS Proxy и быстрый доступ к настройкам</sub></p>

---

### Возможности

<table>
<tr>
<td valign="top">

* Локальный запуск ByeDPI и перенаправление трафика через него
* Встроенный локальный Telegram WS/MTProto-прокси
* Автозапуск сервиса при старте устройства
* Сохранение списков параметров командной строки

</td>
<td valign="top">

* Раздельное туннелирование приложений
* Импорт и экспорт настроек
* Улучшенная совместимость с Android TV/BOX
* Редактор параметров, подбор и списки стратегий

</td>
</tr>
</table>

### Использование

* Для работы автозапуска активируйте соответствующий пункт в настройках.
* Рекомендуется один раз подключиться к VPN, чтобы принять системный запрос разрешения.
* После этого приложение будет автоматически запускать сервис при загрузке устройства согласно выбранным настройкам (VPN/Proxy).
* Параметры ByeDPI описаны в [документации ByeDPI](https://github.com/hufrea/byedpi/blob/main/README.md).

### Сборка

1. Клонируйте репозиторий (все зависимости, включая ByeDPI и hev-socks5-tunnel, уже включены в исходники):

```bash
git clone https://github.com/alievkirill307-bot/HushPaw.git
```

2. Запустите сборку из корня репозитория:

```bash
./gradlew assembleRelease
```

3. APK появится в `app/build/outputs/apk/release/`

> Примечание: для сборки встроенного Python-прокси (Chaquopy) укажите путь к своему интерпретатору Python 3.11 — свойством Gradle `chaquopy.buildPython` (например, `./gradlew assembleRelease -Pchaquopy.buildPython=C:/Python311/python.exe`) или переменной окружения `CHAQUOPY_BUILD_PYTHON`. По умолчанию используется `python` из `PATH`. `hev-socks5-tunnel` под Windows не собирается — используйте WSL.

### Лицензия

Проект распространяется под лицензией **GNU GPL v3** — см. файл [LICENSE](LICENSE).

### Основа и благодарности

HushPaw — независимый проект, собранный из исходного кода двух открытых проектов, с идеей из третьего:

* [romanvht/ByeByeDPI](https://github.com/romanvht/ByeByeDPI) — база Android-приложения и движок локального обхода DPI.
* [Flowseal/tg-ws-proxy](https://github.com/Flowseal/tg-ws-proxy) — исходный код локального Telegram WS/MTProto-прокси (лицензия MIT, © Flowseal).
* [amurcanov/tg-ws-proxy-android](https://github.com/amurcanov/tg-ws-proxy-android) — идея Android-приложения с встроенным прокси. Репозиторий заброшен и архивирован.

Также используются:

* [hufrea/byedpi](https://github.com/hufrea/byedpi) — движок обхода DPI.
* [heiher/hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel) — SOCKS5-туннель.
* [dovecoteescapee/ByeDPIAndroid](https://github.com/dovecoteescapee/ByeDPIAndroid) — исходная реализация Android-приложения на базе ByeDPI.
