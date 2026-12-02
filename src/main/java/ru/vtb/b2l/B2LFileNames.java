package ru.vtb.b2l;

import java.time.Clock;
import java.time.Year;

/**
 * Имена B2L-файлов и имена UFX-файлов, в которые их конвертирует сервис.
 */
public final class B2LFileNames {

    private B2LFileNames() {
    }

    /**
     * @param suffix хвост имени: "NN.DDD" (номер файла, день года)
     */
    public static String fileName(B2LMask mask, String suffix) {
        return mask.getName().concat(suffix);
    }

    /**
     * @return имя без хвоста "NN.DDD"
     */
    public static String substringFileMask(String b2lFilename) {
        return b2lFilename.replaceAll("(\\d{2}\\.\\d{3})$", "");
    }

    /**
     * @return имя XML UFX-файла; год — текущий по clock
     */
    public static String toUfx(String b2l, Clock clock) {
        return b2l
                .replace("CORP_", "")
                .replace("D_038", "238")
                .replace("VTB24_038", "138")
                .replace("cto", "ctoufx")
                .replace("ctd", "ctdufx")
                .replace("cta", "ctaufx")
                .concat("_").concat(year(clock)).concat(".xml");
    }

    /**
     * @return имя JSON UFX-файла; год — текущий по clock
     */
    public static String toJsonUfx(String b2l, Clock clock) {
        return b2l.concat("_").concat(year(clock)).concat(".json");
    }

    private static String year(Clock clock) {
        return "%04d".formatted(Year.now(clock).getValue());
    }
}
