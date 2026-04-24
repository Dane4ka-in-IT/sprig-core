package dev.diakon.minbank.service;

import dev.diakon.minbank.config.AccountProperties;
import dev.diakon.minbank.entity.Account;
import dev.diakon.minbank.entity.User;
import dev.diakon.minbank.repository.AccountRepositoryKek;
import dev.diakon.minbank.repository.UserRepositoryKek;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepositoryKek userRepositoryKek;
    private final AccountRepositoryKek accountRepositoryKek;
    private final AccountProperties accountProperties;

    public UserService(UserRepositoryKek userRepositoryKek,
                       AccountRepositoryKek accountRepositoryKek,
                       AccountProperties accountProperties) {

        this.userRepositoryKek = userRepositoryKek;
        this.accountRepositoryKek = accountRepositoryKek;
        this.accountProperties = accountProperties;

    }

    public int createUser(String email){
        if (userRepositoryKek.findAll().stream().anyMatch(u -> u.getLogin().equals(email))) {
            throw new RuntimeException("User with this login already exists");
        }

        User user = new User(email);
        int userId = userRepositoryKek.addUser(user);

        Account account = new Account();
        account.setUserId(userId);
        account.setMoneyAmount(accountProperties.getAmount());
        accountRepositoryKek.saveAccount(account);

        return userId;
    }

    public List<User> getUsers() {
        return userRepositoryKek.findAll();
    }
}
