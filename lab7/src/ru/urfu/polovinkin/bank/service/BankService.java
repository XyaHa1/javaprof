package ru.urfu.polovinkin.bank.service;

import ru.urfu.polovinkin.bank.exception.BankOperationException;
import ru.urfu.polovinkin.bank.exception.InsufficientFundsException;
import ru.urfu.polovinkin.bank.model.*;
import ru.urfu.polovinkin.bank.storage.AccountStorage;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public class BankService {
    private final AccountStorage storage;
    private final List<Transaction> transactions;

    public BankService(int storageCapacity) {
        this.storage = new AccountStorage(storageCapacity);
        this.transactions = new ArrayList<>();
    }

    public void addAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Счёт не может быть null.");
        }
        validateAccountNumberUnique(account.getNumber());

        if (!storage.add(account)) {
            throw new BankOperationException(
                    "Хранилище заполнено (максимум " + storage.capacity() + " счетов)."
            );
        }
    }

    public AccountStorage getAccounts() {
        return storage;
    }

    public void deposit(Account account, BigDecimal amount) {
        account.deposit(amount);
        transactions.add(new Transaction(account.getNumber(), TransactionType.DEPOSIT, amount, LocalDateTime.now()));
    }

    public void withdraw(Account account, BigDecimal amount) throws InsufficientFundsException {
        account.withdraw(amount);
        transactions.add(new Transaction(account.getNumber(), TransactionType.WITHDRAW, amount, LocalDateTime.now()));
    }

    public BigDecimal applyInterest(Account account) {
        if (!(account instanceof SavingsAccount savingsAccount)) {
            throw new BankOperationException("Начисление процентов доступно только для сберегательного счёта.");
        }
        BigDecimal balanceBefore = savingsAccount.getBalance();
        savingsAccount.applyInterest();
        BigDecimal interestAmount = savingsAccount.getBalance().subtract(balanceBefore);

        transactions.add(new Transaction(savingsAccount.getNumber(), TransactionType.INTEREST, interestAmount, LocalDateTime.now()));
        return interestAmount;
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public List<Transaction> getSortedTransactionsByAmount() {
        if (transactions.isEmpty()) {
            throw new NoSuchElementException("История транзакций пуста.");
        }
        if (transactions.size() < 2) {
            throw new BankOperationException("Недостаточно транзакций для сортировки (нужно минимум 2).");
        }
        Collections.sort(transactions);
        return Collections.unmodifiableList(transactions);
    }

    public void validateAccountNumberUnique(int number) {
        for (Account existingAccount : storage) {
            if (existingAccount.getNumber() == number) {
                throw new BankOperationException("Счёт с номером " + number + " уже существует.");
            }
        }
    }
}
