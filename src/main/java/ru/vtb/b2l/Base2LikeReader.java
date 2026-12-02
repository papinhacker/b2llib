package ru.vtb.b2l;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Разбор B2L-файла на транзакции.
 * <ul>
 *     <li>Запись транзакции — строка, у которой первые два символа — код транзакции ({@link #TRANSACTION_CODES}),
 *     а четвёртый — номер TCR 0–8.</li>
 *     <li>Новая транзакция начинается, если код транзакции сменился или номер TCR не больше предыдущего
 *     (TCR одной транзакции идут по возрастанию).</li>
 *     <li>Остальные строки пропускаются: заголовок 90, трейлеры 91/92, дополнительные записи 50xx, служебная строка
 *     "9999" из старых файлов, пустые строки.</li>
 *     <li>Последняя транзакция файла не теряется: признак конца файла не нужен.</li>
 * </ul>
 */
public final class Base2LikeReader {

    /** Коды транзакций: 05 — покупка, 06 — cash-in, 07 — выдача; 25/26/27 — их сторно */
    public static final Set<String> TRANSACTION_CODES = Set.of("05", "06", "07", "25", "26", "27");

    private Base2LikeReader() {
    }

    public static List<TransactionDto> read(Path file) {
        try {
            return parse(Files.readAllLines(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать B2L-файл '%s': %s".formatted(file, e.getMessage()), e);
        }
    }

    public static List<TransactionDto> parse(List<String> lines) {
        List<TransactionDto> transactions = new ArrayList<>();
        TransactionDto current = null;
        String currentCode = null;
        int lastTcr = -1;
        for (String line : lines) {
            if (!isTransactionRecord(line)) {
                continue;
            }
            String code = line.substring(0, 2);
            int tcr = line.charAt(3) - '0';
            if (current == null || !code.equals(currentCode) || tcr <= lastTcr) {
                current = new TransactionDto();
                transactions.add(current);
                currentCode = code;
            }
            current.addLine(line);
            lastTcr = tcr;
        }
        return transactions;
    }

    /**
     * @return строка — запись TCR транзакции
     */
    public static boolean isTransactionRecord(String line) {
        return line.length() >= 4
                && TRANSACTION_CODES.contains(line.substring(0, 2))
                && line.charAt(3) >= '0' && line.charAt(3) <= '8';
    }
}
