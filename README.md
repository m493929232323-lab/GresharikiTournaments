# GresharikiTournaments

Плагин для Paper/Spigot 1.20+: лаки-блоки на аренах и шахтёрские турниры.

## Возможности
- **Лаки-блоки** — спавнятся на аренах типа LUCKYBLOCKS, за ломание дают деньги (Vault) и шанс на особые награды. Ставить лаки-блоки игрокам можно где угодно — это обычные блоки; награду даёт только блок от спавнера.
- **Турниры** — раз в 30 минут автоматически стартует 10-минутный турнир: кто наломает больше случайной руды. Топ-3 получают 150000/100000/50000 монет.

## Команды
- `/gareas pos1`, `/gareas pos2`, `/gareas create <имя> <luckyblocks|lumberjack>`, `/gareas list`, `/gareas info <имя>`, `/gareas delete <имя>` — управление аренами (право `greshariki.admin`).
- `/gtournament start|stop|status` — управление турниром (start/stop — админ).

## Сборка
Локально: `mvn package` → джарник в `target/`.
На GitHub: вкладка Actions собирает джарник автоматически (Artifacts → GresharikiTournaments).

## Конфиг
`config.yml` — настройки лаки-блоков и турниров, `arenas.yml` — создаётся плагином.
Для теста поставь `interval-minutes: 2` и `duration-minutes: 2`.
