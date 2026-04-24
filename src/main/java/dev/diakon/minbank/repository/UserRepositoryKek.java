package dev.diakon.minbank.repository;

import dev.diakon.minbank.entity.User;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class UserRepositoryKek {

    private final List<User> users;
    private final AtomicInteger idGenerator = new AtomicInteger(0);

    public UserRepositoryKek() {
        this.users = new ArrayList<>();
    }

    synchronized
    public List<User> findAll() {
        return List.copyOf(this.users);
    }

    synchronized
    public int addUser(User user) {
        int newId =  idGenerator.getAndIncrement();
        user.setId(newId);
        this.users.add(user);
        return newId;
    }
}
