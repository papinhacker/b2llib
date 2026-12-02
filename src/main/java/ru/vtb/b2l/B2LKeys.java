package ru.vtb.b2l;

/**
 * Ключи данных для {@link TransactionDto#setSpecificData}.
 */
public final class B2LKeys {

    public static final String TERMINAL_ID = "TERMINAL_ID";
    public static final String RRN = "RRN";
    public static final String CURRENCY = "CURRENCY";
    public static final String AUTH_CODE = "AUTH_CODE";
    public static final String MCC = "MCC";
    /** комиссия: при отсутствии TCR 4 строка создаётся */
    public static final String AMOUNT_FEE = "AMOUNT_FEE";
    /** номер карты; короче 16 символов — генерируется номер с тем же BIN ({@link Bin#recognize}) */
    public static final String ACCOUNT_NUMBER = "ACCOUNT_NUMBER";
    /** тип терминала: случайный терминал из {@link GenerationContext#terminals(String)} */
    public static final String TERMINAL_TYPE = "TERMINAL_TYPE";

    private B2LKeys() {
    }
}
