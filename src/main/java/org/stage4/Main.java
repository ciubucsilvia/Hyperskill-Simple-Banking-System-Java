package org.stage4;


import org.sqlite.SQLiteDataSource;

import java.sql.*;
import java.util.Random;
import java.util.Scanner;

/**
 * Description
 * You have created the foundation of our banking system. Now let's take the opportunity
 * to deposit money into an account, make transfers and close an account if necessary.
 *
 * Now your menu should look like this:
 *
 * 1. Balance
 * 2. Add income
 * 3. Do transfer
 * 4. Close account
 * 5. Log out
 * 0. Exit
 *
 * If the user asks for Balance, you should read the balance of the account from the
 * database and output it into the console.
 *
 * Add income item should allow us to deposit money to the account.
 *
 * Do transfer item should allow transferring money to another account. You should
 * handle the following errors:
 *
 * If the user tries to transfer more money than he/she has, output: Not enough money!
 * If the user tries to transfer money to the same account, output the following message:
 * You can't transfer money to the same account!
 * If the receiver's card number doesn’t pass the Luhn algorithm, you should output:
 * Probably you made a mistake in the card number. Please try again!
 * If the receiver's card number doesn’t exist, you should output:
 * Such a card does not exist.
 * If there is no error, ask the user how much money they want to transfer and make
 * the transaction.
 * If the user chooses the Close an account item, you should delete that account from
 * the database.
 */
