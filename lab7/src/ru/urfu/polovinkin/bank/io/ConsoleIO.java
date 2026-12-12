package ru.urfu.polovinkin.bank.io;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleIO implements UserIO {
    private final Scanner scanner;

    public ConsoleIO() {
        this.scanner = new Scanner(System.in).useLocale(Locale.US);
    }

    @Override
    public void print(String message) {
        System.out.print(message);
    }

    @Override
    public void println(String message) {
        System.out.println(message);
    }

    @Override
    public int readMenuOption(int min, int max) {
        int choice = 0;
        while (choice < min || choice > max) {
            print("> Выберите пункт меню (" + min + "-" + max + "): ");
            if (scanner.hasNextLine()) {
                try {
                    choice = Integer.parseInt(scanner.nextLine().trim());
                    if (choice < min || choice > max) {
                        println("— Неверный пункт меню!");
                    }
                } catch (NumberFormatException e) {
                    println("— Некорректный ввод! Введите только число.");
                }
            }
        }
        return choice;
    }

    @Override
    public int readInt(String fieldName) {
        int number = -1;
        while (number < 0) {
            print("> Введите " + fieldName + " (положительное целое число) или 0 для отмены: ");
            if (scanner.hasNextLine()) {
                try {
                    number = Integer.parseInt(scanner.nextLine().trim());
                    if (number < 0) {
                        println("— Число не может быть отрицательным!");
                    }
                } catch (NumberFormatException e) {
                    println("— Некорректный ввод! Введите только целое число.");
                }
            }
        }
        return number;
    }

    @Override
    public BigDecimal readBigDecimal(String fieldName) {
        while (true) {
            print("> Введите " + fieldName + " (неотрицательное число) или 0 для отмены: ");
            if (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                try {
                    BigDecimal value = new BigDecimal(input);
                    if (value.compareTo(BigDecimal.ZERO) == 0) {
                        return null;
                    }
                    if (value.compareTo(BigDecimal.ZERO) < 0) {
                        println("— Значение не может быть отрицательным!");
                        continue;
                    }
                    return value;
                } catch (NumberFormatException e) {
                    println("— Некорректный ввод! Введите число (например, 1000 или 50.5).");
                }
            }
        }
    }

    @Override
    public String readString(String fieldName) {
        while (true) {
            print("> Введите " + fieldName + " или 0 для отмены: ");
            if (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (input.equals("0")) {
                    return null;
                }
                if (input.isEmpty()) {
                    println("— Поле не может быть пустым!");
                    continue;
                }
                return input;
            }
        }
    }

    @Override
    public void close() {
        scanner.close();
    }
}
