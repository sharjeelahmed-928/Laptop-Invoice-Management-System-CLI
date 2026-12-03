package util;

public class ConsoleUI {
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String BLUE = "\u001B[34m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String PURPLE = "\u001B[35m";

    private ConsoleUI() { }

    public static void landingScreen() {
        System.out.println();
        line(CYAN);
        System.out.println(CYAN + "       LAPTOP INVOICE MANAGEMENT SYSTEM" + RESET);
        System.out.println("                    MAIN MENU");
        line(CYAN);
        System.out.println("  1. Shopkeeper");
        System.out.println("  2. Distributor");
        System.out.println("  3. Admin");
        System.out.println("  4. Exit");
        line(CYAN);
    }

    public static void roleAccessScreen(String role) {
        String color = role.equals("DISTRIBUTOR") ? BLUE : GREEN;
        String title = role.equals("DISTRIBUTOR") ? "DISTRIBUTOR ACCESS" : "SHOPKEEPER ACCESS";
        System.out.println();
        line(color);
        System.out.println(color + "                 " + title + RESET);
        line(color);
        System.out.println("  1. Login");
        System.out.println("  2. Sign Up");
        System.out.println("  3. Back");
        line(color);
    }

    public static void roleHeader(String role, String name) {
        String color = role.equals("ADMIN") ? PURPLE : role.equals("DISTRIBUTOR") ? BLUE : GREEN;
        line(color);
        if (role.equals("ADMIN")) {
            System.out.println(color + "             SYSTEM ADMINISTRATION" + RESET);
            System.out.println(color + "                ADMIN CONTROL" + RESET);
        } else if (role.equals("DISTRIBUTOR")) {
            System.out.println(color + "              DISTRIBUTOR WORKSPACE" + RESET);
            System.out.println(color + "                STOCK & DELIVERY" + RESET);
        } else {
            System.out.println(color + "                SHOPKEEPER DESK" + RESET);
            System.out.println(color + "                RETAIL & ORDERS" + RESET);
        }
        System.out.println("  Signed in as: " + name + "   |   Role: " + role);
        line(color);
    }

    public static void page(String title, String role) {
        String color = role.equals("ADMIN") ? PURPLE : role.equals("DISTRIBUTOR") ? BLUE : GREEN;
        System.out.println();
        line(color);
        System.out.println(color + "  " + title.toUpperCase() + RESET);
        line(color);
    }

    public static void menuItem(int number, String label) {
        System.out.printf("  %2d  %s%n", number, label);
    }

    public static void menuFooter(String role) {
        String color = role.equals("ADMIN") ? PURPLE : role.equals("DISTRIBUTOR") ? BLUE : GREEN;
        line(color);
        System.out.println("   0   Logout / Return to sign in");
        line(color);
    }

    public static void success(String message) { System.out.println(GREEN + "[SUCCESS] " + message + RESET); }
    public static void info(String message) { System.out.println(CYAN + "[INFO] " + message + RESET); }
    public static void error(String message) { System.out.println(YELLOW + "[NOTICE] " + message + RESET); }

    private static void line(String color) {
        System.out.println(color + "============================================================" + RESET);
    }
}