public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static BankAccount currentAccount = null;
    private static boolean running = true;

    public static void main(String[] args) {
        // Get database filename from command line arguments
        if (args.length > 1) {
            ConnectDatabaseSqlite.setDBName(args[1]);
        } else {
            ConnectDatabaseSqlite.setDBName("card.s3db");
        }

        // Create table at startup
        BankAccountModel bAModel = new BankAccountModel();
        bAModel.createTableCard();

        while (running) {
            mainMenu();

            String input = SCANNER.nextLine().trim();
            System.out.println();

            try {
                int option = Integer.parseInt(input);

                switch (option) {
                    case 0 -> {
                        running = false;
                        System.out.println("Bye!");
                        ConnectDatabaseSqlite.closeConnection();
                    }
                    case 1 -> createAccount();
                    case 2 -> login();
                    default -> System.out.println("Invalid option!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Print a number.");
            }
            System.out.println();
        }
    }

    private static void mainMenu() {
        System.out.println("1. Create an account");
        System.out.println("2. Log into account");
        System.out.println("0. Exit");
    }

    private static void createAccount() {
        BankAccount bankAccount = new BankAccount();
        bankAccount.generateAccount();

        System.out.println("Your card has been created");
        System.out.println("Your card number:");
        System.out.println(bankAccount.getCardNumber());
        System.out.println("Your card PIN:");
        System.out.println(bankAccount.getCardPin());

        BankAccountModel bAModel = new BankAccountModel();
        bAModel.store(bankAccount);
    }

    private static void login() {
        System.out.println("Enter your card number:");
        String number = SCANNER.nextLine().trim();
        System.out.println("Enter your PIN:");
        String pin = SCANNER.nextLine().trim();
        System.out.println();

        BankAccountModel bAModel = new BankAccountModel();
        BankAccount account = bAModel.select(number, pin);

        if (account != null) {
            currentAccount = account;
            System.out.println("You have successfully logged in!\n");

            boolean userRunning = true;

            while (userRunning) {
                userMenu();
                String input = SCANNER.nextLine().trim();
                System.out.println();

                try {
                    int option = Integer.parseInt(input);

                    switch (option) {
                        case 0 -> {
                            userRunning = false;
                            running = false;
                            System.out.println("Bye!");
                            ConnectDatabaseSqlite.closeConnection();
                        }
                        case 1 -> getBalance();
                        case 2 -> addIncome();
                        case 3 -> doTransfer();
                        case 4 -> {
                            closeAccount();
                            userRunning = false;
                        }
                        case 5 -> {
                            logout();
                            userRunning = false;
                        }
                        default -> System.out.println("Invalid option!");
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Print a number");
                }
            }
        } else {
            System.out.println("Wrong card number or PIN!");
        }
    }

    private static void userMenu() {
        System.out.println("1. Balance");
        System.out.println("2. Add income");
        System.out.println("3. Do transfer");
        System.out.println("4. Close account");
        System.out.println("5. Log out");
        System.out.println("0. Exit");
    }

    private static void getBalance() {
        if (currentAccount != null) {
            System.out.println("Balance: " + currentAccount.getBalance());
            System.out.println();
        }
    }

    private static void addIncome() {
        System.out.println("Enter income:");
        String input = SCANNER.nextLine().trim();

        try {
            int income = Integer.parseInt(input);
            currentAccount.setBalance(currentAccount.getBalance() + income);

            BankAccountModel bAModel = new BankAccountModel();
            bAModel.addIncome(currentAccount);

            System.out.println("Income was added!\n");

        } catch (Exception e) {
            System.out.println("Income is integer");
        }
    }

    private static void doTransfer() {
        BankAccountModel bAModel = new BankAccountModel();

        System.out.println("Transfer");
        System.out.println("Enter card number:");
        String input = SCANNER.nextLine().trim();

        if(currentAccount.getCardNumber().equals(input)) {
            System.out.println("You can't transfer money to the same account!");
            System.out.println();
            return;
        }

        if(!currentAccount.isValidLuhn(input)) {
            System.out.println("Probably you made a mistake in the card number. " +
                    "Please try again!");
            System.out.println();
            return;
        }

        if(bAModel.getReceiverCardNumber(input) == null) {
            System.out.println("Such a card does not exist.");
            System.out.println();
            return;
        }

        System.out.println("Enter how much money you want to transfer:");
        String money = SCANNER.nextLine().trim();

        try {
            int transfer = Integer.parseInt(money);

            if(transfer > currentAccount.getBalance()) {
                System.out.println("Not enough money!");
                System.out.println();
                return;
            }

            bAModel.makeTransfer(currentAccount, input, transfer);
            System.out.println("Success!");
            System.out.println();

        } catch (Exception e) {
            System.out.println("Enter a number.");
        }
    }

    private static void closeAccount() {
        BankAccountModel bAModel = new BankAccountModel();
        bAModel.remove(currentAccount);
        currentAccount = null;
        System.out.println("The account has been closed!\n");
    }

    private static void logout() {
        System.out.println("You have successfully logged out!\n");
        currentAccount = null;
    }
}

class BankAccount {
    private int id;
    private String cardNumber;
    private String cardPin;
    private int balance;

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getCardPin() {
        return cardPin;
    }

    public void setCardPin(String cardPin) {
        this.cardPin = cardPin;
    }

    public int getBalance() {
        return this.balance;
    }

    public void setBalance(int balance) {
        this.balance = balance;
    }

    public void generateAccount() {
        setCardNumber(generateCardNumber());
        setCardPin(generateCardPin());
        setBalance(0);
    }

    public static String generateCardNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();

        String bin = "400000";
        sb.append(bin);

        for (int i = 0; i < 9; i++) {
            sb.append(random.nextInt(10));
        }

        String checksum = calculateLuhnChecksum(sb.toString());
        sb.append(checksum);

        return sb.toString();
    }

    private static String generateCardPin() {
        StringBuilder sb = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < 4; i++) {
            sb.append(random.nextInt(10));
        }

        return sb.toString();
    }

    private static String calculateLuhnChecksum(String digits) {
        int sum = 0;

        for (int i = 0; i < digits.length(); i++) {
            int digit = digits.charAt(i) - '0';

            if (i % 2 == 0) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
        }

        int checksum = (10 - (sum % 10)) % 10;
        return String.valueOf(checksum);
    }

    public boolean isValidLuhn(String cardNumber) {
        int sum = 0;

        for (int i = 0; i < cardNumber.length(); i++) {
            int digit = Integer.parseInt(String.valueOf(cardNumber.charAt(i)));

            // Double every second digit (starting from first)
            if (i % 2 == 0) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
        }

        return sum % 10 == 0;
    }
}

