package util;

import java.math.BigDecimal;
import java.util.Scanner;

public class Input {
    private static final Scanner scanner = new Scanner(System.in);

    public static String readLine() {
        if (!scanner.hasNextLine()) {          // input closed (Ctrl+D / Ctrl+Z)
            System.out.println("\nInput closed. Goodbye!");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    public static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(readLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    public static BigDecimal readMoney(String message) {
        while (true) {
            try {
                System.out.print(message);
                BigDecimal amount = new BigDecimal(readLine());
                if (amount.signum() < 0) {
                    System.out.println("Amount cannot be negative.");
                    continue;
                }
                if (amount.scale() > 2 || amount.precision() - amount.scale() > 10) {
                    System.out.println("Use at most 10 digits before and 2 digits after the decimal point.");
                    continue;
                }
                return amount;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}
