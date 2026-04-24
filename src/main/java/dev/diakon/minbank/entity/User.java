package dev.diakon.minbank.entity;

//Я убрал лист, так как будет тратиться лишняя память, а все счета юзера можно найти через userId в Account
//Да и потом, возни больше с двумя "таблицами" :)

public class User {
    private int id;
    private String login;

    public User(String login) {
        this.login = login;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", login='" + login + '\'' +
                '}';
    }
}
