package fooddelivery;

public class CreditCardPayment implements Payment {
    private String cardNumber;
    private String cardHolder;
    private String expiryDate;
    
    public CreditCardPayment(String cardNumber, String cardHolder, String expiryDate) {
        this.cardNumber = cardNumber;
        this.cardHolder = cardHolder;
        this.expiryDate = expiryDate;
    }
    
    @Override
    public void processPayment(double amount) {
        if (verifyPayment()) {
            System.out.println("💳 Credit Card Payment: Rs. " + amount);
        }
    }
    
    @Override
    public boolean verifyPayment() {
        return cardNumber.length() == 16;
    }
}