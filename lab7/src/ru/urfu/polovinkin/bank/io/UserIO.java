package ru.urfu.polovinkin.bank.io;

import java.math.BigDecimal;

public interface UserIO extends AutoCloseable {
    void print(String message);
    void println(String message);
    int readInt(String prompt);
    int readMenuOption(int min, int max);
    BigDecimal readBigDecimal(String prompt);
    String readString(String prompt);
    @Override
    void close();
}
