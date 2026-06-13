package fooddelivery;

public class Customer extends User {
    private double accountBalance;
    private Order currentOrder;
    
    public Customer(String userId, String name, String email, String phone, String password, String address, double accountBalance) {
        super(userId, name, email, phone, password, address);
        this.accountBalance = accountBalance;
        this.currentOrder = null;
    }
    
    @Override
    public void displayProfile() {
        // Override in GUI
    }
    
    @Override
    public void displayRole() {
        // Override in GUI
    }
    
    public void orderFood(Restaurant restaurant, Food[] foods) {
        Order order = new Order("ORD" + System.currentTimeMillis(), this, restaurant);
        for (Food food : foods) {
            if (food != null) {
                order.addItem(food);
            }
        }
        this.currentOrder = order;
    }
    
    public void pay(Payment payment) {
        if (currentOrder != null) {
            double amount = currentOrder.getTotalPrice();
            if (accountBalance >= amount) {
                payment.processPayment(amount);
                accountBalance -= amount;
                currentOrder.setStatus("Confirmed");
            }
        }
    }
    
    // Getters
    public double getBalance() { return accountBalance; }
    public Order getCurrentOrder() { return currentOrder; }
    public void addFunds(double amount) { accountBalance += amount; }
}