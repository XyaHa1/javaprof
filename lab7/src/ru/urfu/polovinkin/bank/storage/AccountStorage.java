package ru.urfu.polovinkin.bank.storage;

import ru.urfu.polovinkin.bank.model.Account;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class AccountStorage implements Iterable<Account> {
    private final Account[] accounts;
    private int size = 0;

    public AccountStorage(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Вместимость хранилища должна быть больше нуля");
        }
        this.accounts = new Account[capacity];
    }

    public boolean add(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Нельзя добавить пустой счёт (null)");
        }
        if (size >= accounts.length) {
            return false;
        }
        accounts[size++] = account;
        return true;
    }

    public Account get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Неверный индекс: " + index);
        }
        return accounts[index];
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return accounts.length;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Iterator<Account> iterator() {
        return new Iterator<>() {
            private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return currentIndex < size;
            }

            @Override
            public Account next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return accounts[currentIndex++];
            }
        };
    }
}
