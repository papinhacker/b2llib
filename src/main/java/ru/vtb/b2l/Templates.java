package ru.vtb.b2l;

/**
 * Эталонные транзакции (строки TCR как в файлах стенда). Возвращаются «сырыми»: случайные данные —
 * {@link TransactionDto#generateRandomData}, данные теста — {@link TransactionDto#setSpecificData}.
 */
public final class Templates {

    private Templates() {
    }

    public static TransactionDto cashIn() {
        TransactionDto dto = new TransactionDto();
        dto.setZeroLine("06204893470540070387000   78888844292900000172751100418511018000000010000643000000010000643VTB Bank                 Moskva       RU 601100000     1009N2594925 2 0500000");
        dto.setFirstLine("0621            000000                                                          VB24           387053  000000000000  000000  0 9                             000000000  ");
        dto.setThirdLine("0623            CR                                                                                                                                                      ");
        dto.setFifthLine("0625               00000001000064300        0000 000000000000                              000000000000000 0000000000000000000000000000              0000000000000000   ");
        dto.setSeventhLine("062720001241018604020643        C8E9A81D01EE3C003D97CBB3ECC81780010A800004000003A000000000000000000F030000160000000006000000D32CFE84                                    ");
        dto.setEighthLine("0628202410181430434292670025872503001387053  VB24           16    q 888884      8023Altufevskoe shosse 1          127562    201                    00000000             ");
        return dto;
    }

    public static TransactionDto cashInReversed() {
        TransactionDto dto = new TransactionDto();
        dto.setZeroLine("26204893470540070387000   78888844292900000172751100418511018000000010000643000000010000643VTB Bank                 Moskva       RU 601100000     1009N2594925 2 0500000");
        dto.setFirstLine("2621            000000                                                          VB24           387053  000000000000  000000  0 9                             000000000  ");
        dto.setThirdLine("2623            CR                                                                                                                                                      ");
        dto.setFifthLine("2625               00000001000064300        0000 000000000000                              000000000000000 0000000000000000000000000000              0000000000000000   ");
        dto.setSeventhLine("262720001241018604020643        C8E9A81D01EE3C003D97CBB3ECC81780010A800004000003A000000000000000000F030000160000000006000000D32CFE84                                    ");
        dto.setEighthLine("2628202410181430434292670025872503001387053  VB24           16    q 888884      8023Altufevskoe shosse 1          127562    201                    00000000             ");
        return dto;
    }

    public static TransactionDto withdraw() {
        TransactionDto dto = new TransactionDto();
        dto.setZeroLine("07005368292015341868000   78888844292900000172868100418511018000000010000643000000010000643VTB Bank CASH            Moskva       RU 601100000   9 1009N2908305 2 0500000");
        dto.setFirstLine("0701            000000                                                          VB24           387053  000000000000  000000  0 9 0                           000000000  ");
        dto.setFifthLine("0705               00000001000064300        0000 000000000000                              000000000000000 0000000000000000000000000000              0000000000000000   ");
        dto.setSeventhLine("070701001241018604020643        6602E0B3014E39008F9B055AEDF5107F10A08000040000000322000000000100000000000000000000000100FF                                              ");
        dto.setEighthLine("0708202410181448354292670127103103001387053  VB24           16    q 888884      8018Altufevskoe shosse 1          127562    201                    00000000             ");
        return dto;
    }

    public static TransactionDto withdrawReversed() {
        TransactionDto dto = new TransactionDto();
        dto.setZeroLine("27005368292015341868000   78888844292900000172868100418511018000000010000643000000010000643VTB Bank CASH            Moskva       RU 601100000   9 1009N2908305 2 0500000");
        dto.setFirstLine("2701            000000                                                          VB24           387053  000000000000  000000  0 9 0                           000000000  ");
        dto.setFifthLine("2705               00000001000064300        0000 000000000000                              000000000000000 0000000000000000000000000000              0000000000000000   ");
        dto.setSeventhLine("270701001241018604020643        6602E0B3014E39008F9B055AEDF5107F10A08000040000000322000000000100000000000000000000000100FF                                              ");
        dto.setEighthLine("2708202410181448354292670127103103001387053  VB24           16    q 888884      8018Altufevskoe shosse 1          127562    201                    00000000             ");
        return dto;
    }

