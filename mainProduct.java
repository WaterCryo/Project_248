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
public class mainProduct{
    public static void main(String[] args){
        LinkedList<Product> productLL = new LinkedList<Product>();
        Queue<Product> productQ = new LinkedList<Product>();
        int productCount = 0;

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
            System.out.println("Creating new data file");
        } else {
            try {
                productCount = readDataFile(productLL, productCount);
                System.out.println("Succesfully read data file");
            } catch (Exception e) {
                System.out.println("Error reading data file: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        

        // Display details
        LinkedList<Product> tempLL = new LinkedList<Product>();
        while (productLL.peekFirst() != null) {
            Product p = productLL.removeFirst();
            System.out.println(p.toString() + "\n");
            
            tempLL.addLast(p);
        }
        
        while (tempLL.peekFirst() != null) {
            Product p = tempLL.removeFirst();
            productLL.addFirst(p);
        }
        System.out.println(productCount);
        

        try {
            writeDataFile(productLL);
        } catch (IOException e){
            System.out.println("\nError writing data file: " + e.getMessage());
        }
    }

    static void addProduct(LinkedList<Product> productLL) throws Exception{
        Scanner sc = new Scanner(System.in);
    }
    static int readDataFile(LinkedList<Product> productLL, int count) throws Exception{
        BufferedReader br = null;
        br = new BufferedReader(new FileReader("ProductList.txt"));
        String data;
        
        while ((data = br.readLine()) != null){
            StringTokenizer st = new StringTokenizer(data, ";");

            String pID = st.nextToken();
            String pName = st.nextToken();
            String pCode = st.nextToken();
            double pPrice = Double.parseDouble(st.nextToken());
            int pQty = Integer.parseInt(st.nextToken());

            Product prod = new Product(pID, pName, pCode, pPrice, pQty);
            productLL.addLast(prod);

            count++;
        }
        br.close();
        return count;
    }
    static void writeDataFile(LinkedList<Product> productLL) throws IOException{
        BufferedWriter bw = new BufferedWriter(new FileWriter("ProductList.txt"));
        while (productLL.peekFirst() != null) {
            Product p = productLL.removeFirst();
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
