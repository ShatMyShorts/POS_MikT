// MikT POSSystem.java
import java.util.*;

// Prod class
class Product {
    private String name;
    private double price;
    private int stock;

    public Product(String name, double price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public void reduceStock(int qty) { this.stock -= qty; }

    @Override //prevents it from repringint the other object similar to this. 
    public String toString() {
        return name + " | Price: " + price + " | Stock: " + stock;
    }
}

// Inv Class
class Inventory {
    private List<Product> products = new ArrayList<>();

    public void addProduct(Product product) {
        products.add(product);
    }

    public void removeProduct(int index) {
        if (index >= 0 && index < products.size()) products.remove(index);
    }

    public void editProduct(int index, String newName, double newPrice, int newStock) {
        if (index >= 0 && index < products.size()) {
            Product p = products.get(index);
            p.setName(newName);
            p.setPrice(newPrice);
            p.setStock(newStock);
        }
    }
// git
    public List<Product> getProducts() { return products; }

    public void viewInventory() {
        if (products.isEmpty()) {
            System.out.println("Inventory is empty.");
        } else {
            for (int i = 0; i < products.size(); i++) {
                System.out.println((i + 1) + ". " + products.get(i));
            }
        }
    }
}

// Receipt class total&Subtotal, + 12% tax(vat)
class Receipt {
    private List<String> items;
    private double subtotal;
    private double tax;
    private double total;

    public Receipt(List<String> items, double subtotal, double taxRate) {
        this.items = items;
        this.subtotal = subtotal;
        this.tax = subtotal * taxRate;
        this.total = subtotal + this.tax;
    }

    public void printReceipt() {
        System.out.println("\n--- Receipt ---");
        for (String item : items) {
            System.out.println(item);
        }
        System.out.printf("Subtotal: %.2f%n", subtotal);
        System.out.printf("Tax: %.2f%n", tax);
        System.out.printf("Total: %.2f%n", total);
        System.out.println("----------------\n");
    }

    @Override // the other object it should not print
    public String toString() { 
        return "Items: " + items + ", Subtotal: " + subtotal + ", Tax: " + tax + ", Total: " + total;
    }
}

// Regisstter or sales processing, *use hashmap next time instead of array
class Register {
    private static final double TAX_RATE = 0.12; //vat
    private List<Receipt> receipts = new ArrayList<>();

    public void newTransaction(Inventory inventory, Scanner sc) {
        List<String> items = new ArrayList<>();
        double subtotal = 0;
        while (true) {
            inventory.viewInventory();
            System.out.print("Select product (0 to finish): "); 
            int choice = sc.nextInt();
            if (choice == 0) break; // quit selection loop 
            if (choice < 1 || choice > inventory.getProducts().size()) continue;
            Product product = inventory.getProducts().get(choice - 1);
            System.out.print("Enter quantity: ");
            int qty = sc.nextInt();
            if (qty > product.getStock()) { // out of stock checker
                System.out.println("Not enough stock!");
                continue;
            }
            product.reduceStock(qty); // stock minus reflector 
            double lineTotal = qty * product.getPrice();
            items.add(product.getName() + " x" + qty + " @ " + product.getPrice() + " = " + lineTotal);
            subtotal += lineTotal;
        }
        if (!items.isEmpty()) { // empty receipt 
            Receipt receipt = new Receipt(items, subtotal, TAX_RATE);
            receipt.printReceipt();
            receipts.add(receipt);
        } else {
            System.out.println("No items purchased.");
        }
    }

    public void viewReceipts() { 
        if (receipts.isEmpty()) {
            System.out.println("No receipts available.");
        } else {
            for (Receipt r : receipts) {
                r.printReceipt();
            }
        }
    }
}

// Main Menu
public class POSSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Inventory inventory = new Inventory();
        Register register = new Register();

        // preloaded prod
        inventory.addProduct(new Product("Classic Milk Tea", 80, 20));
        inventory.addProduct(new Product("Wintermelon", 85, 15));
        inventory.addProduct(new Product("Taro", 90, 10));
        inventory.addProduct(new Product("Okinawa", 95, 12));

        while (true) {
            System.out.println("\n--- Milk Tea POS ---");
            System.out.println("1. Add Product");
            System.out.println("2. Edit Product");
            System.out.println("3. Remove Product");
            System.out.println("4. View Inventory");
            System.out.println("5. Register Sale");
            System.out.println("6. View Receipts");
            System.out.println("7. Exit");
            System.out.print("Choose: ");

            int choice = sc.nextInt();
            switch (choice) {
                case 1:
                    System.out.print("Enter product name: ");
                    sc.nextLine(); // consume newline
                    String name = sc.nextLine();
                    System.out.print("Enter price: ");
                    double price = sc.nextDouble();
                    System.out.print("Enter stock: ");
                    int stock = sc.nextInt();
                    inventory.addProduct(new Product(name, price, stock));
                    break;
                case 2:
                    inventory.viewInventory();
                    System.out.print("Select product to edit: ");
                    int idx = sc.nextInt() - 1;
                    sc.nextLine();
                    System.out.print("New name: ");
                    String newName = sc.nextLine();
                    System.out.print("New price: ");
                    double newPrice = sc.nextDouble();
                    System.out.print("New stock: ");
                    int newStock = sc.nextInt();
                    inventory.editProduct(idx, newName, newPrice, newStock);
                    break;
                case 3:
                    inventory.viewInventory();
                    System.out.print("Select product to remove: ");
                    int remIdx = sc.nextInt() - 1;
                    inventory.removeProduct(remIdx);
                    break;
                case 4:
                    inventory.viewInventory();
                    break;
                case 5:
                    register.newTransaction(inventory, sc);
                    break;
                case 6:
                    register.viewReceipts();
                    break;
                case 7:
                    System.out.println("Exiting POS...");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
