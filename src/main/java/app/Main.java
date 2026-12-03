package app;

import database.Database;
import menu.AdminMenu;
import menu.DistributorMenu;
import menu.ShopkeeperMenu;
import util.ConsoleUI;
import util.Input;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        try {
            Database.connect();
            while (true) {
                ConsoleUI.landingScreen();
                int choice = Input.readInt("Select an option: ");

                if (choice == 1) {
                    businessAccessMenu("SHOPKEEPER");
                } else if (choice == 2) {
                    businessAccessMenu("DISTRIBUTOR");
                } else if (choice == 3) {
                    // Admin access is login-only. There is no public admin sign-up.
                    login("ADMIN");
                } else if (choice == 4) {
                    ConsoleUI.info("Thank you for using the system. Goodbye!");
                    break;
                } else {
                    ConsoleUI.error("Please select 1, 2, 3 or 4.");
                }
            }
        } catch (Exception e) {
            ConsoleUI.error("Application error: " + e.getMessage());
            System.out.println("Check config.properties, Supabase URL/key, and SQL setup.");
        }
    }

    private static void businessAccessMenu(String role) {
        while (true) {
            ConsoleUI.roleAccessScreen(role);
            int choice = Input.readInt("Select an option: ");

            if (choice == 1) {
                login(role);
            } else if (choice == 2) {
                signUp(role);
            } else if (choice == 3) {
                return;
            } else {
                ConsoleUI.error("Please select 1, 2 or 3.");
            }
        }
    }

    private static void signUp(String role) {
        String title = role.equals("SHOPKEEPER") ? "Shopkeeper Sign Up" : "Distributor Sign Up";
        ConsoleUI.page(title, role);
        System.out.print("Full name: ");
        String fullName = Input.readLine();
        System.out.print(role.equals("SHOPKEEPER") ? "Shop name: " : "Business name: ");
        String businessName = Input.readLine();
        System.out.print("Username: ");
        String username = Input.readLine();
        System.out.print("Password: ");
        String password = Input.readLine();
        System.out.print("Confirm password: ");
        String confirmPassword = Input.readLine();

        if (fullName.isEmpty() || businessName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            ConsoleUI.error("All fields are required.");
            return;
        }
        if (username.length() > 50 || fullName.length() > 100 || businessName.length() > 120 || password.length() > 100) {
            ConsoleUI.error("One or more fields exceed the allowed length.");
            return;
        }
        if (username.contains(" ")) {
            ConsoleUI.error("Username cannot contain spaces.");
            return;
        }
        if (password.length() < 6) {
            ConsoleUI.error("Password must contain at least 6 characters.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            ConsoleUI.error("Passwords do not match.");
            return;
        }

        try {
            List<Map<String,Object>> result = Database.rpc("register_business_account", Database.row(
                    "full_name_input", fullName,
                    "username_input", username,
                    "password_input", password,
                    "role_input", role,
                    "business_name_input", businessName));
            String message = result.isEmpty() ? "Account registration completed." : Database.value(result.get(0), "result");
            ConsoleUI.success(message);
            ConsoleUI.info("You can now sign in using your new username and password.");
        } catch (Exception e) {
            String message = e.getMessage() == null ? "Registration failed." : e.getMessage();
            if (message.contains("duplicate key") || message.contains("unique constraint") || message.contains("already exists")) {
                ConsoleUI.error("That username is already registered. Please choose another username.");
            } else {
                ConsoleUI.error("Sign-up failed: " + message);
            }
        }
    }

    private static void login(String expectedRole) {
        String title = expectedRole.equals("ADMIN") ? "Admin Login" :
                expectedRole.equals("DISTRIBUTOR") ? "Distributor Login" : "Shopkeeper Login";
        ConsoleUI.page(title, expectedRole);
        System.out.print("Username: ");
        String username = Input.readLine();
        System.out.print("Password: ");
        String password = Input.readLine();
        try {
            String query = "select=user_id,full_name,role&username=eq." + Database.enc(username) +
                    "&user_password=eq." + Database.enc(password) +
                    "&role=eq." + expectedRole + "&active=eq.true&limit=1";
            List<Map<String,Object>> rows = Database.get("app_users", query);
            if (rows.isEmpty()) {
                ConsoleUI.error("Login failed. Check your credentials and selected account type.");
                return;
            }
            Map<String,Object> user = rows.get(0);
            int userId = Database.intValue(user, "user_id");
            String name = Database.value(user, "full_name");
            String role = Database.value(user, "role");
            ConsoleUI.success("Welcome, " + name + ". Opening your " + role.toLowerCase() + " workspace.");
            if (role.equals("ADMIN")) new AdminMenu().show(name);
            else if (role.equals("DISTRIBUTOR")) new DistributorMenu(userId).show(name);
            else if (role.equals("SHOPKEEPER")) new ShopkeeperMenu(userId).show(name);
            else ConsoleUI.error("This account has an unsupported role.");
        } catch (Exception e) {
            ConsoleUI.error("Login/database error: " + e.getMessage());
        }
    }
}
