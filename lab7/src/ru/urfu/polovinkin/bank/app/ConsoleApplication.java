package ru.urfu.polovinkin.bank.app;

import ru.urfu.polovinkin.bank.exception.BankOperationException;
import ru.urfu.polovinkin.bank.exception.InsufficientFundsException;
import ru.urfu.polovinkin.bank.io.ConsoleIO;
import ru.urfu.polovinkin.bank.io.UserIO;
import ru.urfu.polovinkin.bank.model.*;
import ru.urfu.polovinkin.bank.service.BankService;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;

public class ConsoleApplication {
    private final UserIO io;
    private final BankService bankService;

    private record BaseAccountData(int number, String owner, BigDecimal balance) {}

    public ConsoleApplication(UserIO io, BankService bankService) {
        this.io = io;
        this.bankService = bankService;
    }

    public static void main(String[] args) {
        try (UserIO io = new ConsoleIO()) {
            BankService bankService = new BankService(20);
            ConsoleApplication app = new ConsoleApplication(io, bankService);
            app.run();
        }
    }

    public void run() {
        boolean isRunning = true;
        while (isRunning) {
            printMenu();
            int choice = io.readMenuOption(1, MainMenuOption.values().length);
            MainMenuOption option = MainMenuOption.fromCode(choice);

            try {
                switch (option) {
                    case OPEN_BANK_ACCOUNT -> openAccount(
                            "обычного банковского счёта",
                            data -> new BankAccount(data.number(), data.owner(), data.balance())
                    );
                    case OPEN_SAVINGS_ACCOUNT -> openAccount(
                            "сберегательного счёта",
                            data -> {
                                BigDecimal rate = io.readBigDecimal("процентную ставку (%)");
                                return rate == null ? null : new SavingsAccount(data.number(), data.owner(), data.balance(), rate);
                            }
                    );
                    case OPEN_CREDIT_ACCOUNT -> openAccount(
                            "кредитного счёта",
                            data -> {
                                BigDecimal limit = io.readBigDecimal("кредитный лимит");
                                return limit == null ? null : new CreditAccount(data.number(), data.owner(), data.balance(), limit);
                            }
                    );
                    case DEPOSIT -> depositToAccount();
                    case WITHDRAW -> withdrawFromAccount();
                    case APPLY_INTEREST -> applyInterestToAccount();
                    case LIST_ACCOUNTS -> printAccounts();
                    case LIST_TRANSACTIONS -> printTransactions(bankService.getTransactions());
                    case SORT_TRANSACTIONS -> sortTransactions();
                    case PROGRAM_INFO -> io.println("— Программа для управления банковскими счетами.");
                    case DEVELOPER_INFO -> io.println("— Разработчик: Половинкин Артём, РИ-250931");
                    case EXIT -> {
                        io.println("— Спасибо за использование программы! Автор: Половинкин Артём.");
                        isRunning = false;
                    }
                }
            } catch (BankOperationException | IllegalArgumentException | NoSuchElementException e) {
                io.println("— Ошибка операции: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        io.println("\n>>> Главное меню");
        io.println("[Открытие счетов]");
        printOptionRange(1, 3);
        io.println("[Операции со счетами]");
        printOptionRange(4, 6);
        io.println("[Отчёты и история]");
        printOptionRange(7, 9);
        io.println("[Система]");
        printOptionRange(10, 12);
    }

    private void printOptionRange(int startCode, int endCode) {
        for (int i = startCode; i <= endCode; i++) {
            MainMenuOption opt = MainMenuOption.fromCode(i);
            io.println(opt.getCode() + ". " + opt.getTitle());
        }
    }

    private void openAccount(String accountTypeTitle, Function<BaseAccountData, Account> accountFactory) {
        io.println("— Открытие " + accountTypeTitle + ".");
        BaseAccountData data = readBaseAccountData();
        if (data == null) return;

        Account account = accountFactory.apply(data);
        if (account == null) return;

        bankService.addAccount(account);
        io.println("— Создан: " + account.getDescription());
    }

    private BaseAccountData readBaseAccountData() {
        int number = io.readInt("номер счёта");
        if (number == 0) return null;

        bankService.validateAccountNumberUnique(number);

        String owner = io.readString("ФИО владельца");
        if (owner == null) return null;

        BigDecimal balance = io.readBigDecimal("начальный баланс");
        if (balance == null) return null;

        return new BaseAccountData(number, owner, balance);
    }

    private void depositToAccount() {
        Account account = selectAccount();
        if (account == null) return;

        BigDecimal amount = io.readBigDecimal("сумму пополнения");
        if (amount == null) return;

        bankService.deposit(account, amount);
        io.println("— Счёт пополнен. Новый баланс: " + account.getBalance());
    }

    private void withdrawFromAccount() {
        Account account = selectAccount();
        if (account == null) return;
        BigDecimal amount = io.readBigDecimal("сумму снятия");
        if (amount == null) return;

        try {
            bankService.withdraw(account, amount);
            io.println("— Средства сняты. Новый баланс: " + account.getBalance());
        } catch (InsufficientFundsException e) {
            io.println("— Отказано в снятии: " + e.getMessage());
        }
    }

    private void applyInterestToAccount() {
        Account account = selectAccount();
        if (account == null) return;

        BigDecimal interest = bankService.applyInterest(account);
        io.println("— Проценты начислены (+" + interest + "). Новый баланс: " + account.getBalance());
    }

    private Account selectAccount() {
        var accounts = bankService.getAccounts();
        if (accounts.isEmpty()) {
            io.println("— Список счетов пуст. Сначала откройте счёт.");
            return null;
        }
        printAccounts();
        while (true) {
            int index = io.readInt("порядковый номер счёта из списка (1-" + accounts.size() + ")");
            if (index == 0) return null;
            if (index >= 1 && index <= accounts.size()) {
                return accounts.get(index - 1);
            }
            io.println("— Неверный порядковый номер!");
        }
    }

    private void sortTransactions() {
        List<Transaction> sorted = bankService.getSortedTransactionsByAmount();
        io.println("— Транзакции отсортированы по сумме (по убыванию):");
        printTransactions(sorted);
    }

    private void printAccounts() {
        if (bankService.getAccounts().isEmpty()) {
            io.println("— Список счетов пуст.");
            return;
        }
        io.println("— Все открытые счета:");
        int index = 1;
        for (Account account : bankService.getAccounts()) {
            io.println(index++ + ") " + account.getDescription());
        }
    }

    private void printTransactions(List<Transaction> list) {
        if (list.isEmpty()) {
            io.println("— История транзакций пуста.");
            return;
        }
        io.println("— Журнал транзакций:");
        for (int i = 0; i < list.size(); i++) {
            io.println((i + 1) + ") " + list.get(i).getFormattedInfo());
        }
    }
}
