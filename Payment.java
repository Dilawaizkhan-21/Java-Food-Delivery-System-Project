package fooddelivery;

public interface Payment {
    void processPayment(double amount);
    boolean verifyPayment();
}