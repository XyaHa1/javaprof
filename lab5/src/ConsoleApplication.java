import java.math.BigDecimal;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleApplication {
    private static final Scanner scanner = new Scanner(System.in).useLocale(Locale.US);

    private static final byte MIN_OPTION = 1;
    private static final byte MAX_OPTION = 10;

    private static final AccountStorage storage = new AccountStorage(20);

    public static void main(String[] args) {
        menu();
    }

    private static void menu() {
        while (true) {
            System.out.println(
                    """
                    \n>>> Меню
                    1. Информация о программе
                    2. Информация о разработчике
                    3. Список открытых счетов (История)
                    4. Выход
                    5. Открыть обычный банковский счёт
                    6. Открыть сберегательный счёт
                    7. Открыть кредитный счёт
                    8. Пополнить счёт
                    9. Снять средства со счёта
                    10. Начислить проценты (для сберегательного счёта)
                    """
            );

            int choice = getOption();

            switch (choice) {
                case 1 -> System.out.println("— Программа для управления банковскими счетами.");
                case 2 -> System.out.println("— Разработчик: Половинкин Артём, РИ-250931");
                case 3 -> printHistory();
                case 4 -> {
                    scanner.close();
                    System.out.println("— Спасибо за использование программы! Автор: Половинкин Артём.");
                    System.exit(0);
                }
                case 5 -> createBankAccount();
                case 6 -> createSavingsAccount();
                case 7 -> createCreditAccount();
                case 8 -> depositToAccount();
                case 9 -> withdrawFromAccount();
                case 10 -> applyInterestToAccount();
            }
        }
    }

    private static int getOption() {
        int choice = 0;
        while (choice < MIN_OPTION || choice > MAX_OPTION) {
            System.out.printf("> Выберите пункт меню (%d-%d): ", MIN_OPTION, MAX_OPTION);
            if (scanner.hasNextLine()) {
                try {
                    choice = Integer.parseInt(scanner.nextLine().trim());
                    if (choice < MIN_OPTION || choice > MAX_OPTION) {
                        System.out.println("— Неверный пункт меню!");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("— Некорректный ввод! Введите только число.");
                }
            }
        }
        return choice;
    }

    private static void createBankAccount() {
        System.out.println("— Открытие обычного банковского счёта.");
        int number = getInt("номер счёта");
        if (number == 0) return;

        String owner = getString("ФИО владельца");
        if (owner == null) return;

        BigDecimal balance = getBigDecimal("начальный баланс");
        if (balance == null) return;

        try {
            Account account = new BankAccount(number, owner, balance);
            saveAccount(account);
            System.out.println("— Создан: " + account.getDescription());
        } catch (IllegalArgumentException e) {
            System.out.println("— Ошибка: " + e.getMessage());
        }
    }

    private static void createSavingsAccount() {
        System.out.println("— Открытие сберегательного счёта.");
        int number = getInt("номер счёта");
        if (number == 0) return;

        String owner = getString("ФИО владельца");
        if (owner == null) return;

        BigDecimal balance = getBigDecimal("начальный баланс");
        if (balance == null) return;

        BigDecimal interestRate = getBigDecimal("процентную ставку (%)");
        if (interestRate == null) return;

        try {
            Account account = new SavingsAccount(number, owner, balance, interestRate);
            saveAccount(account);
            System.out.println("— Создан: " + account.getDescription());
        } catch (IllegalArgumentException e) {
            System.out.println("— Ошибка: " + e.getMessage());
        }
    }

    private static void createCreditAccount() {
        System.out.println("— Открытие кредитного счёта.");
        int number = getInt("номер счёта");
        if (number == 0) return;

        String owner = getString("ФИО владельца");
        if (owner == null) return;

        BigDecimal balance = getBigDecimal("начальный баланс");
        if (balance == null) return;

        BigDecimal creditLimit = getBigDecimal("кредитный лимит");
        if (creditLimit == null) return;

        try {
            Account account = new CreditAccount(number, owner, balance, creditLimit);
            saveAccount(account);
            System.out.println("— Создан: " + account.getDescription());
        } catch (IllegalArgumentException e) {
            System.out.println("— Ошибка: " + e.getMessage());
        }
    }

    private static void depositToAccount() {
        Account account = selectAccount();
        if (account == null) return;

        BigDecimal amount = getBigDecimal("сумму пополнения");
        if (amount == null) return;

        try {
            account.deposit(amount);
            System.out.println("— Счёт пополнен. Новый баланс: " + account.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("— Ошибка: " + e.getMessage());
        }
    }

    private static void withdrawFromAccount() {
        Account account = selectAccount();
        if (account == null) return;

        BigDecimal amount = getBigDecimal("сумму снятия");
        if (amount == null) return;

        try {
            account.withdraw(amount);
            System.out.println("— Средства сняты. Новый баланс: " + account.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("— Ошибка: " + e.getMessage());
        }
    }

    private static void applyInterestToAccount() {
        Account account = selectAccount();
        if (account == null) return;

        if (account instanceof SavingsAccount savingsAccount) {
            savingsAccount.applyInterest();
            System.out.println("— Проценты начислены. Новый баланс: " + savingsAccount.getBalance());
        } else {
            System.out.println("— Ошибка: начисление процентов доступно только для сберегательного счёта.");
        }
    }

    private static Account selectAccount() {
        if (storage.isEmpty()) {
            System.out.println("— Список счетов пуст. Сначала откройте счёт.");
            return null;
        }
        printHistory();
        while (true) {
            System.out.print("> Введите порядковый номер счёта из списка (1-" + storage.size() + ") или 0 для отмены: ");
            if (scanner.hasNextLine()) {
                try {
                    int index = Integer.parseInt(scanner.nextLine().trim());
                    if (index == 0) return null;
                    if (index >= 1 && index <= storage.size()) {
                        return storage.get(index - 1);
                    }
                    System.out.println("— Неверный порядковый номер!");
                } catch (NumberFormatException e) {
                    System.out.println("— Некорректный ввод! Введите только число.");
                }
            }
        }
    }

    private static void saveAccount(Account account) {
        if (!storage.add(account)) {
            System.out.println("— Внимание: хранилище заполнено (максимум " + storage.capacity() + " счетов), счёт не сохранён в историю.");
        }
    }

    private static int getInt(String fieldName) {
        int number = -1;
        while (number < 0) {
            System.out.print("> Введите " + fieldName + " (положительное целое число) или 0 для отмены: ");
            if (scanner.hasNextLine()) {
                try {
                    number = Integer.parseInt(scanner.nextLine().trim());
                    if (number < 0) {
                        System.out.println("— Число не может быть отрицательным!");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("— Некорректный ввод! Введите только целое число.");
                }
            }
        }
        return number;
    }

    private static BigDecimal getBigDecimal(String fieldName) {
        while (true) {
            System.out.print("> Введите " + fieldName + " (неотрицательное число) или 0 для отмены: ");
            if (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                try {
                    BigDecimal value = new BigDecimal(input);
                    if (value.compareTo(BigDecimal.ZERO) == 0) {
                        return null;
                    }
                    if (value.compareTo(BigDecimal.ZERO) < 0) {
                        System.out.println("— Значение не может быть отрицательным!");
                        continue;
                    }
                    return value;
                } catch (NumberFormatException e) {
                    System.out.println("— Некорректный ввод! Введите число (например, 1000 или 50.5).");
                }
            }
        }
    }

    private static String getString(String fieldName) {
        while (true) {
            System.out.print("> Введите " + fieldName + " или 0 для отмены: ");
            if (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (input.equals("0")) {
                    return null;
                }
                if (input.isEmpty()) {
                    System.out.println("— Поле не может быть пустым!");
                    continue;
                }
                return input;
            }
        }
    }

    private static void printHistory() {
        if (storage.isEmpty()) {
            System.out.println("— Список счетов пуст.");
            return;
        }
        System.out.println("— Все открытые счета (Обход коллекции через for-each):");
        int index = 1;
        for (Account account : storage) {
            System.out.printf("%d) %s\n", index++, account.getDescription());
        }
    }
}