package ru.urfu.polovinkin.bank.model;

import ru.urfu.polovinkin.bank.exception.InsufficientFundsException;

import java.math.BigDecimal;

public class BankAccount extends Account {

    public BankAccount(int number, String owner, BigDecimal balance) {
        super(number, owner, balance);
        validate();
    }

    @Override
    public void deposit(BigDecimal amount) {
        validateAmount(amount, "Сумма пополнения должна быть больше нуля");
        balance = balance.add(amount);
    }

    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        validateAmount(amount, "Сумма снятия должна быть больше нуля");
        if (balance.subtract(amount).compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException("Недостаточно средств на счёте №" + number);
        }
        balance = balance.subtract(amount);
    }

    @Override
    public String getDescription() {
        return String.format("Банковский счёт. %s", super.getDescription());
    }

    @Override
    public String toString() {
        return String.format("BankAccount{number=%d, owner='%s', balance=%s}",
                number, owner, balance);
    }
}
