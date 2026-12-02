package ru.vtb.b2l;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Данные окружения для генерации транзакций — то, что в каждом проекте своё (опердень и терминалы из БД стенда,
 * пул счетов, мерчант). Все значения обязательны: библиотека не подставляет значения по умолчанию.
 *
 * @param clock             часы: время транзакции, срок действия карты
 * @param transactionDate   дата транзакции (например, опердень сервиса)
 * @param accountNumber     номер карты для обычной (не purchase-by-cash) транзакции
 * @param merchantCity      город мерчанта
 * @param merchantName      название мерчанта
 * @param defaultTerminalId терминал, если в данных не задан TERMINAL_ID/TERMINAL_TYPE
 * @param terminalsByType   терминалы по значению {@link B2LKeys#TERMINAL_TYPE}; неизвестный тип — null
 */
public record GenerationContext(Clock clock,
                                Supplier<LocalDate> transactionDate,
                                Supplier<String> accountNumber,
                                Supplier<String> merchantCity,
                                String merchantName,
                                Supplier<String> defaultTerminalId,
                                Function<String, List<String>> terminalsByType) {

    public GenerationContext {
        Objects.requireNonNull(clock, "clock");
        Objects.requireNonNull(transactionDate, "transactionDate");
        Objects.requireNonNull(accountNumber, "accountNumber");
        Objects.requireNonNull(merchantCity, "merchantCity");
        Objects.requireNonNull(merchantName, "merchantName");
        Objects.requireNonNull(defaultTerminalId, "defaultTerminalId");
        Objects.requireNonNull(terminalsByType, "terminalsByType");
    }

    /**
     * @return терминалы типа
     * @throws UnsupportedOperationException тип неизвестен (terminalsByType вернул null)
     * @throws IllegalStateException          терминалов этого типа нет
     */
    public List<String> terminals(String terminalType) {
        List<String> terminals = terminalsByType.apply(terminalType);
        if (terminals == null) {
            throw new UnsupportedOperationException("Unknown terminal type was provided: '%s'".formatted(terminalType));
        }
        if (terminals.isEmpty()) {
            throw new IllegalStateException("Нет терминалов типа '%s'".formatted(terminalType));
        }
        return terminals;
    }
}
