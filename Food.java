package fooddelivery;

public class Food {
    private String foodId;
    private String name;
    private double price;
    private String category;
    
    public Food(String foodId, String name, double price, String category) {
        this.foodId = foodId;
        this.name = name;
        this.price = price;
        this.category = category;
    }
    
    public String getFoodId() { return foodId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
}