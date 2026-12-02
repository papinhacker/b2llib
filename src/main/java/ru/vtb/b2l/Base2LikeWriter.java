package ru.vtb.b2l;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Запись B2L-файла. Строки разделяются "\n", после последней строки — тоже "\n"; кодировка UTF-8.
 */
public final class Base2LikeWriter {

    /** Заголовок файла (запись 90) формата {@link Format#EXTENDED} */
    public static final String HEADER =
            "9088888424292                                                               024                                                                                         ";
    /** Дополнительные записи после каждой транзакции формата {@link Format#EXTENDED} */
    public static final List<String> ADDITIONAL_RECORDS = List.of(
            "5000888884888884WAY4  78888844292900000172827071                                                                                                                        ",
            "5001EMB_NAME=KUDRYAVTSEV/PANFIL;                                                                                                                                        ");
    /**
     * Трейлеры (записи 91 и 92) формата {@link Format#EXTENDED}. Значения постоянные (как в генераторе нагрузочных
     * файлов): количество и суммы по файлу не пересчитываются.
     */
    public static final List<String> TRAILERS = List.of(
            "91008888840000000000000030000000000000001200000100000000008800000002400001000000024000000000000000000000000000300000000000000000000000000000000000000000000000000       ",
            "920088888400000000000000300000000000000012000001000000000089000000        000000025000000000000000000000000000300000000000000000000000000000000000000000000000000       ");

    public enum Format {
        /** Только записи транзакций — файлы для функциональных тестов */
        PLAIN,
        /** Как в проде: заголовок 90, после каждой транзакции записи 5000/5001, трейлеры 91/92 — файлы для нагрузки */
        EXTENDED
    }

    private Base2LikeWriter() {
    }

    /**
     * @return строки файла
     */
    public static List<String> lines(List<TransactionDto> transactions, Format format) {
        List<String> lines = new ArrayList<>();
        if (format == Format.EXTENDED) {
            lines.add(HEADER);
        }
        for (TransactionDto dto : transactions) {
            lines.addAll(dto.getAllInitializedLines());
            if (format == Format.EXTENDED) {
                lines.addAll(ADDITIONAL_RECORDS);
            }
        }
        if (format == Format.EXTENDED) {
            lines.addAll(TRAILERS);
        }
        return lines;
    }

    /**
     * Пишет файл (каталог должен существовать; существующий файл перезаписывается).
     *
     * @return file
     */
    public static Path write(Path file, List<TransactionDto> transactions, Format format) {
        StringBuilder content = new StringBuilder();
        for (String line : lines(transactions, format)) {
            content.append(line).append('\n');
        }
        try {
            return Files.writeString(file, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось записать B2L-файл '%s': %s".formatted(file, e.getMessage()), e);
        }
    }
}
