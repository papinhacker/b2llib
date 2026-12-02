package ru.vtb.b2l;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class Base2LikeReaderTest {

    @TempDir
    Path dir;

    private static List<TransactionDto> sample() {
        GenerationContext ctx = TestContexts.context();
        TransactionDto withdraw = Templates.withdraw().generateRandomData(ctx).setSpecificData(Map.of(), ctx);
        TransactionDto reversal = Templates.copyTransactionData(withdraw, Templates.withdrawReversed());
        return List.of(
                Templates.cashIn().generateRandomData(ctx).setSpecificData(Map.of(B2LKeys.RRN, "111111111111"), ctx),
                withdraw,
                reversal,
                Templates.cashIn().generateRandomData(ctx).setSpecificData(Map.of(B2LKeys.RRN, "222222222222"), ctx));
    }

    private static List<List<String>> lines(List<TransactionDto> transactions) {
        return transactions.stream().map(TransactionDto::getAllInitializedLines).toList();
    }

    @Test
    void plainFileWithoutEndMarkerKeepsLastTransaction() {
        List<TransactionDto> written = sample();
        Path file = Base2LikeWriter.write(dir.resolve("298cto01.001"), written, Base2LikeWriter.Format.PLAIN);

        List<TransactionDto> read = Base2LikeReader.read(file);

        assertEquals(lines(written), lines(read));
        assertEquals("222222222222", read.get(3).getRetrievalReferenceNumber());
    }

    @Test
    void plainFileHasOnlyTransactionLines() throws Exception {
        List<TransactionDto> written = sample();
        Path file = Base2LikeWriter.write(dir.resolve("f"), written, Base2LikeWriter.Format.PLAIN);

        List<String> expected = new ArrayList<>();
        written.forEach(t -> expected.addAll(t.getAllInitializedLines()));
        assertEquals(expected, Files.readAllLines(file));
        assertTrue(Files.readString(file).endsWith("\n"));
        assertFalse(Files.readString(file).contains("9999"));
    }

    @Test
    void extendedFileSkipsHeaderAdditionalRecordsAndTrailers() throws Exception {
        List<TransactionDto> written = sample();
        Path file = Base2LikeWriter.write(dir.resolve("f"), written, Base2LikeWriter.Format.EXTENDED);

        List<String> fileLines = Files.readAllLines(file);
        assertEquals(Base2LikeWriter.HEADER, fileLines.get(0));
        assertEquals(Base2LikeWriter.TRAILERS, fileLines.subList(fileLines.size() - 2, fileLines.size()));
        assertEquals(Base2LikeWriter.ADDITIONAL_RECORDS.size() * written.size(),
                fileLines.stream().filter(l -> l.startsWith("50")).count());

        assertEquals(lines(written), lines(Base2LikeReader.read(file)));
    }

    @Test
    void oldFileWithEndMarkerIsReadTheSame() throws Exception {
        List<TransactionDto> written = sample();
        List<String> old = new ArrayList<>(Base2LikeWriter.lines(written, Base2LikeWriter.Format.PLAIN));
        old.add("9999");
        Path file = Files.write(dir.resolve("old"), old);

        assertEquals(lines(written), lines(Base2LikeReader.read(file)));
    }

    @Test
    void singleTransaction() {
        List<TransactionDto> written = List.of(sample().get(0));
        Path file = Base2LikeWriter.write(dir.resolve("f"), written, Base2LikeWriter.Format.PLAIN);

        assertEquals(lines(written), lines(Base2LikeReader.read(file)));
    }

    @Test
    void transactionsWithoutTcr8AreSplitBySequence() {
        // две транзакции 06 подряд без TCR 8: новая начинается, когда номер TCR не растёт
        TransactionDto first = new TransactionDto();
        first.setZeroLine(Templates.cashIn().getZeroLine());
        first.setFirstLine(Templates.cashIn().getFirstLine());
        TransactionDto second = new TransactionDto();
        second.setZeroLine(Templates.cashIn().getZeroLine());
        second.setThirdLine(Templates.cashIn().getThirdLine());

        List<TransactionDto> read = Base2LikeReader.parse(Base2LikeWriter.lines(List.of(first, second), Base2LikeWriter.Format.PLAIN));

        assertEquals(lines(List.of(first, second)), lines(read));
    }

    @Test
    void codeChangeStartsNewTransaction() {
        // cash-in без TCR 8 и сразу выдача: смена кода транзакции — новая транзакция
        TransactionDto cashIn = new TransactionDto();
        cashIn.setZeroLine(Templates.cashIn().getZeroLine());
        TransactionDto withdraw = new TransactionDto();
        withdraw.setFirstLine(Templates.withdraw().getFirstLine());
        withdraw.setEighthLine(Templates.withdraw().getEighthLine());

        List<TransactionDto> read = Base2LikeReader.parse(List.of(
                cashIn.getZeroLine(), withdraw.getFirstLine(), withdraw.getEighthLine()));

        assertEquals(2, read.size());
        assertEquals(cashIn.getAllInitializedLines(), read.get(0).getAllInitializedLines());
        assertEquals(withdraw.getAllInitializedLines(), read.get(1).getAllInitializedLines());
    }

    @Test
    void emptyAndServiceOnlyFile() {
        assertEquals(List.of(), Base2LikeReader.parse(List.of()));
        assertEquals(List.of(), Base2LikeReader.parse(List.of("", "9999", Base2LikeWriter.HEADER, "91", "x")));
    }

    @Test
    void missingFileFailsWithPath() {
        Path missing = dir.resolve("missing");
        Exception e = assertThrows(java.io.UncheckedIOException.class, () -> Base2LikeReader.read(missing));
        assertTrue(e.getMessage().contains(missing.toString()));
    }
}
