package fooddelivery;

public class Order {
    private String orderId;
    private Customer customer;
    private Restaurant restaurant;
    private Food[] items;
    private int itemCount;
    private double totalPrice;
    private String status;
    private DeliveryPerson deliveryPerson;
    
    public Order(String orderId, Customer customer, Restaurant restaurant) {
        this.orderId = orderId;
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = new Food[10];
        this.itemCount = 0;
        this.totalPrice = 0;
        this.status = "Pending";
        this.deliveryPerson = null;
    }
    
    public void addItem(Food food) {
        if (itemCount < items.length) {
            items[itemCount] = food;
            totalPrice += food.getPrice();
            itemCount++;
        }
    }
    
    public String getOrderId() { return orderId; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public void setDeliveryPerson(DeliveryPerson deliveryPerson) { this.deliveryPerson = deliveryPerson; }
    public DeliveryPerson getDeliveryPerson() { return deliveryPerson; }
    public Customer getCustomer() { return customer; }
    public Restaurant getRestaurant() { return restaurant; }
    public Food[] getItems() { return items; }
    public int getItemCount() { return itemCount; }
}