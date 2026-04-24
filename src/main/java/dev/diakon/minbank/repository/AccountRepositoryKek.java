package dev.diakon.minbank.repository;

import dev.diakon.minbank.entity.Account;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class AccountRepositoryKek {
    private final List<Account> accounts;
    private final AtomicInteger idGenerator = new AtomicInteger(0);

    public AccountRepositoryKek() {
        this.accounts = new ArrayList<>();
    }

    synchronized
    public List<Account> getAccountsByUserId(long userId) {
        return this.accounts.stream()
                .filter(acc -> acc.getUserId() == userId)
                .toList();
    }

    synchronized
    public Optional<Account> getAccountById(int accountId) {
        return this.accounts.stream()
                .filter(acc -> acc.getId() == accountId)
                .findFirst();
    }

    synchronized
    public int saveAccount(Account account) {
        int newId = idGenerator.getAndIncrement();
        account.setId(newId);
        this.accounts.add(account);
        return newId;
    }

    synchronized
    public void deleteAccount(int accountId) {
        this.accounts.removeIf(acc -> acc.getId() == accountId);
    }
}
