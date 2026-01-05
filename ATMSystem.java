import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

class User {
    private static final int MAX_ATTEMPTS = 3;
    private static final int HISTORY_LIMIT = 5;

    private String username;
    private String pin;
    private float balance;

    private String[] transactionHistory = new String[HISTORY_LIMIT];
    private int historyIndex = 0;

    private int loginAttempts = 0;
    private boolean accountLocked = false;

    public User(String username, String pin, float balance) {
        this.username = username;
        this.pin = pin;
        this.balance = balance;
    }

    public String getUsername() {
        return username;
    }

    public boolean validatePin(String inputPin) {
        return pin.equals(inputPin);
    }

    public boolean isAccountLocked() {
        return accountLocked;
    }

    public void recordFailedAttempt() {
        loginAttempts++;
        if (loginAttempts >= MAX_ATTEMPTS) {
            accountLocked = true;
        }
    }

    public void resetLoginAttempts() {
        loginAttempts = 0;
        accountLocked = false;
    }

    public synchronized void deposit(float amount) {
        if (amount <= 0) {
            System.out.println("Invalid deposit amount.");
            return;
        }
        balance += amount;
        addTransaction("Deposited: " + amount);
        System.out.println("Deposit successful. Balance: " + balance);
    }

    public synchronized void withdraw(float amount) {
        if (amount <= 0) {
            System.out.println("Invalid withdrawal amount.");
            return;
        }
        if (balance >= amount) {
            balance -= amount;
            addTransaction("Withdrawn: " + amount);
            System.out.println("Withdrawal successful. Balance: " + balance);
        } else {
            System.out.println("Insufficient balance.");
        }
    }

    public synchronized void checkBalance() {
        System.out.println("Current Balance: " + balance);
    }

    public synchronized void changePin(BufferedReader reader) throws IOException {
        System.out.print("Enter old PIN: ");
        String oldPin = reader.readLine();

        if (!validatePin(oldPin)) {
            System.out.println("Incorrect old PIN.");
            return;
        }

        System.out.print("Enter new PIN: ");
        String newPin = reader.readLine();

        if (newPin == null || newPin.isEmpty()) {
            System.out.println("PIN cannot be empty.");
            return;
        }

        pin = newPin;
        resetLoginAttempts();
        System.out.println("PIN changed successfully.");
    }

    public synchronized void showMiniStatement() {
        System.out.println("\n--- Mini Statement ---");
        for (int i = 0; i < HISTORY_LIMIT; i++) {
            if (transactionHistory[i] != null) {
                System.out.println(transactionHistory[i]);
            }
        }
    }

    private void addTransaction(String transaction) {
        transactionHistory[historyIndex % HISTORY_LIMIT] = transaction;
        historyIndex++;
    }
}


class ATM implements Runnable {
    private User user;
    private BufferedReader reader;

    public ATM(User user, BufferedReader reader) {
        this.user = user;
        this.reader = reader;
    }

    @Override
    public void run() {
        try {
            showMenu();
        } catch (IOException e) {
            System.out.println("ATM session error.");
        }
    }

    private void showMenu() throws IOException {
        while (true) {
            System.out.println("\n--- ATM MENU ---");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Balance Inquiry");
            System.out.println("4. Mini Statement");
            System.out.println("5. Change PIN");
            System.out.println("6. Logout");
            System.out.print("Choice: ");

            int choice;
            try {
                choice = Integer.parseInt(reader.readLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter amount: ");
                    user.deposit(Float.parseFloat(reader.readLine()));
                    break;
                case 2:
                    System.out.print("Enter amount: ");
                    user.withdraw(Float.parseFloat(reader.readLine()));
                    break;
                case 3:
                    user.checkBalance();
                    break;
                case 4:
                    user.showMiniStatement();
                    break;
                case 5:
                    user.changePin(reader);
                    break;
                case 6:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}

public class ATMSystem {
    private static User[] users = {
        new User("user1", "1234", 10000),
        new User("user2", "5678", 3000)
    };

    public static void main(String[] args) {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("=== Welcome to ATM System ===");

        try {
            while (true) {
                System.out.print("\nEnter username (or 'exit'): ");
                String username = reader.readLine();

                if ("exit".equalsIgnoreCase(username)) {
                    System.out.println("Thank you for using ATM.");
                    break;
                }

                User user = findUser(username);

                if (user == null) {
                    System.out.println("User not found.");
                    continue;
                }

                if (user.isAccountLocked()) {
                    System.out.println("Account locked due to multiple failed attempts.");
                    continue;
                }

                System.out.print("Enter PIN: ");
                String pin = reader.readLine();

                if (user.validatePin(pin)) {
                    user.resetLoginAttempts();
                    Thread session = new Thread(new ATM(user, reader));
                    session.start();
                    session.join();
                } else {
                    user.recordFailedAttempt();
                    System.out.println("Incorrect PIN.");
                }
            }
        } catch (Exception e) {
            System.out.println("System error occurred.");
        }
    }

    private static User findUser(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
}
