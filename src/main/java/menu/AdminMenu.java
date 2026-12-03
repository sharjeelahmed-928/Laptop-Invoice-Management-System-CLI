package menu;

import database.Database;
import util.Input;
import util.ConsoleUI;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class AdminMenu {
    public void show(String name) {
        while (true) {
            ConsoleUI.roleHeader("ADMIN", name);
            System.out.println("  INVENTORY MANAGEMENT");
            ConsoleUI.menuItem(1, "Laptop catalogue");
            ConsoleUI.menuItem(2, "Register new laptop");
            ConsoleUI.menuItem(3, "Edit laptop details");
            ConsoleUI.menuItem(4, "Deactivate laptop");
            System.out.println("\n  BUSINESS OVERVIEW");
            ConsoleUI.menuItem(5, "All customer orders");
            ConsoleUI.menuItem(6, "Invoice records");
            ConsoleUI.menuItem(7, "Payment records");
            ConsoleUI.menuFooter("ADMIN");
            int choice = Input.readInt("Admin command: ");
            try {
                if (choice == 0) return;
                if (choice == 1) printQuery("laptops", "select=laptop_id,brand,model_name,unit_price,active&order=laptop_id");
                else if (choice == 2) addLaptop();
                else if (choice == 3) updateLaptop();
                else if (choice == 4) deactivateLaptop();
                else if (choice == 5) printQuery("customer_orders", "select=order_id,shopkeeper_id,distributor_id,status,total_amount,priority&order=order_id");
                else if (choice == 6) printQuery("invoices", "select=*&order=invoice_id");
                else if (choice == 7) printQuery("payments", "select=*&order=payment_id");
                else ConsoleUI.error("Invalid admin command.");
            } catch (Exception e) { System.out.println("Database error: " + e.getMessage()); }
        }
    }
    private void addLaptop() throws Exception {
        ConsoleUI.page("Register Laptop", "ADMIN");
        System.out.print("Brand: "); String brand = Input.readLine();
        System.out.print("Model: "); String model = Input.readLine();
        BigDecimal price = Input.readMoney("Price: ");
        if (brand.isEmpty() || model.isEmpty() || price.signum() <= 0) { System.out.println("Brand, model and a price greater than zero are required."); return; }
        Database.post("laptops", Database.row("brand",brand,"model_name",model,"unit_price",price));
        ConsoleUI.success("Laptop added to the catalogue.");
    }
    private void updateLaptop() throws Exception {
        ConsoleUI.page("Edit Laptop Details", "ADMIN");
        printQuery("laptops", "select=laptop_id,brand,model_name,unit_price,active&order=laptop_id");
        int id = Input.readInt("Laptop ID to update: ");
        System.out.print("New brand: "); String brand = Input.readLine();
        System.out.print("New model: "); String model = Input.readLine();
        BigDecimal price = Input.readMoney("New price: ");
        if (brand.isEmpty() || model.isEmpty() || price.signum() <= 0) {
            System.out.println("Brand, model and a price greater than zero are required.");
            return;
        }
        List<Map<String,Object>> updated = Database.patch("laptops", "laptop_id=eq." + id,
                Database.row("brand", brand, "model_name", model, "unit_price", price));
        if (updated.isEmpty()) ConsoleUI.error("Laptop not found."); else ConsoleUI.success("Laptop details updated.");
    }
    private void deactivateLaptop() throws Exception {
        ConsoleUI.page("Deactivate Laptop", "ADMIN");
        printQuery("laptops", "select=laptop_id,brand,model_name,active&active=eq.true&order=laptop_id");
        int id = Input.readInt("Laptop ID to deactivate: ");
        List<Map<String,Object>> updated = Database.patch("laptops", "laptop_id=eq." + id,
                Database.row("active", false));
        if (updated.isEmpty()) ConsoleUI.error("Laptop not found."); else ConsoleUI.success("Laptop deactivated.");
    }
    private void printQuery(String table, String query) throws Exception { ConsoleUI.page("" + table.replace("_", " "), "ADMIN"); MenuHelper.printResult(Database.get(table,query)); }
}
