package ru.urfu.polovinkin.bank.app;

import ru.urfu.polovinkin.bank.io.*;
import ru.urfu.polovinkin.bank.service.BankService;

public class Main {
    public static void main(String[] args) {
        try (UserIO io = new ConsoleIO()) {
            BankService bankService = new BankService(20);
            ConsoleApplication app = new ConsoleApplication(io, bankService);
            app.run();
        }
    }
}
