package fooddelivery;

public class DeliveryPerson extends User {
    private double rating;
    private int deliveries;
    private boolean available;
    private double earnings;
    
    public DeliveryPerson(String userId, String name, String email, String phone, String password, String address) {
        super(userId, name, email, phone, password, address);
        this.rating = 5.0;
        this.deliveries = 0;
        this.available = true;
        this.earnings = 0;
    }
    
    @Override
    public void displayProfile() {
        // Override in GUI
    }
    
    @Override
    public void displayRole() {
        // Override in GUI
    }
    
    public void acceptOrder(Order order) {
        if (available) {
            order.setDeliveryPerson(this);
            order.setStatus("Out for Delivery");
            available = false;
        }
    }
    
    public void completeDelivery(Order order, double deliveryFee) {
        order.setStatus("Delivered");
        deliveries++;
        earnings += deliveryFee;
        available = true;
    }
    
    // Getters
    public double getRating() { return rating; }
    public int getDeliveries() { return deliveries; }
    public boolean isAvailable() { return available; }
    public double getEarnings() { return earnings; }
}