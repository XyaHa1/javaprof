package ru.urfu.polovinkin.bank.model;

public enum TransactionType {
    DEPOSIT("Пополнение счёта"),
    WITHDRAW("Снятие средств"),
    INTEREST("Начисление процентов");

    private final String title;

    TransactionType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public String getSign() {
        return switch (this) {
            case DEPOSIT, INTEREST -> "+";
            case WITHDRAW -> "-";
        };
    }
}
