public class Product{
    private String productID;
    private String productName;
    private String categoryCode;
    private double unitPrice;
    private int qtyOnHand;

    // Default
    public Product(){
        productID = null;
        productName = null;
        categoryCode = null;
        unitPrice = 0.0;
        qtyOnHand = 0;
    }

    // Normal
    public Product(String id, String name, String code, double price, int qty) {
        productID = id;
        productName = name;
        categoryCode = code;
        unitPrice = price;
        qtyOnHand = qty;
    }
    
    // Mutators
    public void setProductID(String id){
        productID = id;
    }
    public void setProductName(String name){
        productName = name;
    }
    public void setCategoryCode(String code){
        categoryCode = code;
    }
    public void setUnitPrice(double price){
        unitPrice = price;
    }
    public void setQtyOnHand(int qty){
        qtyOnHand = qty;
    }

    // Accessors
    public String getProductID(){return productID;}
    public String getProductName(){return productName;}
    public String getCategoryCode(){return categoryCode;}
    public double getUnitPrice(){return unitPrice;}
    public int getQtyOnHand(){return qtyOnHand;}

    public String getStockStatus(int threshold) {
        if (qtyOnHand == 0) {
            return "OUT OF STOCK";
        } else if (qtyOnHand < threshold) {
            return  "LOW STOCK";
        } return "OK";
    }

    public boolean isLowStock(int threshold) {
        return qtyOnHand < threshold;
    }

    public double calcProductPrice(){
        return qtyOnHand*unitPrice;
    }

    public String toString(){
        return "Product ID: " + productID +
                "\nProduct Name: " + productName +
                "\nCategory Code: " + categoryCode +
                "\nPrice per Unit: RM" + unitPrice + 
                "\nQuantity on Hand: " + qtyOnHand;
    }
}