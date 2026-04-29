package org.stage2;


import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

/**
 * Objectives
 * You should allow customers to create a new account in our banking system.
 *
 * Once the program starts you should print the menu:
 *
 * 1. Create an account
 * 2. Log into the account
 * 0. Exit
 *
 * If the customer chooses ‘Create an account’, you should generate a new card number
 * that satisfies all the conditions described above. Then you should generate a PIN code
 * that belongs to the generated card number. A PIN is a
 * sequence of 4 digits; it should be generated in the range from 0000 to 9999.
 *
 * If the customer chooses ‘Log into account’, you should ask to enter card information.
 *
 * After the information has been entered correctly, you should allow the user to check
 * the account balance; after creating the account, the balance should be 0. It should
 * also be possible to log out of the account and exit the program.
 */
public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Map<String, String> accounts = new HashMap();
    private static BankAccount currentAccount = new BankAccount();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            mainMenu();

            String input = SCANNER.nextLine().trim();

            try{
                int option = Integer.valueOf(input);

                switch (option) {
                    case 0 -> {
                        running = false;
                        System.out.println("Bye!");
                    }
                    case 1 -> createAcount();
                    case 2 -> login();
                    default -> System.out.println("Invalid option!");
                }
            } catch (Exception e) {
                System.out.println("Print a number.");
                SCANNER.next();
            }
            System.out.println();
        }
    }

    private static void mainMenu() {
        System.out.println("1. Create an account");
        System.out.println("2. Log into account");
        System.out.println("0. Exit");
    }

    private static void createAcount() {
        BankAccount bankAccount = new BankAccount();
        bankAccount.generateAccount();

        System.out.println("Your card has been created");
        System.out.println("Your card number:");
        System.out.println(bankAccount.getCardNumber());
        System.out.println("Your card PIN:");
        System.out.println(bankAccount.getCardPin());
//        System.out.println();

        accounts.put(bankAccount.getCardNumber(), bankAccount.getCardPin());
    }

    private static void login() {
        System.out.println("Enter your card number:");
        String number = SCANNER.nextLine().trim();
        System.out.println("Enter your PIN:");
        String pin = SCANNER.nextLine().trim();
        System.out.println();

        if(accounts.containsKey(number) && accounts.get(number).equals(pin)) {
            System.out.println("You have successfully logged in!\n");

            currentAccount.setCardNumber(number);
            currentAccount.setCardPin(pin);
            boolean userRunning = true;

            while (userRunning) {
                if(currentAccount == null) {
                    break;
                }

                userMenu();
                String input = SCANNER.nextLine().trim();
                System.out.println();

                try{
                    int option = Integer.valueOf(input);

                    switch (option) {
                        case 0 -> userRunning = false;
                        case 1 -> getBalance();
                        case 2 -> logout();
                    }

                } catch (Exception e) {
                    System.out.println("Print a number");
                }
            }
        } else {
            System.out.println("Wrong card number or PIN!");
        }
    }

    private static void userMenu() {
        System.out.println("1. Balance");
        System.out.println("2. Log out");
        System.out.println("0. Exit");
    }

    private static void getBalance() {
        System.out.println("Balance: 0\n");
    }

    private static void logout() {
        System.out.println("You have successfully logged out!\n");
        currentAccount = null;
    }
}

class BankAccount {
    private String cardNumber;
    private String cardPin;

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

    public void generateAccount() {
        setCardNumber(generateCardNumber());
        setCardPin(generateCardPin());


    }

    public static String generateCardNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();

        String bin = "400000";
        sb.append(bin);

        for(int i = 0; i < 9; i++) {
            sb.append(random.nextInt(10));
        }

        String checksum =calculateLuhnChecksum(sb.toString());

        sb.append(checksum);

        return sb.toString();
    }

    private static String generateCardPin() {
        StringBuilder sb = new StringBuilder();
        Random random = new Random();

        for(int i = 0; i < 4; i++) {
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
}