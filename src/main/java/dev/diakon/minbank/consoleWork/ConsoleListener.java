package dev.diakon.minbank.consoleWork;

import dev.diakon.minbank.service.AccountService;
import dev.diakon.minbank.service.UserService;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;

@Component
public class ConsoleListener {

    private final BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    private final UserService userService;
    private final AccountService accountService;

    public ConsoleListener(UserService userService, AccountService accountService) {
        this.userService = userService;
        this.accountService = accountService;
    }

    public void run() {
        System.out.println("MiniBank started. Type EXIT to stop.");
        boolean isRunning = true;

        while (isRunning) {
            try {
                System.out.print("\nEnter command: ");
                String command = br.readLine();

                if (command == null) {
                    System.out.println("Bye-Bye!");
                    isRunning = false;
                    continue;
                }

                switch (command.toUpperCase()) {
                    case "USER_CREATE" -> methodUserCreate();
                    case "SHOW_ALL_USERS" -> methodShowAllUsers();
                    case "ACCOUNT_CREATE" -> methodAccountCreate();
                    case "ACCOUNT_DEPOSIT" -> methodAccountDeposit();
                    case "ACCOUNT_WITHDRAW" -> methodAccountWithdraw();
                    case "ACCOUNT_TRANSFER" -> methodAccountTransfer();
                    case "ACCOUNT_CLOSE" -> methodAccountClose();
                    case "EXIT" -> {
                        System.out.println("Bye-Bye!");
                        isRunning = false;
                    }
                    default -> System.out.println("Unknown command");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void methodUserCreate() throws IOException {
        System.out.println("Enter login:");
        String login = br.readLine();
        int idUser = userService.createUser(login);
        System.out.println("User created successfully, your id is " + idUser);
    }

    private void methodShowAllUsers() {
        userService.getUsers().forEach(user -> {
            System.out.println(user);
            accountService.getUserAccounts(user.getId()).forEach(System.out::println);
        });
    }

    private void methodAccountCreate() throws IOException {
        int userId = readInteger("Enter user ID:");
        int accId = accountService.createAccount(userId);
        System.out.println("Account created successfully, your acc id is " + accId);
    }

    private void methodAccountDeposit() throws IOException {
        int accountId = readInteger("Enter account ID:");
        BigDecimal amount = readBigDecimal();
        accountService.deposit(accountId, amount);
        System.out.println("Deposit successful");
    }

    private void methodAccountWithdraw() throws IOException {
        int accountId = readInteger("Enter account ID:");
        BigDecimal amount = readBigDecimal();
        accountService.withdraw(accountId, amount);
        System.out.println("Withdraw successful");
    }

    private void methodAccountTransfer() throws IOException {
        int fromId = readInteger("Enter source account ID:");
        int toId = readInteger("Enter target account ID:");
        BigDecimal amount = readBigDecimal();
        accountService.transfer(fromId, toId, amount);
        System.out.println("Transfer successful");
    }

    private void methodAccountClose() throws IOException {
        int accountId = readInteger("Enter account ID to close:");
        accountService.closeAccount(accountId);
        System.out.println("Account closed successfully");
    }

    private int readInteger(String message) throws IOException {
        while (true) {
            try {
                System.out.println(message);
                return Integer.parseInt(br.readLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a number.");
            }
        }
    }

    private BigDecimal readBigDecimal(){
        while (true) {
            try {
                System.out.println("Enter amount:");
                return new BigDecimal(br.readLine());
            } catch (Exception e) {
                System.out.println("Invalid input. Enter a decimal value.");
            }
        }
    }
}