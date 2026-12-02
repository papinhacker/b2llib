package ru.vtb.b2l;

import org.apache.commons.lang3.RandomStringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static ru.vtb.b2l.RandomPick.getRandomFromList;

/**
 * Платёжные системы по первой цифре номера карты и генерация номеров.
 */
public enum Bin {

    MIR_VTB(List.of("0", "1", "2", "7", "9"), "МИР ВТБ", "wc"),
    MASTERCARD_VTB(List.of("5"), "Master card ВТБ", "mc"),
    //    MAESTRO_VTB(List.of("6"), "Maestro"),
    VISA_VTB(List.of("4"), "Visa ВТБ", "vc"),
    AMERICAN_EXPRESS(List.of("3"), "American Express", "xc"),
    UNION_PAY(List.of("6", "8"), "Union Pay", "uc");

    private final List<String> binRange;
    private final String cardName;
    private final String glCodePostfix;

    Bin(List<String> binRange, String cardName, String glCodePostfix) {
        this.binRange = binRange;
        this.cardName = cardName;
        this.glCodePostfix = glCodePostfix;
    }

    /**
     * @return номер карты случайной внутренней платёжной системы ВТБ ({@link #getOnlyInternalVtbBins()})
     */
    public static String genRandAccNumWithOnlyVtbBin() {
        return getRandomFromList(getOnlyInternalVtbBins()).genRandAccNum();
    }

    /**
     * @return номер карты указанной платёжной системы; без аргумента — любой
     */
    public static String getRandomAccountNumber(Bin... bin) {
        Bin random = bin.length > 0 ? bin[0] : getRandomFromList(Arrays.asList(values()));
        return random.genRandAccNum();
    }

    /**
     * @return номер карты любой платёжной системы, кроме excludeBins
     */
    public static String getRandomAccountNumber(List<Bin> excludeBins) {
        List<Bin> allBins = new ArrayList<>(Arrays.asList(values()));
        allBins.removeAll(excludeBins);
        return getRandomFromList(allBins).genRandAccNum();
    }

    public static String getRandomBinFromBinRange(Bin bin) {
        return getRandomFromList(bin.binRange);
    }

    public static Bin recognize(String cardNumber) {
        for (Bin bin : values()) {
            for (String subBin : bin.binRange) {
                if (cardNumber.startsWith(subBin)) {
                    return bin;
                }
            }
        }
        throw new RuntimeException("Unable to recognize bin of card - " + cardNumber);
    }

    public static String getGlCodePostFixByCardNumber(String cardNumber) {
        return recognize(cardNumber).glCodePostfix;
    }

    private static String generateBinPostfix(Bin bin) {
        String buff = getRandomFromList(bin.binRange);
        if (VISA_VTB.binRange.contains(buff) || AMERICAN_EXPRESS.binRange.contains(buff) || UNION_PAY.binRange.contains(buff) /*предполагаем, что UNIPAY всегда 16 символов*/) {
            return buff.concat(RandomStringUtils.insecure().nextNumeric(16)).substring(0, 16);
        }
        return buff.concat(RandomStringUtils.insecure().nextNumeric(19)).substring(0, 19);
    }

    public static List<Bin> getOnlyInternalVtbBins() {
        return List.of(MIR_VTB, MASTERCARD_VTB, VISA_VTB);
    }

    public String getCardName() {
        return cardName;
    }

    public String genRandAccNum() {
        return generateBinPostfix(this);
    }
}
