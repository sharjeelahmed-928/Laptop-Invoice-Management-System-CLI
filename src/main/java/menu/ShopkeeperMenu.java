package menu;

import database.Database;
import util.Input;
import util.ConsoleUI;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShopkeeperMenu {
    private int shopkeeperId;
    public ShopkeeperMenu(int userId) { shopkeeperId=getRoleId(userId); }
    public void show(String name) {
        if(shopkeeperId==0){System.out.println("Shopkeeper profile not found.");return;}
        while(true){
            ConsoleUI.roleHeader("SHOPKEEPER", name);
            System.out.println("  SHOPPING");
            ConsoleUI.menuItem(1, "Browse available laptops");
            ConsoleUI.menuItem(2, "Create a new order");
            System.out.println("\n  MY BUSINESS");
            ConsoleUI.menuItem(3, "My orders and invoices");
            ConsoleUI.menuItem(4, "Pay an invoice");
            ConsoleUI.menuItem(5, "My shop inventory");
            ConsoleUI.menuFooter("SHOPKEEPER");
            int choice=Input.readInt("Shopkeeper command: ");
            try{if(choice==0)return; if(choice==1)showAvailableLaptops();else if(choice==2)placeOrder();else if(choice==3)showOrders();else if(choice==4)makePayment();else if(choice==5)showMyStock();else ConsoleUI.error("Invalid shopkeeper command.");}
            catch(Exception e){System.out.println("Database error: "+e.getMessage());}
        }
    }
    private int getRoleId(int userId){try{List<Map<String,Object>> rows=Database.get("shopkeepers","select=shopkeeper_id&user_id=eq."+userId+"&limit=1");return rows.isEmpty()?0:Database.intValue(rows.get(0),"shopkeeper_id");}catch(Exception e){System.out.println("Database error: "+e.getMessage());return 0;}}
    private void showAvailableLaptops() throws Exception {
        ConsoleUI.page("Laptop Marketplace", "SHOPKEEPER");
        List<Map<String,Object>> stock=Database.get("distributor_inventory","select=distributor_id,laptop_id,quantity&quantity=gt.0&order=laptop_id");
        List<Map<String,Object>> result=new ArrayList<>();
        for(Map<String,Object> item:stock){int laptopId=Database.intValue(item,"laptop_id"), distributorId=Database.intValue(item,"distributor_id");
            List<Map<String,Object>> laptop=Database.get("laptops","select=laptop_id,brand,model_name,unit_price&laptop_id=eq."+laptopId+"&active=eq.true&limit=1");
            List<Map<String,Object>> distributor=Database.get("distributors","select=business_name&distributor_id=eq."+distributorId+"&limit=1");
            if(!laptop.isEmpty()&&!distributor.isEmpty()){Map<String,Object> row=laptop.get(0);row.put("distributor_id",distributorId);row.put("business_name",distributor.get(0).get("business_name"));row.put("quantity",item.get("quantity"));result.add(row);}}
        MenuHelper.printResult(result);
    }
    private void placeOrder() throws Exception {
        ConsoleUI.page("Place a Laptop Order", "SHOPKEEPER");
        showAvailableLaptops(); int distributorId=Input.readInt("Distributor ID: ");int laptopId=Input.readInt("Laptop ID: ");int quantity=Input.readInt("Quantity: ");
        if(quantity<=0){System.out.println("Quantity must be greater than zero.");return;}
        List<Map<String,Object>> check=Database.get("distributor_inventory","select=quantity&laptop_id=eq."+laptopId+"&distributor_id=eq."+distributorId+"&quantity=gte."+quantity+"&limit=1");
        List<Map<String,Object>> laptop=Database.get("laptops","select=unit_price&laptop_id=eq."+laptopId+"&limit=1");
        if(check.isEmpty()||laptop.isEmpty()){System.out.println("Laptop not found or stock is insufficient.");return;}
        BigDecimal price=Database.money(laptop.get(0),"unit_price");System.out.println("Estimated cost: "+price.multiply(BigDecimal.valueOf(quantity)));
        System.out.print("Priority (1 Normal / 2 Urgent): ");String priority=Input.readLine().equals("2")?"URGENT":"NORMAL";
        List<Map<String,Object>> result=Database.rpc("place_order",Database.row("shopkeeper_id_input",shopkeeperId,"distributor_id_input",distributorId,"laptop_id_input",laptopId,"quantity_input",quantity,"priority_input",priority));
        if(!result.isEmpty())ConsoleUI.success("Order submitted. Your order ID is " + result.get(0).get("result"));else System.out.println("Order submitted.");
    }
    private void showOrders() throws Exception {
        ConsoleUI.page("My Orders and Invoices", "SHOPKEEPER");
        List<Map<String,Object>> orders=Database.get("customer_orders","select=order_id,order_date,status,total_amount,priority&shopkeeper_id=eq."+shopkeeperId+"&order=order_id.desc");
        for(Map<String,Object> order:orders){List<Map<String,Object>> invoice=Database.get("invoices","select=invoice_id&order_id=eq."+order.get("order_id")+"&limit=1");order.put("invoice_id",invoice.isEmpty()?null:invoice.get(0).get("invoice_id"));}
        MenuHelper.printResult(orders);
    }
    private void showMyStock() throws Exception {
        ConsoleUI.page("My Shop Inventory", "SHOPKEEPER");
        List<Map<String,Object>> stock=Database.get("shopkeeper_inventory","select=distributor_id,laptop_id,quantity&shopkeeper_id=eq."+shopkeeperId);
        List<Map<String,Object>> result=new ArrayList<>();
        for(Map<String,Object> item:stock){int did=Database.intValue(item,"distributor_id"),lid=Database.intValue(item,"laptop_id");List<Map<String,Object>> d=Database.get("distributors","select=business_name&distributor_id=eq."+did+"&limit=1");List<Map<String,Object>> l=Database.get("laptops","select=brand,model_name&laptop_id=eq."+lid+"&limit=1");if(!d.isEmpty()&&!l.isEmpty()){Map<String,Object> r=new java.util.LinkedHashMap<>();r.put("business_name",d.get(0).get("business_name"));r.put("brand",l.get(0).get("brand"));r.put("model_name",l.get(0).get("model_name"));r.put("quantity",item.get("quantity"));result.add(r);}}
        MenuHelper.printResult(result);
    }
    private void makePayment() throws Exception {
        ConsoleUI.page("Invoice Payment Centre", "SHOPKEEPER");
        List<Map<String,Object>> myOrders=Database.get("customer_orders","select=order_id&shopkeeper_id=eq."+shopkeeperId);
        String orderIds=myOrders.stream().map(o->String.valueOf(o.get("order_id"))).collect(java.util.stream.Collectors.joining(","));
        List<Map<String,Object>> invoices=myOrders.isEmpty()?new ArrayList<>():Database.get("invoices","select=invoice_id,order_id,total_amount&order_id=in.("+orderIds+")&order=invoice_id");
        List<Map<String,Object>> mine=new ArrayList<>();
        for(Map<String,Object> invoice:invoices){List<Map<String,Object>> order=Database.get("customer_orders","select=shopkeeper_id&order_id=eq."+invoice.get("order_id")+"&limit=1");if(!order.isEmpty()&&Database.intValue(order.get(0),"shopkeeper_id")==shopkeeperId){List<Map<String,Object>> payments=Database.get("payments","select=amount&invoice_id=eq."+invoice.get("invoice_id"));BigDecimal paid=BigDecimal.ZERO;for(Map<String,Object> payment:payments)paid=paid.add(Database.money(payment,"amount"));Map<String,Object> row=new java.util.LinkedHashMap<>();row.put("invoice_id",invoice.get("invoice_id"));row.put("total_amount",invoice.get("total_amount"));row.put("paid",paid);mine.add(row);}}
        MenuHelper.printResult(mine);
        int invoiceId=Input.readInt("Invoice ID: ");
        List<Map<String,Object>> selected=new ArrayList<>();for(Map<String,Object> r:mine)if(Database.intValue(r,"invoice_id")==invoiceId)selected.add(r);
        if(selected.isEmpty()){System.out.println("Invoice not found.");return;}
        BigDecimal total=Database.money(selected.get(0),"total_amount"),paid=Database.money(selected.get(0),"paid"),remaining=total.subtract(paid);
        System.out.println("Remaining amount: "+remaining);if(remaining.signum()<=0){System.out.println("Invoice already paid.");return;}
        BigDecimal amount=Input.readMoney("Payment amount: ");if(amount.signum()<=0||amount.compareTo(remaining)>0){System.out.println("Invalid payment amount.");return;}
        System.out.println("1 Cash\n2 Bank Transfer\n3 JazzCash\n4 Easypaisa");int choice=Input.readInt("Payment method: ");String[] methods={"CASH","BANK TRANSFER","JAZZCASH","EASYPAISA"};
        if(choice<1||choice>4){System.out.println("Invalid payment method.");return;}
        Database.rpc("make_payment",Database.row("invoice_id_input",invoiceId,"shopkeeper_id_input",shopkeeperId,"amount_input",amount,"method_input",methods[choice-1]));
        ConsoleUI.success("Payment recorded. Remaining balance: " + remaining.subtract(amount));
    }
}
