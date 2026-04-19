package villagerentals.model;

import java.time.LocalDate;

/**
 * Represents a rental transaction for a single item in the prototype.
 */
public class Rental {
    private int rentalId;
    private LocalDate createdDate;
    private int customerId;
    private int equipmentId;
    private LocalDate rentalDate;
    private LocalDate returnDate;
    private double cost;
    private boolean returned;

    public Rental(int rentalId, LocalDate createdDate, int customerId, int equipmentId,
                  LocalDate rentalDate, LocalDate returnDate, double cost, boolean returned) {
        this.rentalId = rentalId;
        this.createdDate = createdDate;
        this.customerId = customerId;
        this.equipmentId = equipmentId;
        this.rentalDate = rentalDate;
        this.returnDate = returnDate;
        this.cost = cost;
        this.returned = returned;
    }

    public int getRentalId() {
        return rentalId;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public LocalDate getRentalDate() {
        return rentalDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public boolean isReturned() {
        return returned;
    }

    public void setReturned(boolean returned) {
        this.returned = returned;
    }

    @Override
    public String toString() {
        return String.format(
            "Rental{id=%d, createdDate=%s, customerId=%d, equipmentId=%d, rentalDate=%s, returnDate=%s, cost=%.2f, returned=%s}",
            rentalId, createdDate, customerId, equipmentId, rentalDate, returnDate, cost, returned
        );
    }
}