    /**
     * Cash-in самоинкассации; атрибуты самоинкассации — {@link TransactionDto#addSelfCollectionAttributes}.
     */
    public static TransactionDto selfCollectionCashIn() {
        TransactionDto dto = new TransactionDto();
        dto.setZeroLine("06200000000000000000000   78888846209905532827977100418510728000000000000   000000010000643Bank VTB (PAO)           g. Moskva    RU 601200000     1009NI9AE9K5 0 0100000");
        dto.setFirstLine("0621            000000                                                          VB24           375273  000000000000  000000  0 9                             000000000  ");
        dto.setThirdLine("0623            BBAT=GA;F103=8;F104=8729984720;F111.2=000000000220;F111.4=00000;F111.5=621350898620980306;                                                              ");
        dto.setEighthLine("0628202607281835380000000002200000   375273  VB24           00    L               00D. 1, SH. ALTUF'EVSKOE        127106                           00000000             ");
        return dto;
    }

    /**
     * Транзакция 05, которую сервис не обрабатывает («мусор» нагрузочных файлов).
     */
    public static TransactionDto trash() {
        TransactionDto dto = new TransactionDto();
        dto.setZeroLine("05102200240221266071000   78888844292900000172496100418511018000000100000643000000100000643VTB Bank                 Moskva       RU 653800000     1009N2791295 2 0500000");
        dto.setFirstLine("0511            000000                                                          VB24           387053  000000000000  000000  0 9                             000000000  ");
        dto.setFifthLine("0515               00000010000064300        0000 000000000000                              000000000000000 0000000000000000000000000000              0000000000000000   ");
        dto.setSeventhLine("051700091241018604020643        889FA654038C39000A48F6B84E089DF5A5018000040000A03000A00000001000000002B924F6CD2CA5670F10010000000000000000000000000000                  ");
        dto.setEighthLine("0518202410181208514292670127013012091387053  VB24           16    q 888884      8032Altufevskoe shosse 1          127562    206                    00000000             ");
        return dto;
    }

    /**
     * Копирует идентифицирующие поля (дата, время, ARN, RRN, коды, мерчант, терминал, карта, сумма…) — для пары
     * «операция + её сторно».
     *
     * @return to
     */
    public static TransactionDto copyTransactionData(TransactionDto from, TransactionDto to) {
        if (to.getAllInitializedLines().isEmpty() || from.getAllInitializedLines().isEmpty()) {
            throw new RuntimeException("Both classes must be initialized before copying transaction data");
        }
        to.setTransactionDate(from.getTransactionDate());
        to.setTransactionTime(from.getTransactionTime());
        to.setAcquirerReferenceNumber(from.getAcquirerReferenceNumber());
        to.setAuthorizationCode(from.getAuthorizationCode());
        to.setRetrievalReferenceNumber(from.getRetrievalReferenceNumber());
        to.setTransactionIdentifier(from.getTransactionIdentifier());
        to.setMerchantCategoryCode(from.getMerchantCategoryCode());
        to.setMerchantCountryCode(from.getMerchantCountryCode());
        to.setMerchantCity(from.getMerchantCity());
        to.setMerchantName(from.getMerchantName());
        to.setCardAcceptorID(from.getCardAcceptorID());
        to.setTerminalID(from.getTerminalID());
        to.setAccountNumber(from.getAccountNumber());
        to.setCardExpirationDate(from.getCardExpirationDate());
        to.setDestinationChannel(from.getDestinationChannel());
        to.setDestinationCurrencyCode(from.getDestinationCurrencyCode());
        to.setDestinationAmount(from.getDestinationAmount());
        to.setDataContent(from.getDataContent());
        to.setSurchargeAmount(from.getSurchargeAmount());
        return to;
    }
}
