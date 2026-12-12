package ru.urfu.polovinkin.bank.model;

import ru.urfu.polovinkin.bank.exception.InsufficientFundsException;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Account {
    protected final int number;
    protected final String owner;
    protected BigDecimal balance;

    public Account(int number, String owner, BigDecimal balance) {
        this.number = number;
        this.owner = owner;
        this.balance = balance;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public int getNumber() {
        return number;
    }

    public String getDescription() {
        return String.format("Счёт №%d, владелец: %s, баланс: %s", number, owner, balance);
    }

    public abstract void deposit(BigDecimal amount);

    public abstract void withdraw(BigDecimal amount) throws InsufficientFundsException;

    protected void validate() {
        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Баланс не может быть отрицательным");
        }
        if (number <= 0) {
            throw new IllegalArgumentException("Номер счёта должен быть положительным");
        }
        if (owner == null || owner.isEmpty()) {
            throw new IllegalArgumentException("Владелец не может быть пустым");
        }
    }

    protected void validateAmount(BigDecimal amount, String errorMessage) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    @Override
    public String toString() {
        return String.format("Account{number=%d, owner=%s, balance=%s}", number, owner, balance);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;

        if (obj == null || getClass() != obj.getClass()) return false;

        Account account = (Account) obj;
        return number == account.number &&
                Objects.equals(owner, account.owner) &&
                Objects.equals(balance, account.balance);
    }
}
