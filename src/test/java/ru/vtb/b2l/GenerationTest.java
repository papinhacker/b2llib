package ru.vtb.b2l;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GenerationTest {

    @Test
    void randomDataTakesEnvironmentFromContext() {
        TransactionDto dto = Templates.cashIn().generateRandomData(TestContexts.context());

        assertEquals("20260314", dto.getTransactionDate());
        assertEquals("132030", dto.getTransactionTime());
        assertEquals("44444444", dto.getTerminalID().trim());
        assertEquals("VTB Bank", dto.getMerchantName().trim());
        assertEquals("Moscow", dto.getMerchantCity().trim());
    }

    @Test
    void terminalTypeFromContext() {
        GenerationContext ctx = TestContexts.context();
        TransactionDto dto = Templates.cashIn().generateRandomData(ctx)
                .setSpecificData(Map.of(B2LKeys.TERMINAL_TYPE, "corp"), ctx);
        assertEquals("33333333", dto.getTerminalID().trim());

        assertThrows(UnsupportedOperationException.class,
                () -> Templates.cashIn().setSpecificData(Map.of(B2LKeys.TERMINAL_TYPE, "unknown"), ctx));
    }

    @Test
    void cardExpirationDate() {
        ZonedDateTime now = ZonedDateTime.of(2026, 12, 31, 23, 0, 0, 0, ZoneId.of("Europe/Moscow"));
        assertEquals("2701", TransactionDto.cardExpirationDate(now, 1));
        assertEquals("3502", TransactionDto.cardExpirationDate(now, 98));
    }

    @Test
    void selfCollectionUsesClock() {
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:01Z"), ZoneId.of("Europe/Moscow"));
        GenerationContext ctx = TestContexts.context();
        TransactionDto dto = Templates.selfCollectionCashIn().setSpecificData(Map.of(), ctx).addSelfCollectionAttributes(clock);

        assertEquals("20260101", dto.getTransactionDate());
        assertEquals("030001", dto.getTransactionTime());
        assertTrue(dto.isSelfCollection());
    }

    @Test
    void reversalCopiesOperationData() {
        GenerationContext ctx = TestContexts.context();
        TransactionDto withdraw = Templates.withdraw().generateRandomData(ctx);
        TransactionDto reversal = Templates.copyTransactionData(withdraw, Templates.withdrawReversed());

        assertEquals("27", reversal.getTC());
        assertEquals(withdraw.getRetrievalReferenceNumber(), reversal.getRetrievalReferenceNumber());
        assertEquals(withdraw.getAccountNumber(), reversal.getAccountNumber());
        assertEquals(withdraw.getDestinationAmount(), reversal.getDestinationAmount());
    }

    @Test
    void fileNames() {
        Clock clock = Clock.fixed(Instant.parse("2026-06-01T00:00:00Z"), ZoneId.of("UTC"));
        assertEquals("D_038cto01.152", B2LFileNames.fileName(B2LMask.D_038cto, "01.152"));
        assertEquals("D_038cto", B2LFileNames.substringFileMask("D_038cto01.152"));
        assertEquals(B2LMask.CORP_038ctd, B2LMask.recognize("CORP_038ctd21.005"));
        assertEquals("238ctoufx01.152_2026.xml", B2LFileNames.toUfx("D_038cto01.152", clock));
        assertEquals("038ctdufx21.005_2026.xml", B2LFileNames.toUfx("CORP_038ctd21.005", clock));
        assertEquals("138ctoufx01.001_2026.xml", B2LFileNames.toUfx("VTB24_038cto01.001", clock));
        assertEquals("298cto01.001_2026.json", B2LFileNames.toJsonUfx("298cto01.001", clock));
    }

    @Test
    void binRecognition() {
        for (int i = 0; i < 50; i++) {
            String card = Bin.genRandAccNumWithOnlyVtbBin();
            assertTrue(Bin.getOnlyInternalVtbBins().contains(Bin.recognize(card)), card);
            assertEquals(Bin.recognize(card) == Bin.VISA_VTB ? 16 : 19, card.length(), card);
        }
        assertNotEquals(Bin.AMERICAN_EXPRESS,
                Bin.recognize(Bin.getRandomAccountNumber(List.of(Bin.AMERICAN_EXPRESS))));
    }

    @Test
    void loadMixQuotas() {
        GenerationContext ctx = TestContexts.context();
        Map<String, String> data = new HashMap<>(Map.of(B2LKeys.TERMINAL_TYPE, "fl"));

        assertMix(LoadMix.generate(B2LMask._298cto, 1000, 5, data, ctx), 300, 700, 50, false, true);
        assertMix(LoadMix.generate(B2LMask.CORP_038cto, 200, 5, data, ctx), 0, 200, 10, false, true);
        assertMix(LoadMix.generate(B2LMask.OPS_038ctd, 300, 0, data, ctx), 300, 0, 0, false, false);
        assertMix(LoadMix.generate(B2LMask.D_038cto, 1000, 5, data, ctx), 300, 700, 50, true, true);

        List<TransactionDto> selfCollection = LoadMix.generate(B2LMask._038cts, 50, 0, data, ctx);
        assertEquals(50, selfCollection.size());
        assertTrue(selfCollection.stream().allMatch(TransactionDto::isSelfCollection));
        assertEquals(Map.of(B2LKeys.TERMINAL_TYPE, "fl"), data, "данные вызывающего не меняются");
    }

    private static void assertMix(List<TransactionDto> mix, int cashIn, int withdraw, int trash,
                                  boolean cashInReversals, boolean withdrawReversals) {
        long c06 = count(mix, "06"), c26 = count(mix, "26"), c07 = count(mix, "07"), c27 = count(mix, "27"), c05 = count(mix, "05");
        assertEquals(cashIn, c06 + c26);
        assertEquals(withdraw, c07 + c27);
        assertEquals(trash, c05);
        if (!cashInReversals) assertEquals(0, c26);
        if (!withdrawReversals) assertEquals(0, c27);
        // сторно — не больше квоты и только парами за своей операцией
        int reversalQuota = (cashIn + withdraw) / 100 + 2;
        reversalQuota += reversalQuota % 2;
        assertTrue(c26 + c27 <= reversalQuota / 2 * 2);
        for (int i = 0; i < mix.size(); i++) {
            String tc = mix.get(i).getTC();
            if (tc.equals("26") || tc.equals("27")) {
                TransactionDto operation = mix.get(i - 1);
                assertEquals(tc.equals("26") ? "06" : "07", operation.getTC());
                assertEquals(operation.getRetrievalReferenceNumber(), mix.get(i).getRetrievalReferenceNumber());
            }
        }
        // один номер карты на файл
        assertEquals(1, mix.stream().filter(t -> !t.getTC().equals("05")).map(TransactionDto::getAccountNumber).distinct().count());
    }

    private static long count(List<TransactionDto> mix, String tc) {
        return mix.stream().filter(t -> t.getTC().equals(tc)).count();
    }
}
