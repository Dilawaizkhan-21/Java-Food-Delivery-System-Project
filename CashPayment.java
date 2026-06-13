// CashPayment.java
package fooddelivery;

public class CashPayment implements Payment {
    private String paymentReference;
    
    public CashPayment() {
        this.paymentReference = "CASH" + System.currentTimeMillis();
    }
    
    // Polymorphism - Interface ka method implement kiya
    @Override
    public void processPayment(double amount) {
        if (verifyPayment()) {
            System.out.println("💵 Cash payment received!");
            System.out.println("Amount: Rs. " + amount);
            System.out.println("Reference: " + paymentReference);
            System.out.println("✓ Payment recorded!");
        }
    }
    
    @Override
    public boolean verifyPayment() {
        return true; // Cash always valid
    }
}