package dev.diakon.minbank.service;

import dev.diakon.minbank.config.AccountProperties;
import dev.diakon.minbank.entity.Account;
import dev.diakon.minbank.exception.AccountNotFoundException;
import dev.diakon.minbank.exception.BankOperationException;
import dev.diakon.minbank.repository.AccountRepositoryKek;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepositoryKek accountRepositoryKek;
    private final AccountProperties accountProperties;

    public AccountService(
                       AccountRepositoryKek accountRepositoryKek,
                       AccountProperties accountProperties) {

        this.accountRepositoryKek = accountRepositoryKek;
        this.accountProperties = accountProperties;

    }

    public List<Account> getUserAccounts(int id){
        return accountRepositoryKek.getAccountsByUserId(id);
    }

    public int createAccount(int userId){
        Account account = new Account();
        account.setUserId(userId);
        account.setMoneyAmount(accountProperties.getAmount());
        return accountRepositoryKek.saveAccount(account);
    }

    public void deposit(int accountId, BigDecimal amount) {
        Account account = accountRepositoryKek.getAccountById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account " + accountId + " not found"));
        synchronized (account) {
            account.setMoneyAmount(account.getMoneyAmount().add(amount));
        }
    }

    public void closeAccount(int accountId) {
        Account accountToClose = accountRepositoryKek.getAccountById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account " + accountId + " not found"));

        List<Account> userAccounts = accountRepositoryKek.getAccountsByUserId(accountToClose.getUserId());

        if (userAccounts.size() <= 1) {
            throw new BankOperationException("Cannot close the only account of the user");
        }

        Account targetAccount = userAccounts.stream()
                .filter(acc -> acc.getId() != accountId)
                .findFirst()
                .orElseThrow(() -> new BankOperationException("Target account for funds transfer not found"));

        Account firstLock = accountToClose.getId() < targetAccount.getId() ? accountToClose : targetAccount;
        Account secondLock = accountToClose.getId() < targetAccount.getId() ? targetAccount : accountToClose;

        synchronized (firstLock) {
            synchronized (secondLock) {
                BigDecimal remainingBalance = accountToClose.getMoneyAmount();
                targetAccount.setMoneyAmount(targetAccount.getMoneyAmount().add(remainingBalance));
                accountToClose.setMoneyAmount(BigDecimal.ZERO);
                accountRepositoryKek.deleteAccount(accountId);
            }
        }
    }

    public void withdraw(int accountId, BigDecimal amount) {
        Account account = accountRepositoryKek.getAccountById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account " + accountId + " not found"));

        synchronized (account) {
            valid(account, amount);
            BigDecimal newBalance = account.getMoneyAmount().subtract(amount);
            account.setMoneyAmount(newBalance);
        }
    }

    public void transfer(int fromId, int toId, BigDecimal amount) {
        if (fromId == toId) {
            throw new BankOperationException("Cannot transfer to the same account");
        }

        Account from = accountRepositoryKek.getAccountById(fromId)
                .orElseThrow(() -> new AccountNotFoundException("Sender account not found"));
        Account to = accountRepositoryKek.getAccountById(toId)
                .orElseThrow(() -> new AccountNotFoundException("Receiver account not found"));

        Account firstLock = from.getId() < to.getId() ? from : to;
        Account secondLock = from.getId() < to.getId() ? to : from;

        synchronized (firstLock) {
            synchronized (secondLock) {
                valid(from, amount);
                BigDecimal amountToTransfer = amount;

                if (from.getUserId() != to.getUserId()) {
                    BigDecimal commissionAmount = amount.multiply(accountProperties.getTransferCommission());
                    amountToTransfer = amount.subtract(commissionAmount);
                }

                from.setMoneyAmount(from.getMoneyAmount().subtract(amount));
                to.setMoneyAmount(to.getMoneyAmount().add(amountToTransfer));
            }
        }
    }

    private static void valid(Account account, BigDecimal amount){
        if (account.getMoneyAmount().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds on balance");
        }
    }
}
