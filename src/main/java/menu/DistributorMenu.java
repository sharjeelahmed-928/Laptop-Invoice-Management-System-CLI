package menu;

import database.Database;
import util.Input;
import util.ConsoleUI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DistributorMenu {
    private int distributorId;
    public DistributorMenu(int userId) { distributorId = getRoleId(userId); }
    public void show(String name) {
        if (distributorId == 0) { System.out.println("Distributor profile not found."); return; }
        while (true) {
            ConsoleUI.roleHeader("DISTRIBUTOR", name);
            System.out.println("  WAREHOUSE");
            ConsoleUI.menuItem(1, "My inventory and stock levels");
            ConsoleUI.menuItem(2, "Update available stock");
            System.out.println("\n  ORDER FULFILMENT");
            ConsoleUI.menuItem(3, "Incoming orders (urgent first)");
            ConsoleUI.menuItem(4, "Approve or reject an order");
            System.out.println("\n  DELIVERY DESK");
            ConsoleUI.menuItem(5, "Update shipment status");
            ConsoleUI.menuFooter("DISTRIBUTOR");
            int choice = Input.readInt("Distributor command: ");
            try {
                if (choice == 0) return;
                if (choice == 1) showStock();
                else if (choice == 2) updateStock();
                else if (choice == 3) showOrders();
                else if (choice == 4) processOrder();
                else if (choice == 5) updateDelivery();
                else ConsoleUI.error("Invalid distributor command.");
            } catch (Exception e) { System.out.println("Database error: " + e.getMessage()); }
        }
    }
    private int getRoleId(int userId) {
        try {
            List<Map<String,Object>> rows=Database.get("distributors","select=distributor_id&user_id=eq."+userId+"&limit=1");
            return rows.isEmpty()?0:Database.intValue(rows.get(0),"distributor_id");
        } catch(Exception e){System.out.println("Database error: "+e.getMessage());return 0;}
    }
    private void showStock() throws Exception {
        ConsoleUI.page("My Warehouse Stock", "DISTRIBUTOR");
        List<Map<String,Object>> inventory=Database.get("distributor_inventory","select=laptop_id,quantity&distributor_id=eq."+distributorId+"&order=laptop_id");
        List<Map<String,Object>> result=new ArrayList<>();
        for(Map<String,Object> item:inventory){int id=Database.intValue(item,"laptop_id");List<Map<String,Object>> laptops=Database.get("laptops","select=laptop_id,brand,model_name,unit_price&laptop_id=eq."+id+"&limit=1");if(!laptops.isEmpty()){Map<String,Object> r=laptops.get(0);r.put("quantity",item.get("quantity"));result.add(r);}}
        MenuHelper.printResult(result);
    }
    private void updateStock() throws Exception {
        ConsoleUI.page("Stock Update", "DISTRIBUTOR");
        showAllLaptops(); int laptopId=Input.readInt("Laptop ID: "); int quantity=Input.readInt("New stock quantity: ");
        if(quantity<0){System.out.println("Quantity cannot be negative.");return;}
        Database.upsert("distributor_inventory","on_conflict=distributor_id,laptop_id",Database.row("distributor_id",distributorId,"laptop_id",laptopId,"quantity",quantity));
        ConsoleUI.success("Stock quantity saved.");
    }
    private void showAllLaptops() throws Exception { ConsoleUI.page("Available Laptop Catalogue", "DISTRIBUTOR");MenuHelper.printResult(Database.get("laptops","select=laptop_id,brand,model_name,unit_price&order=laptop_id"));}
    private void showOrders() throws Exception {
        ConsoleUI.page("Incoming Orders - Urgent Priority First", "DISTRIBUTOR");
        MenuHelper.printResult(Database.get("customer_orders",
                "select=order_id,shopkeeper_id,order_date,status,total_amount,priority&distributor_id=eq." + distributorId +
                "&order=priority.desc,order_date.asc"));
    }
    private void processOrder() throws Exception {
        ConsoleUI.page("Order Review and Decision", "DISTRIBUTOR");
        MenuHelper.printResult(Database.get("customer_orders",
                "select=order_id,shopkeeper_id,order_date,status,total_amount,priority&distributor_id=eq." + distributorId +
                "&status=eq.PENDING&order=priority.desc,order_date.asc"));
        int orderId=Input.readInt("Pending order ID to process: ");
        System.out.print("Approve this order? (Y = approve, N = reject, anything else = cancel): ");
        String answer=Input.readLine(); boolean approve;
        if(answer.equalsIgnoreCase("Y")||answer.equalsIgnoreCase("YES")) approve=true;
        else if(answer.equalsIgnoreCase("N")||answer.equalsIgnoreCase("NO")) approve=false;
        else { System.out.println("Cancelled. No changes were made."); return; }
        List<Map<String,Object>> result=Database.rpc("process_order",Database.row("order_id_input",orderId,"distributor_id_input",distributorId,"approve_input",approve));
        if(!result.isEmpty()) System.out.println(Database.value(result.get(0),"result"));
        else System.out.println("Order processing request completed.");
    }
    private void updateDelivery() throws Exception {
        ConsoleUI.page("Delivery Tracking", "DISTRIBUTOR");
        List<Map<String,Object>> mine = Database.get("customer_orders", "select=order_id&distributor_id=eq." + distributorId);
        if (mine.isEmpty()) { System.out.println("No deliveries yet."); return; }
        String ids = mine.stream().map(o -> String.valueOf(o.get("order_id"))).collect(java.util.stream.Collectors.joining(","));
        MenuHelper.printResult(Database.get("deliveries",
                "select=delivery_id,order_id,delivery_status,delivery_date&order_id=in.(" + ids + ")&order=delivery_id.desc"));
        int orderId = Input.readInt("Order ID: ");
        System.out.println("1. Shipped\n2. Delivered");
        int choice = Input.readInt("New status: ");
        if (choice != 1 && choice != 2) { System.out.println("Invalid status."); return; }
        String status = choice == 1 ? "SHIPPED" : "DELIVERED";
        List<Map<String,Object>> result = Database.rpc("update_delivery_status",
                Database.row("order_id_input", orderId, "distributor_id_input", distributorId, "status_input", status));
        if (!result.isEmpty()) System.out.println(Database.value(result.get(0), "result"));
        else System.out.println("Delivery status updated.");
    }
}
