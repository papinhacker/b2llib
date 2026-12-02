# b2llib

Генерация и разбор Base2Like (B2L) файлов клиринга BATM. Общая библиотека для:
- автотестов (`batm`) — файлы `PLAIN`;
- генератора нагрузочных файлов (`Base2Like_files_generator`) — файлы `EXTENDED`;
- `UAT-helper`.

`ru.vtb:b2llib:1.0.0`, Java 21. Зависимости: только commons-lang3. Lombok нужен только при сборке.

## Формат файла

Строка — одна запись длиной 168 символов. Строки разделяются `\n`, после последней строки `\n` тоже стоит.

| Запись | Первые символы | `PLAIN` | `EXTENDED` |
|---|---|---|---|
| Заголовок | `90` | — | первая строка |
| Транзакция: записи TCR 0–8 | код транзакции `05 06 07 25 26 27`, 4-й символ — номер TCR | да | да |
| Дополнительные записи | `5000`, `5001` | — | после каждой транзакции |
| Трейлеры | `91`, `92` | — | две последние строки |

Значения заголовка, дополнительных записей и трейлеров в `EXTENDED` — постоянные, как в генераторе нагрузочных файлов
(`Base2LikeWriter.HEADER / ADDITIONAL_RECORDS / TRAILERS`). Количество и суммы в трейлерах не пересчитываются.

### Правило разбора (`Base2LikeReader`)
- Запись транзакции — строка, у которой код транзакции из списка выше, а 4-й символ — цифра 0–8.
- Новая транзакция начинается, если код сменился или номер TCR не больше предыдущего.
- Остальные строки пропускаются: заголовок, трейлеры, `50xx`, `9999` из старых файлов, пустые.
- Признак конца файла не нужен: последняя транзакция не теряется. Старые файлы со строкой `9999` читаются так же.

## API

```java
GenerationContext ctx = new GenerationContext(
        clock,                     // время транзакции, срок карты, самоинкассация
        () -> bankDate,            // дата транзакции (LocalDate)
        Bin::genRandAccNumWithOnlyVtbBin,  // номер карты
        () -> "Moscow",            // город мерчанта
        "VTB Bank",                // название мерчанта
        () -> defaultTerminal,     // терминал, если в данных нет TERMINAL_ID / TERMINAL_TYPE
        type -> terminalsByType.get(type)); // TERMINAL_TYPE -> терминалы; null — неизвестный тип

// одна транзакция
TransactionDto cashIn = Templates.cashIn().generateRandomData(ctx)
        .setSpecificData(Map.of(B2LKeys.RRN, "123456789012"), ctx);

// операция + сторно
TransactionDto withdraw = Templates.withdraw().generateRandomData(ctx).setSpecificData(data, ctx);
TransactionDto reversal = Templates.copyTransactionData(withdraw, Templates.withdrawReversed());

// самоинкассация
TransactionDto sc = Templates.selfCollectionCashIn().setSpecificData(data, ctx).addSelfCollectionAttributes(clock);

// смесь нагрузочного файла по квотам маски (+5% транзакций 05)
List<TransactionDto> mix = LoadMix.generate(B2LMask.D_038cto, 1000, 5, data, ctx);

// запись и чтение
Path file = Base2LikeWriter.write(dir.resolve(B2LFileNames.fileName(B2LMask.D_038cto, "01.183")), mix,
        Base2LikeWriter.Format.EXTENDED);
List<TransactionDto> read = Base2LikeReader.read(file);

// имена
B2LMask.recognize("D_038cto01.183");                  // D_038cto
B2LFileNames.toUfx("D_038cto01.183", clock);          // 238ctoufx01.183_<год>.xml
B2LFileNames.toJsonUfx("D_038cto01.183", clock);      // D_038cto01.183_<год>.json
```

Ключи `setSpecificData` (`B2LKeys`): `TERMINAL_ID`, `RRN`, `CURRENCY`, `AUTH_CODE`, `MCC`, `AMOUNT_FEE`,
`ACCOUNT_NUMBER`, `TERMINAL_TYPE`. Строковые значения ключей те же, что в `MapsKeysConstants` проекта batm.

## Подключение

### batm
Зависимость `ru.vtb:b2llib`. Контекст из БД стенда собирает `ru.vtb.core.utils.B2LContext`:
- дата — опердень trans-agr-srv;
- терминалы — из БД клиринга;
- мерчант "Open Bank", город — Datafaker.

Файлы тестов — `PLAIN` (`B2LHelper.generateBase2LikeFile`).

### Base2Like_files_generator
Замена в проекте:

| Было | Стало |
|---|---|
| `Base2LikeHelper.generateBase2LikeFile(fileName, data, count, trash)` | `LoadMix.generate(B2LMask.recognize(fileName), count, trash, data, ctx)` + `Base2LikeWriter.write(path, mix, Format.EXTENDED)` |
| `Base2LikeHelper.generateBase2LikeFileName(mask, suffix)` | `B2LFileNames.fileName(mask, suffix)` |
| `Base2LikeHelper.getBase2LikeTransactionsFromFile` | `Base2LikeReader.read` |
| `ru.vtb.static_data.TransactionDto / B2LMask / Bin` | классы `ru.vtb.b2l` (`Bin.generateRandAccNum()` → `genRandAccNum()`) |

Контекст, при котором результат совпадает с генератором:
- `transactionDate` — `() -> LocalDate.now(clock)`;
- `accountNumber` — `() -> Bin.getRandomAccountNumber(List.of(Bin.AMERICAN_EXPRESS, Bin.UNION_PAY))`;
- `merchantCity` — `() -> "Moscow"`, `merchantName` — `"VTB Bank"`;
- `defaultTerminalId` — случайный из `DBHelper.getFlToJsonTerminals()`;
- `terminalsByType` — по ключам генератора: `FL_TO_JSON` → `getFlToJsonTerminals()`, `CORP_TO_JSON` → `getCorpToJsonTerminals()`.

В данных — ключ `B2LKeys.TERMINAL_TYPE` (вместо `EnvConstants.TERMINAL_TYPE`).

Модель транзакции взята из batm. Отличия от модели генератора:
- `getSurchargeAmount()` без TCR 4 возвращает `null`, а не `"0.00"`;
- `isP2P()` — любой из признаков P2P, а не все сразу;
- `addP2PAttributes()` не вызывает `generateRandomData` и заполняет номер карты получателя.

### UAT-helper
Шаблоны (`getNew…TransactionReference`), связки и имена — из `Templates`, `B2LFileNames`, `B2LMask`.
Контекст — из `uat.properties` и его `DBHelper`. Файлы — `PLAIN`.

## Сборка и публикация

```bash
./mvnw verify
```

`./mvnw` и `mvn` из каталога проекта берут `.mvn/settings.xml` (зеркало sfera, как в batm).

Публикация — в репозиторий, куда у вас есть права:

```bash
./mvnw deploy -DaltDeploymentRepository=<id сервера из settings.xml>::<URL репозитория>
```

Учётная запись — `<server>` с тем же id в settings.xml (`MVN_USR` / `MVN_PSW`).
