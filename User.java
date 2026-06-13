package fooddelivery;

public abstract class User {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String password;
    private String address;
    
    public User(String userId, String name, String email, String phone, String password, String address) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.address = address;
    }
    
    public abstract void displayProfile();
    public abstract void displayRole();
    
    public boolean login(String email, String password) {
        return this.email.equals(email) && this.password.equals(password);
    }
    
    public void updateAddress(String newAddress) {
        this.address = newAddress;
    }
    
    // Getters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public void setPhone(String phone) { this.phone = phone; }
}