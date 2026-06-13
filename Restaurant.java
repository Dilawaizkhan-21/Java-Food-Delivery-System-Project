package fooddelivery;

public class Restaurant {
    private String restaurantId;
    private String name;
    private String location;
    private double rating;
    private Food[] menu;
    
    public Restaurant(String restaurantId, String name, String location, double rating, Food[] menu) {
        this.restaurantId = restaurantId;
        this.name = name;
        this.location = location;
        this.rating = rating;
        this.menu = menu;
    }
    
    public String getRestaurantId() { return restaurantId; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public double getRating() { return rating; }
    public Food[] getMenu() { return menu; }
}