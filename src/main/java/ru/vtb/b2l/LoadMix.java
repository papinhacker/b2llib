package ru.vtb.b2l;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static ru.vtb.b2l.B2LKeys.ACCOUNT_NUMBER;
import static ru.vtb.b2l.B2LMask.D_038cto;
import static ru.vtb.b2l.B2LMask._038cts;
import static ru.vtb.b2l.RandomPick.getRandomFromList;

/**
 * Смесь транзакций нагрузочного файла по квотам маски (логика генератора нагрузочных файлов).
 * <ul>
 *     <li>298cto, VTB24_038cto: 70% выдач (часть — парами «выдача + сторно»), 30% cash-in;</li>
 *     <li>CORP_038cto: только выдачи, есть пары со сторно;</li>
 *     <li>CORP_038ctd, OPS_038ctd, 038cts: только cash-in (038cts — самоинкассация);</li>
 *     <li>D_038cto: 70% выдач, 30% cash-in, пары со сторно у обоих.</li>
 * </ul>
 * Сторно (в парах) — не больше count / 100 + 2 (округлено до чётного). Дополнительно trashPercent% от count —
 * транзакции 05 ({@link Templates#trash()}), которые сервис не обрабатывает. Порядок транзакций случайный.
 * Номер карты у всех транзакций файла один: D_038cto — любой платёжной системы, остальные — внутренних ВТБ.
 */
public final class LoadMix {

    private LoadMix() {
    }

    /**
     * @param data данные для {@link TransactionDto#setSpecificData} (не изменяется)
     */
    public static List<TransactionDto> generate(B2LMask mask, int count, int trashPercent,
                                                Map<String, String> data, GenerationContext context) {
        Map<String, String> fileData = new HashMap<>(data);
        List<Bin> bins = mask.equals(D_038cto) ? Arrays.asList(Bin.values()) : Bin.getOnlyInternalVtbBins();
        fileData.put(ACCOUNT_NUMBER, getRandomFromList(bins).genRandAccNum());

        int cashInQuota;
        int withdrawQuota;
        int reversalQuota = (count / 100) + 2;
        reversalQuota = reversalQuota % 2 == 0 ? reversalQuota : reversalQuota + 1;
        boolean cashInReversalFlag;
        boolean withdrawReversalFlag;

        switch (mask) {
            case _298cto, VTB24_038cto -> {
                withdrawQuota = count * 70 / 100;
                cashInQuota = count - withdrawQuota;
                cashInReversalFlag = false;
                withdrawReversalFlag = true;
            }
            case CORP_038cto -> {
                cashInQuota = 0;
                withdrawQuota = count;
                cashInReversalFlag = false;
                withdrawReversalFlag = true;
            }
            case CORP_038ctd, OPS_038ctd, _038cts -> {
                cashInQuota = count;
                withdrawQuota = 0;
                cashInReversalFlag = false;
                withdrawReversalFlag = false;
            }
            case D_038cto -> {
                withdrawQuota = count * 70 / 100;
                cashInQuota = count - withdrawQuota;
                cashInReversalFlag = true;
                withdrawReversalFlag = true;
            }
            default -> throw new IllegalArgumentException("Unable to set transactions quotas for '%s' mask".formatted(mask));
        }

        int otherQuota = count * trashPercent / 100;
        List<TransactionDto> transactions = new ArrayList<>();
        while (cashInQuota != 0 || withdrawQuota != 0 || otherQuota != 0) {
            switch (ThreadLocalRandom.current().nextInt(5)) {
                case 0 -> {
                    if (cashInQuota >= 1) {
                        transactions.add(mask.equals(_038cts)
                                ? Templates.selfCollectionCashIn().setSpecificData(fileData, context).addSelfCollectionAttributes(context.clock())
                                : Templates.cashIn().generateRandomData(context).setSpecificData(fileData, context));
                        cashInQuota--;
                    }
                }
                case 1 -> {
                    if (cashInQuota >= 2 && cashInReversalFlag && reversalQuota >= 2) {
                        transactions.addAll(pair(Templates.cashIn(), Templates.cashInReversed(), fileData, context));
                        cashInQuota -= 2;
                        reversalQuota -= 2;
                    }
                }
                case 2 -> {
                    if (withdrawQuota >= 1) {
                        transactions.add(Templates.withdraw().generateRandomData(context).setSpecificData(fileData, context));
                        withdrawQuota--;
                    }
                }
                case 3 -> {
                    if (withdrawQuota >= 2 && withdrawReversalFlag && reversalQuota >= 2) {
                        transactions.addAll(pair(Templates.withdraw(), Templates.withdrawReversed(), fileData, context));
                        withdrawQuota -= 2;
                        reversalQuota -= 2;
                    }
                }
                default -> {
                    if (otherQuota >= 1) {
                        transactions.add(Templates.trash());
                        otherQuota--;
                    }
                }
            }
        }
        return transactions;
    }

    /**
     * @return операция со случайными данными и её сторно с теми же данными
     */
    private static List<TransactionDto> pair(TransactionDto operation, TransactionDto reversal,
                                             Map<String, String> data, GenerationContext context) {
        operation.generateRandomData(context).setSpecificData(data, context);
        Templates.copyTransactionData(operation, reversal);
        return List.of(operation, reversal);
    }
}
