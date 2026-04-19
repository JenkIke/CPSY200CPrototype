package villagerentals.model;

/**
 * Represents a customer/client.
 */
public class Customer {
    private int customerId;
    private String lastName;
    private String firstName;
    private String contactPhone;
    private String email;
    private boolean banned;
    private double discountRate;

    public Customer(int customerId, String lastName, String firstName, String contactPhone, String email,
                    boolean banned, double discountRate) {
        this.customerId = customerId;
        this.lastName = lastName;
        this.firstName = firstName;
        this.contactPhone = contactPhone;
        this.email = email;
        this.banned = banned;
        this.discountRate = discountRate;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isBanned() {
        return banned;
    }

    public void setBanned(boolean banned) {
        this.banned = banned;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    public void setDiscountRate(double discountRate) {
        this.discountRate = discountRate;
    }

    @Override
    public String toString() {
        return String.format(
            "Customer{id=%d, lastName='%s', firstName='%s', phone='%s', email='%s', banned=%s, discountRate=%.2f}",
            customerId, lastName, firstName, contactPhone, email, banned, discountRate
        );
    }
}