class BankAccountModel {
    public void createTableCard() {
        String sql = "CREATE TABLE IF NOT EXISTS card(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "number TEXT," +
                "pin TEXT," +
                "balance INTEGER DEFAULT 0)";

        try (Connection connection = ConnectDatabaseSqlite.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(sql);

        } catch (SQLException e) {
            System.out.println("Error creating table: " + e.getMessage());
        }
    }

    public void store(BankAccount bankAccount) {
        String sql = "INSERT INTO card (number, pin, balance) VALUES (?, ?, ?)";

        try (Connection connection = ConnectDatabaseSqlite.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, bankAccount.getCardNumber());
            preparedStatement.setString(2, bankAccount.getCardPin());
            preparedStatement.setInt(3, bankAccount.getBalance());

            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public BankAccount select(String number, String pin) {
        String sql = "SELECT * FROM card WHERE number = ? AND pin = ?";

        try (Connection connection = ConnectDatabaseSqlite.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, number);
            preparedStatement.setString(2, pin);

            ResultSet result = preparedStatement.executeQuery();

            if (result.next()) {
                BankAccount bankAccount = new BankAccount();
                bankAccount.setId(result.getInt("id"));
                bankAccount.setCardNumber(result.getString("number"));
                bankAccount.setCardPin(result.getString("pin"));
                bankAccount.setBalance(result.getInt("balance"));
                return bankAccount;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void addIncome(BankAccount account) {
        String sql = "UPDATE card SET balance = ? " +
                "WHERE number = ?";

        try(Connection connection = ConnectDatabaseSqlite.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            //set the parameters
            preparedStatement.setInt(1, account.getBalance());
            preparedStatement.setString(2, account.getCardNumber());

            //update
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public BankAccount getReceiverCardNumber(String number) {
        String sql = "SELECT * FROM card WHERE number = ?";

        try(Connection connection = ConnectDatabaseSqlite.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

//            set parameters
            preparedStatement.setString(1, number);

            ResultSet result = preparedStatement.executeQuery();

            BankAccount account = new BankAccount();

            if(result.next()) {
                account.setId(result.getInt("id"));
                account.setCardNumber(number);
                account.setCardPin(result.getString("pin"));
                account.setBalance(result.getInt("balance"));

                return account;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public void makeTransfer(BankAccount currentAccount, String receiverCardNumber, int transfer) {
        currentAccount.setBalance(currentAccount.getBalance() - transfer);
        addIncome(currentAccount);

        BankAccount receiverAccount = getReceiverCardNumber(receiverCardNumber);
        receiverAccount.setBalance(receiverAccount.getBalance() + transfer);
        addIncome(receiverAccount);
    }

    public void remove(BankAccount account) {
        String sql = "DELETE FROM card WHERE number = ?";

        try(Connection connection = ConnectDatabaseSqlite.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, account.getCardNumber());
            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

class ConnectDatabaseSqlite {
    private static String DBName;
    private static Connection connection = null;

    public static void setDBName(String name) {
        DBName = name;
    }

    public static Connection getConnection() throws SQLException {
        if(connection == null || connection.isClosed()) {
            String url = "jdbc:sqlite:" + DBName;
            SQLiteDataSource dataSource = new SQLiteDataSource();
            dataSource.setUrl(url);
            connection = dataSource.getConnection();
        }

        return connection;
    }

    public static void closeConnection() {
        try {
            if(connection != null || !connection.isClosed()) {
                connection.close();
            }
        }catch (SQLException e) {
            e.printStackTrace();
        }
    }
}