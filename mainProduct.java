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
        Scanner sc = new Scanner(System.in);
        LinkedList<Product> productLL = new LinkedList<Product>();
        BufferedReader br = null;
        
        try {
            br = new BufferedReader(new FileReader("ProductList.txt"));
            String data;
            while ((data = br.readLine()) != null){
                StringTokenizer st = new StringTokenizer(data, ";");

                String pID = st.nextToken();
                String pName = st.nextToken();
                char pCode = st.nextToken().charAt(0);
                double pPrice = Double.parseDouble(st.nextToken());
                int pQty = Integer.parseInt(st.nextToken());

                Product prod = new Product(pID, pName, pCode, pPrice, pQty);
                productLL.addLast(prod);
            }
        } catch (FileNotFoundException e) {
            System.out.println("File does not exist!");
        } catch (IOException e){
            System.out.println("Error reading file!");
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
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

        

        
    }
}
