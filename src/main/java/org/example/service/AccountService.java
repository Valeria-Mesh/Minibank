package org.example.service;

import org.example.model.Account;
import org.example.model.User;
import org.example.properties.AccountProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class AccountService {

    private Map<Integer, Account> accountMap;
    private int idCounter;

    private final AccountProperties accountProperties;
    private final UserService userService;

    public AccountService(
            AccountProperties accountProperties,
            UserService userService
    ) {
        accountMap = new HashMap<>();
        idCounter = 1;

        this.accountProperties = accountProperties;
        this.userService = userService;
    }

    public Optional<Account> findAccountById(int id) {

        return Optional.ofNullable(accountMap.get(id));
    }

    public Account createAccount(int userId) {
        User user = userService.findUserById(userId)
                .orElseThrow(() -> new IllegalArgumentException("No user with id %s".formatted(userId)));

        Account account = new Account(
                idCounter++,
                userId,
                accountProperties.getDefaultAmount()
        );
        accountMap.put(account.getId(), account);
        user.getAccountList().add(account);

        return account;
    }

    public void deposit(int id, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Account account = findAccountById(id)
                .orElseThrow(() -> new IllegalArgumentException("No account with id %s".formatted(id)));

        account.setMoneyAmount(account.getMoneyAmount() + amount);
    }

    public void withdraw(int id, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Account account = findAccountById(id)
                .orElseThrow(() -> new IllegalArgumentException("No account with id %s".formatted(id)));

        if (account.getMoneyAmount() < amount) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        account.setMoneyAmount(account.getMoneyAmount() - amount);
    }

    public void transfer(int senderId, int recipientId, double amount) {
        if (amount <= 0) {
            throw new RuntimeException("Amount must be positive");
        }

        Account senderAccount = findAccountById(senderId)
                .orElseThrow(() -> new IllegalArgumentException("No account with id %s".formatted(senderId)));;
        Account recipientAccount = findAccountById(recipientId)
                .orElseThrow(() -> new IllegalArgumentException("No account with id %s".formatted(recipientId)));;

        if (senderAccount.getMoneyAmount() < amount) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        senderAccount.setMoneyAmount(senderAccount.getMoneyAmount() - amount);
        double totalAmount = senderAccount.getUserId() != recipientAccount.getUserId()
                ? amount - (amount * accountProperties.getTransferCommission())
                : amount;
        recipientAccount.setMoneyAmount(recipientAccount.getMoneyAmount() + totalAmount);
    }

    public void closeAccount(int id) {
        Account accountToRemove = findAccountById(id)
                .orElseThrow(() -> new IllegalArgumentException("No account with id %s".formatted(id)));
        User user = userService.findUserById(accountToRemove.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("No user"));
        List<Account> accountList = user.getAccountList();
        if (accountList.size() <= 1) {
            throw new IllegalArgumentException("Cannot close the only one account");
        }
        accountMap.remove(id);
        accountList.remove(accountToRemove);
        Account accountToDeposit = accountList.stream()
                .filter(account -> account.getId() != id)
                .findFirst()
                .orElseThrow();
        accountToDeposit.setMoneyAmount(accountToDeposit.getMoneyAmount() + accountToRemove.getMoneyAmount());
    }
}
