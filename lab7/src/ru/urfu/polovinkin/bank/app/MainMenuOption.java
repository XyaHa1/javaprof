package ru.urfu.polovinkin.bank.app;

public enum MainMenuOption {
    OPEN_BANK_ACCOUNT(1, "Открыть обычный банковский счёт"),
    OPEN_SAVINGS_ACCOUNT(2, "Открыть сберегательный счёт"),
    OPEN_CREDIT_ACCOUNT(3, "Открыть кредитный счёт"),
    DEPOSIT(4, "Пополнить счёт"),
    WITHDRAW(5, "Снять средства со счёта"),
    APPLY_INTEREST(6, "Начислить проценты (для сберегательного счёта)"),
    LIST_ACCOUNTS(7, "Список открытых счетов"),
    LIST_TRANSACTIONS(8, "История транзакций"),
    SORT_TRANSACTIONS(9, "Отсортировать транзакции по сумме"),
    PROGRAM_INFO(10, "Информация о программе"),
    DEVELOPER_INFO(11, "Информация о разработчике"),
    EXIT(12, "Выход");

    private final int code;
    private final String title;

    MainMenuOption(int code, String title) {
        this.code = code;
        this.title = title;
    }

    public int getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public static MainMenuOption fromCode(int code) {
        for (MainMenuOption option : values()) {
            if (option.code == code) {
                return option;
            }
        }
        throw new IllegalArgumentException("Неизвестный код меню: " + code);
    }
}
