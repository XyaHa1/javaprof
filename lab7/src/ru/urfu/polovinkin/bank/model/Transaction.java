package ru.urfu.polovinkin.bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record Transaction(
        int accountNumber,
        TransactionType type,
        BigDecimal amount,
        LocalDateTime timestamp
) implements Comparable<Transaction> {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public Transaction {
        if (type == null) {
            throw new IllegalArgumentException("Тип транзакции не может быть null");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Сумма транзакции не может быть отрицательной");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Время транзакции не может быть null");
        }
    }

    @Override
    public int compareTo(Transaction other) {
        if (other == null) {
            throw new NullPointerException("Нельзя сравнить транзакцию с null");
        }
        int amountComparison = other.amount.compareTo(this.amount);
        if (amountComparison != 0) {
            return amountComparison;
        }
        return this.timestamp.compareTo(other.timestamp);
    }

    public String getFormattedInfo() {
        return String.format("[%s] Счёт №%d | %s: %s%s",
                timestamp.format(FORMATTER),
                accountNumber,
                type.getTitle(),
                type.getSign(),
                amount);
    }
}
