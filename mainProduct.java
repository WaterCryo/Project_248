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
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        LinkedList<Product> productLL = new LinkedList<Product>();
        Queue<Product> productQ = new LinkedList<Product>();

        boolean fileExists = true;
        try {
            FileReader testReader = new FileReader("ProductList.txt");
            testReader.close();
        } catch (FileNotFoundException e){
            fileExists = false;
        } catch (IOException e) {
            System.out.println("Error closing file: " + e.getMessage());
        }
 
        if (!fileExists) {
            //System.out.println("Creating new data file");
            addProduct(productQ, sc);
            dequeueIncomingProduct(productLL, productQ);
            //System.out.println("Products has been inserted!");
        } else {
            try {
                readDataFile(productLL);
                //System.out.println("Succesfully read data file");
            } catch (Exception e) {
                System.out.println("Error reading data file: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        displayProduct(productLL);
        
        System.out.print("Enter new product? (Yes/No): ");
        String option = sc.nextLine();
        if(option.equalsIgnoreCase("Yes")) {
            addProduct(productQ, sc);
            dequeueIncomingProduct(productLL, productQ);
        }

        System.out.print("Remove existing product? (Yes/No): ");
        option = sc.nextLine();
        if(option.equalsIgnoreCase("Yes")) {
            removeProductByID(productLL, sc);
        }
        
        System.out.print("Search existing product? (Yes/No): ");
        option = sc.nextLine();
        if(option.equalsIgnoreCase("Yes")) {
            System.out.print("Search by productID or categoryCode?: ");
            option = sc.nextLine();
            if(option.equalsIgnoreCase("productid")) {
                searchProductID(productLL, sc);
            } else if(option.equalsIgnoreCase("categorycode")) {
                searchCategoryCode(productLL, sc);
            }
        }
        
        
        

        // Display details
        // displayProduct(productLL);
        displayReport(productLL);

        /*try {
            writeDataFile(productLL);
        } catch (IOException e){
            System.out.println("\nError writing data file: " + e.getMessage());
            }*/
    }

    static void dequeueIncomingProduct(LinkedList<Product> productLL, Queue<Product> productQ){
        while (!productQ.isEmpty()){
            Product p = productQ.remove();
            productLL.addLast(p);
        }
    }
    static void displayProduct(LinkedList<Product> productLL){
        System.out.println("=====================================================================================================");
        System.out.printf("%-12s | %-36s | %-15s | %-12s | %-10s\n", "Product ID", "Product Name", "Category Code", "Price (RM)", "Quantity");
        System.out.println("=====================================================================================================");
        
        LinkedList<Product> copyLL = copyLinkedList(productLL);
        while (copyLL.peekFirst() != null) {
            Product p = copyLL.removeFirst();
            System.out.printf("%-12s | %-36s | %-15s | %-12.2f | %-10d\n", 
                p.getProductID(), 
                p.getProductName(), 
                p.getCategoryCode(), 
                p.getUnitPrice(), 
                p.getQtyOnHand());
        }
        System.out.println("=====================================================================================================");
    }
    static void displayReport(LinkedList<Product> productLL){
        DecimalFormat df = new DecimalFormat("#,##0.00");
        LinkedList<Product> copyLL = copyLinkedList(productLL);
        LinkedList<Product> lowStockLL = new LinkedList<Product>();

        int lowStockThreshold = 50;
        double totalInventoryValue = 0;
        
        System.out.println("\n\n\n=====================================================================================================");
        System.out.printf("%-12s | %-36s | %8s | %24s | %-10s\n", "Product ID", "Product Name", "Stock", "Total Product Price (RM)", "Status");
        System.out.println("=====================================================================================================");
        
        while (copyLL.peekFirst() != null){
            Product p = copyLL.removeFirst();
            double price = p.calcProductPrice();
            totalInventoryValue += price;
            String status = p.getStockStatus(lowStockThreshold);
            
            System.out.printf("%-12s | %-36s | %8d | %24s | %-10s\n",
                p.getProductID(), 
                p.getProductName(), 
                p.getQtyOnHand(),
                df.format(price),
                status);
            
            if (p.isLowStock(lowStockThreshold)) {
                lowStockLL.addLast(p);
            }
        }
        System.out.println("=====================================================================================================");
        System.out.printf("Total Inventory Value                                          | %24s |\n", "RM" + df.format(totalInventoryValue));
        System.out.println("=====================================================================================================");

        if (!lowStockLL.isEmpty()) {
            System.out.println("\nLOW-STOCK ALERT (Below " + lowStockThreshold + " units):");
            while (!lowStockLL.isEmpty()) {
                Product p = lowStockLL.removeFirst();
                System.out.printf("- %-8s | %-36s (Remaining: %d)\n", p.getProductID(), p.getProductName(), p.getQtyOnHand());
            }
        }
    }
    static void addProduct(Queue<Product> productQ, Scanner sc){
        System.out.println("Type quit to quit");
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
    static void removeProductByID(LinkedList<Product> productLL, Scanner sc){
        System.out.println("\nType quit to quit");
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
        System.out.println("\nType quit to quit");
        while(true){
            System.out.print("\nEnter Product ID to search: ");
            String searchID = sc.nextLine();
            if(searchID.equalsIgnoreCase("quit")) break;
    
            LinkedList<Product> copyLL = copyLinkedList(productLL);
            boolean found = false;
            
            while (!copyLL.isEmpty()) {
                Product p = copyLL.removeFirst();
                if (p.getProductID().equalsIgnoreCase(searchID)) {
                    System.out.println("\nProduct Found!");
                    System.out.println("==============================================");
                    System.out.println(p.toString());
                    System.out.println("==============================================");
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
        System.out.println("\nType quit to quit");
        while(true){
            System.out.print("\nEnter Category Code to search: ");
            String searchCode = sc.nextLine();
            if(searchCode.equalsIgnoreCase("quit")) break;
            
            LinkedList<Product> copyLL = copyLinkedList(productLL);
    
            boolean found = false;
    
            System.out.println("\nProduct Category : " + searchCode);
            System.out.println("=====================================================================================================");
            System.out.printf("%-12s | %-36s | %-15s | %-12s | %-10s\n",
                            "Product ID", "Product Name", "Category Code", "Price (RM)", "Quantity");
            System.out.println("=====================================================================================================");
    
            while (!copyLL.isEmpty()) {
                Product p = copyLL.removeFirst();
                if (p.getCategoryCode().equalsIgnoreCase(searchCode)) {
                    System.out.printf("%-12s | %-36s | %-15s | %-12.2f | %-10d\n",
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
        }
    }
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
    static void readDataFile(LinkedList<Product> productLL) throws Exception{
        BufferedReader br = null;
        br = new BufferedReader(new FileReader("ProductList.txt"));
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
        BufferedWriter bw = new BufferedWriter(new FileWriter("ProductList.txt"));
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
