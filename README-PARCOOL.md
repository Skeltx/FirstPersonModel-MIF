# FirstPersonModel — Fork Multi-Integration (Abandoned City 2.0)

**Статус: BETA** — мод в активной доработке, возможны баги и несовместимости.

Мульти-интеграционный форк **First-person Model 2.8.0** для Minecraft **1.20.1 / Forge**, сделанный для сборки **Abandoned City 2.0** (DLC Immersive DLC). Добавляет поддержку анимаций ParCool 4.0.2.0 на теле от первого лица и совместимость с другими модами.

- modId: `firstperson` (заменяет оригинальный First-person Model, конфликтовать с ним нельзя)
- версия форка: `2.8.0-parcool.6`
- сборка: **Abandoned City 2.0** (Minecraft 1.20.1 / Forge); в сборке мод входит в DLC Immersive DLC
- интеграции:
  - **ParCool 4.0.2.0** — полноценные анимации тела от первого лица; работают все действия, зарегистрированные в системе анимаций ParCool, включая Puffish Bridge и анимации других модов через API/ресурсы ParCool;
  - **Not Enough Animations (NEA)** — не перезаписывает позу во время активной анимации ParCool;
  - **TaCZ** и **Superb Warfare** — при удержании оружия скрываются только руки и предмет на модели, туловище и ноги остаются видны;
  - **Eating Animations** — анимация еды работает на предмете в руке через ItemModel-предикаты, отдельный хук не нужен;
  - **Freecam** и **PlayerAnimator** — штатные интеграции, унаследованные от апстрима.
- исходная лицензия и `LICENSE` сохранены: MIT, Copyright © 2019 tr7zw; изменения форка распространяются под той же MIT
- готовый jar: [Releases](https://github.com/Skeltx/FirstPersonModel-Multi-Integration-Fork/releases) (после сборки — `versions/1.20.1-forge/build/libs/firstperson-forge-2.8.0-parcool.6-mc1.20.1.jar`)
- репозиторий: [Skeltx/FirstPersonModel-Multi-Integration-Fork](https://github.com/Skeltx/FirstPersonModel-Multi-Integration-Fork), ветка `parcool-1.20.1` (форк [tr7zw/FirstPersonModel](https://github.com/tr7zw/FirstPersonModel))

## Что добавлено

### ParCool

- Интеграция опциональная: если ParCool не установлен, форк работает как обычный First-person Model.
- Пока FirstPerson рисует тело игрока в первом лице, ParCool переключается с урезанного `fpv_blend`/поворота камеры на **полную трансформацию тела третьего лица** (`ParCoolPlayerAnimatorMixin`).
- Работают все анимации, зарегистрированные в системе анимаций ParCool: встроенные действия, действия из Puffish Bridge и анимации других модов через API/ресурсы ParCool.
- Пока активна ParCool-анимация:
  - отключаются ванильные руки FirstPerson (`showVanillaHands`), чтобы не было дублей;
  - не применяются динамический доворот рук и скрытие рукавов FirstPerson;
  - руки и удерживаемый предмет остаются на модели и следуют за анимированной рукой ParCool;
  - для `fast_swim`/`crawl` не скрывается корпус и элитры, как это делается для обычного плавания.
- Камера остаётся в первом лице и привязывается к анимированному туловищу: `ParCoolOffsetHandler` компенсирует смещение/поворот BODY-трансформации ParCool, удерживая голову/корпус у камеры. `ParCoolCameraHandler` вращает камеру по реальной ориентации головы модели (`BODY * HEAD`), заменяя штатный viewport-хук ParCool; обычный обзор мышью при этом сохраняется, поэтому во время трюка можно легко двигать головой. При этом полная анимация тела остаётся на модели.
- При удержании огнестрельного оружия из TaCZ или Superb Warfare (`ModdedGunCompat`) скрываются **только руки и предмет на модели**, а туловище и ноги остаются видны; ванильный конвейер рук остаётся включённым — оружейный мод рисует свою родную модель и анимации от первого лица. Переключатель: `hideHandsWithModdedGuns` (по умолчанию `true`) / «Скрывать руки с оружием».

### Not Enough Animations и Eating Animations

- **Not Enough Animations** (NEA): `NotEnoughAnimationsTransformerMixin` пропускает обновление модели со стороны NEA только на время активной ParCool-анимации, чтобы поза ParCool не перезаписывалась. Вне ParCool-анимаций NEA и его интеграция с First-person Model работают как обычно.
- **Eating Animations**: отдельный хук не требуется — мод анимирует спрайт еды через `ItemModel`-предикаты (`eatinganimation:eating`/`eat`), поэтому анимация поедания воспроизводится на предмете в руке модели FirstPerson, в том числе когда рука следует за позой ParCool.

### Конфигурация

В `config/firstperson.json` добавлен параметр:

```json
"parCoolCompat": true
```

Он также доступен в экране настроек FirstPerson как **ParCool Animations / Анимации ParCool**. При `false` интеграция с ParCool отключается и возвращается стандартное поведение First-person Model. Второй параметр — `hideHandsWithModdedGuns` (по умолчанию `true`), переключатель **Hide Hands With Guns / Скрывать руки с оружием**.

Оба интеграционных микшина подключаются через `FirstPersonMixinPlugin` только при наличии соответствующих классов ParCool/NEA в игре.

## Установка

1. Убери оригинальный `firstperson-forge-*.jar`, если он установлен: форк использует тот же modId `firstperson` и заменяет оригинал.
2. Положи `firstperson-forge-2.8.0-parcool.6-mc1.20.1.jar` из [Releases](https://github.com/Skeltx/FirstPersonModel-Multi-Integration-Fork/releases) в папку модов инстанса. В сборке Abandoned City 2.0 он лежит внутри DLC (Immersive DLC) — не дублируй его в `minecraft/mods/`.
3. ParCool 4.0.2.0 нужен для интеграции с анимациями (в сборке лежит в `14_Survival_Stats`). Без ParCool форк работает как обычный First-person Model; Not Enough Animations, TaCZ и Superb Warfare подхватываются автоматически, если установлены. Дополнительных обязательных зависимостей нет.

## Сборка (без запуска игры)

Форк собирается только для ветки Forge 1.20.1. Нужны JDK 25 (запуск Gradle/Stonecutter) и JDK 21 (toolchain компиляции). В свежем клоне нет сгенерированных файлов сборки — обёртка `gradlecw` / `gradlecw.bat` сама восстанавливает их через `gradle-compose`, а затем запускает Gradle.

PowerShell (Windows):
```powershell
$env:JAVA_HOME = '<путь к JDK 25>'
$env:JAVA_OPTS = '-Dorg.gradle.java.installations.paths=<путь к JDK 21>'
.\gradlecw.bat :1.20.1-forge:build -Pbuild.release --init-script=gradle/parcool-single-version.init.gradle
```

Linux/macOS:
```bash
JAVA_HOME=/path/to/jdk25 \
JAVA_OPTS="-Dorg.gradle.java.installations.paths=/path/to/jdk21" \
./gradlecw :1.20.1-forge:build -Pbuild.release --init-script=gradle/parcool-single-version.init.gradle
```

Готовый jar появляется в `versions/1.20.1-forge/build/libs/`. Тот же файл собирается в GitHub Actions (`.github/workflows/build.yml`).

## Проверка

Собрано и проверено статически без запуска Minecraft: компиляция 42 исходников, проверка состава jar, манифеста, `firstperson.mixins.json`, refmap, наличия классов/аннотаций микшинов, значений конфигурации по умолчанию и языковых ключей. Внутриигровая проверка не проводилась по условию задачи.
