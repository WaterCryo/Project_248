// Cellanet
// For CSC248 Group Project
//
// Developed by
// Muhammad Amirul Hakimi bin Anizam (2025889588)
// Muhammad Amirul Harith bin Mohd Tahir (2025884954)
// Nur Damia' Batrisyia binti Mohd Nor Insaf (2024223956)
// Nuramila Fadiah binti Ahmad Fikri (2025863832)

import java.util.*;
import java.io.*;
import java.text.*;

public class mainProduct{
    // Global Variables for output formatting design
    private static final String LINE      = "=====================================================================================================";
    private static final String THIN_LINE = "-----------------------------------------------------------------------------------------------------";
    static File inputFile = new File("ProductList.txt");
    
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        LinkedList<Product> productLL = new LinkedList<Product>();
        Queue<Product> productQ = new LinkedList<Product>();
        
        initializeInventory(productLL, productQ, sc);
        menuInterface(productLL, productQ, sc);
        //saveInventory(productLL);
    }

    // 
    static void initializeInventory(LinkedList<Product> productLL, Queue<Product> productQ, Scanner sc) {
            if (!inputFile.exists()) {
                System.out.println("Creating new data file...");
                addProduct(productQ, sc);
                dequeueIncomingProduct(productLL, productQ);
                System.out.println("Products have been inserted!");
                return;
            }
    
            try {
                readDataFile(productLL);
                System.out.println("Successfully read data file.");
            } catch (Exception e) {
                System.out.println("Error reading data file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    static void menuInterface(LinkedList<Product> productLL, Queue<Product> productQ, Scanner sc){
        while(true){
            System.out.println("\n" + LINE);
                        System.out.printf("                                   CELLANET INVENTORY MENU%n");
                        System.out.println(THIN_LINE);
                        System.out.printf("  %-30s %-32s %-30s%n", "1) Display Products",      "2) Add Products",             "3) Remove Products");
                        System.out.printf("  %-30s %-32s %-30s%n", "4) Search by Product ID",  "5) Search by Category Code",  "6) Update Products");
                        System.out.printf("  %-30s %-32s%n",       "7) Display Report",        "8) Save & Quit");
                        System.out.println(LINE);
                        System.out.print("Enter option (1-8): ");
            
            int option = sc.nextInt();
            sc.nextLine();

            switch (option) {
                case 1:
                    displayProduct(productLL);
                    break;
                case 2:
                    addProduct(productQ, sc);
                    dequeueIncomingProduct(productLL, productQ);
                    break;
                case 3:
                    removeProductByID(productLL, sc);
                    break;
                case 4:
                    searchProductID(productLL, sc);
                    break;
                case 5:
                    searchCategoryCode(productLL, sc);
                    break;
                case 6:
                    updateProduct(productLL, sc);
                    break;
                case 7:
                    displayReport(productLL);
                    break;
                case 8:
                    return;
                default:
                    System.out.println("Invalid Option. Please choose 1-7");
            }
        }
        
    }
    static void saveInventory(LinkedList<Product> productLL) {
            if (productLL.isEmpty()) {
                System.out.println("Inventory is empty. Skipping file save to avoid data loss.");
                return;
            }
    
            try {
                writeDataFile(productLL);
            } catch (IOException e) {
                System.out.println("\nError writing data file: " + e.getMessage());
            }
        }
    
    // Data Structure Processing
    static void dequeueIncomingProduct(LinkedList<Product> productLL, Queue<Product> productQ){
        while (!productQ.isEmpty()){
            Product p = productQ.remove();
            productLL.addLast(p);
        }
    }
    static void displayProduct(LinkedList<Product> productLL){
        System.out.println("\n" + LINE);
        System.out.printf("                                       PRODUCT CATALOG%n");
        System.out.println(LINE);

        System.out.printf("%-12s | %-38s | %-15s | %12s | %10s%n", "Product ID", "Product Name", "Category Code", "Price (RM)", "Quantity");
        System.out.println(THIN_LINE);
        
        LinkedList<Product> copyLL = copyLinkedList(productLL);
        while (copyLL.peekFirst() != null) {
            Product p = copyLL.removeFirst();
            System.out.printf("%-12s | %-38s | %-15s | %-12.2f | %-10d\n", 
                p.getProductID(), 
                p.getProductName(), 
                p.getCategoryCode(), 
                p.getUnitPrice(), 
                p.getQtyOnHand());
        }
        System.out.println(LINE);
    }
    static void displayReport(LinkedList<Product> productLL){
        DecimalFormat df = new DecimalFormat("#,##0.00");
        LinkedList<Product> copyLL = copyLinkedList(productLL);
        LinkedList<Product> lowStockLL = new LinkedList<Product>();

        int lowStockThreshold = 50;
        double totalInventoryValue = 0;
        
        System.out.println("\n" + LINE);
        System.out.printf("                                      INVENTORY REPORT%n");
        System.out.println(LINE);

        System.out.printf("%-12s | %-36s | %8s | %22s | %-11s%n",
                    "Product ID", "Product Name", "Stock", "Total Value (RM)", "Status");
        System.out.println(THIN_LINE);
                
        while (copyLL.peekFirst() != null){
            Product p = copyLL.removeFirst();
            double price = p.calcProductPrice();
            totalInventoryValue += price;
            String status = p.getStockStatus(lowStockThreshold);
            
            System.out.printf("%-12s | %-36s | %8d | %22s | %-11s%n",
                p.getProductID(),
                p.getProductName(),
                p.getQtyOnHand(),
                df.format(price),
                status);
            
            if (p.isLowStock(lowStockThreshold)) {
                lowStockLL.addLast(p);
            }
        }

        System.out.println(THIN_LINE);
        System.out.printf("%-62s | %22s |%n", "Total Inventory Value", "RM " + df.format(totalInventoryValue));
        System.out.println(LINE);
        if (!lowStockLL.isEmpty()) {
            System.out.printf("%nLOW-STOCK ALERT (Below %d units):%n", lowStockThreshold);
            System.out.println(THIN_LINE);
            while (!lowStockLL.isEmpty()) {
                Product p = lowStockLL.removeFirst();
                System.out.printf("  - %-10s | %-38s | Remaining: %d%n",
                p.getProductID(), p.getProductName(), p.getQtyOnHand());
            }
            System.out.println(THIN_LINE);
        }
    }
    static void addProduct(Queue<Product> productQ, Scanner sc){
        System.out.println("\n" + THIN_LINE);
        System.out.println("ADD PRODUCTS (type 'quit' as Product ID to stop)");
        System.out.println(THIN_LINE);
        
        while (true){
            System.out.print("\nEnter product ID: ");
            String prodID = sc.nextLine().toUpperCase();
            if(prodID.equalsIgnoreCase("quit")) break;
            System.out.print("Enter product Name: ");
            String prodName = sc.nextLine();
            System.out.print("Enter product Category Code: ");
            String prodCategoryCode = sc.nextLine().toUpperCase();
            System.out.print("Enter product Price per Unit: RM");
            double prodUnitPrice = sc.nextDouble();
            System.out.print("Enter product Quantity on hand: ");
            int prodQty = sc.nextInt();
            sc.nextLine(); // consume leftover newline
            
            Product prod = new Product(prodID, prodName, prodCategoryCode, prodUnitPrice, prodQty);
            productQ.add(prod);
        }
    }
    
    static void removeProductByID(LinkedList<Product> productLL, Scanner sc) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("REMOVE PRODUCT BY ID (type 'quit' to stop)");
        System.out.println(THIN_LINE);
                
        while (true){
            if (productLL.isEmpty()) {
                System.out.println("Inventory is empty!");
                break;
            }
            System.out.print("Enter product ID to remove: ");
            String searchID = sc.nextLine().trim();
            
            if(searchID.equalsIgnoreCase("quit")) break;
            
            LinkedList<Product> copyLL = copyLinkedList(productLL);
            productLL.clear();
            Product removed = null;
            
            while(!copyLL.isEmpty()){
                Product p = copyLL.removeFirst();
                if(removed == null && p.getProductID().equalsIgnoreCase(searchID)){
                    removed = p;
                    continue;
                }
                productLL.addLast(p);
            }
            
            if(removed == null){
                System.out.printf("FAILED : %-10s | Product ID not found in inventory.\n", searchID);
                continue;
            }
            System.out.printf("REMOVED: %-10S | %-30s | Removed from inventory. \n",
                removed.getProductID(),
                removed.getProductName()
            );
        }
    }
    static void searchProductID(LinkedList<Product> productLL, Scanner sc) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("SEARCH BY PRODUCT ID (type 'quit' to stop)");
        System.out.println(THIN_LINE);
        
        while(true){
            System.out.print("\nEnter Product ID to search: ");
            String searchID = sc.nextLine();
            if(searchID.equalsIgnoreCase("quit")) break;
    
            LinkedList<Product> copyLL = copyLinkedList(productLL);
            boolean found = false;
            
            while (!copyLL.isEmpty()) {
                Product p = copyLL.removeFirst();
                if (p.getProductID().equalsIgnoreCase(searchID)) {
                    System.out.println("\n" + LINE);
                    System.out.println("PRODUCT FOUND");
                    System.out.println(THIN_LINE);
                    System.out.println(p.toString());
                    System.out.println(LINE);
                    found = true;
                    break;
                }
            }
            if (!found) {
                System.out.println("\nProduct ID " + searchID + " not found!");
            }
        }
    }
    static void searchCategoryCode(LinkedList<Product> productLL, Scanner sc) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("SEARCH BY CATEGORY CODE (type 'quit' to stop)");
        System.out.println(THIN_LINE);
        
        while(true){
            System.out.print("\nEnter Category Code to search: ");
            String searchCode = sc.nextLine();
            if(searchCode.equalsIgnoreCase("quit")) break;
            
            LinkedList<Product> copyLL = copyLinkedList(productLL);
    
            boolean found = false;
    
            System.out.println("\n" + LINE);
            System.out.printf("CATEGORY: %s%n", searchCode);
            System.out.println(LINE);
            System.out.printf("%-12s | %-38s | %-15s | %12s | %10s%n",
                            "Product ID", "Product Name", "Category Code", "Price (RM)", "Quantity");
            System.out.println(THIN_LINE);
    
            while (!copyLL.isEmpty()) {
                Product p = copyLL.removeFirst();
                if (p.getCategoryCode().equalsIgnoreCase(searchCode)) {
                    System.out.printf("%-12s | %-38s | %-15s | %-12.2f | %-10d\n",
                        p.getProductID(),
                        p.getProductName(),
                        p.getCategoryCode(),
                        p.getUnitPrice(),
                        p.getQtyOnHand());
                    found = true;
                }
            }
            if (!found) {
                System.out.print(" No products found in this Category" + searchCode);
            }
            System.out.println(LINE);
        }
    }
    static void updateProduct(LinkedList<Product> productLL, Scanner sc) {
        System.out.println("\n" + THIN_LINE);
        System.out.println("UPDATE PRODUCT (type 'quit' to stop)");
        System.out.println(THIN_LINE);
        while(true) {
            System.out.print("\nEnter Product ID to update: ");
            String targetID = sc.nextLine().trim();
            if (targetID.equalsIgnoreCase("quit")) break;
    
            LinkedList<Product> copyLL = copyLinkedList(productLL);
            boolean found = false;
            
            // 1. Traverse the original list using removeFirst()
            while (copyLL.peekFirst() != null)
            {
                Product p = copyLL.removeFirst();
    
                // 2. Check if this is the product we want
                if (p.getProductID().equalsIgnoreCase(targetID)) {
                    found = true;
                    System.out.println("\nProduct found!");
                    System.out.println(p.toString());
        
                    // 3. Let the user choose what to update
                    System.out.println("\nWhat would you like to update?");
                    System.out.println("1. Unit Price");
                    System.out.println("2. Quantity on Hand");
                    System.out.println("3. Both");
                    System.out.print("Enter choice (1-3): ");
                    int choice = sc.nextInt();
                    sc.nextLine(); 
    
                    if (choice == 1 || choice == 3) {
                        System.out.print("Enter new Unit Price: RM");
                        double newPrice = sc.nextDouble();
                        sc.nextLine(); 
                        p.setUnitPrice(newPrice);
                    }
    
                    if (choice == 2 || choice == 3) {
                        System.out.print("Enter new Quantity on Hand: ");
                        int newQty = sc.nextInt();
                        sc.nextLine(); 
                        p.setQtyOnHand(newQty);
                    }
                    System.out.println("\nProduct updated successfully!");
                }
            }
            
            if (!found) {
                System.out.println("\nProduct with ID '" + targetID + "' not found.");
            }
   
        }
    }

    // Helper util
    static LinkedList<Product> copyLinkedList(LinkedList<Product> productLL) {
        LinkedList<Product> tempLL = new LinkedList<Product>();
        LinkedList<Product> copyLL = new LinkedList<Product>();
        while (productLL.peekFirst() != null) {
            Product p = productLL.removeFirst();
            copyLL.addLast(p);
            tempLL.addLast(p);
        }
        while (tempLL.peekFirst() != null) {
            Product p = tempLL.removeFirst();
            productLL.addLast(p);
        }
        return copyLL;
    }

    // Overload 1: Search product ID
    static Product searchAttribute(LinkedList<Product> productLL, String searchValue) {
        LinkedList<Product> copyLL = copyLinkedList(productLL);
        while(!copyLL.isEmpty()) {
            Product p = copyLL.removeFirst();
            if (p.getProductID().equalsIgnoreCase(searchValue)){
                return p;
            }
        }
        return null;
    }
    // Overload 2: Search category code
    static LinkedList<Product> searchAttribute(LinkedList<Product> productLL, String searchValue, boolean byCategory) {
        LinkedList<Product> copyLL = copyLinkedList(productLL);
        LinkedList<Product> resultLL = new LinkedList<Product>();
        while(!copyLL.isEmpty()) {
            Product p = copyLL.removeFirst();
            if(p.getCategoryCode().equalsIgnoreCase(searchValue)){
                resultLL.addLast(p);
            }
        }
        return resultLL;
    }
    
    // File Processing
    static void readDataFile(LinkedList<Product> productLL) throws Exception{
        BufferedReader br = null;
        br = new BufferedReader(new FileReader(inputFile));
        String data;
        
        while ((data = br.readLine()) != null){
            StringTokenizer st = new StringTokenizer(data.trim(), ";");
            if (!st.hasMoreTokens()) continue;

            String pID = st.nextToken().trim();
            String pName = st.nextToken().trim();
            String pCode = st.nextToken().trim();
            double pPrice = Double.parseDouble(st.nextToken().trim());
            int pQty = Integer.parseInt(st.nextToken().trim());

            Product prod = new Product(pID, pName, pCode, pPrice, pQty);
            productLL.addLast(prod);
        }
        br.close();
    }
    static void writeDataFile(LinkedList<Product> productLL) throws IOException{
        BufferedWriter bw = new BufferedWriter(new FileWriter(inputFile));
        LinkedList<Product> copyLL = copyLinkedList(productLL);
        while (copyLL.peekFirst() != null) {
            Product p = copyLL.removeFirst();
            StringBuilder line = new StringBuilder(); // Class to split inputs

            line.append(p.getProductID()).append(";");
            line.append(p.getProductName()).append(";");
            line.append(p.getCategoryCode()).append(";");
            line.append(p.getUnitPrice()).append(";");
            line.append(p.getQtyOnHand()).append(";");
            
            bw.write(line.toString());
            bw.newLine();
        }
        bw.close();
        System.out.println("Data file is stored in ProductList.txt");
    }
}
