package villagerentals.service;

import villagerentals.model.Customer;
import villagerentals.model.Equipment;
import villagerentals.model.EquipmentStatus;
import villagerentals.model.Rental;
import villagerentals.repository.FileRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Handles rental creation, cost calculation, and return processing.
 */
public class RentalService {
    private final FileRepository repository;
    private final List<Rental> rentals;
    private final CustomerService customerService;
    private final InventoryService inventoryService;

    public RentalService(FileRepository repository, List<Rental> rentals, CustomerService customerService,
                         InventoryService inventoryService) {
        this.repository = repository;
        this.rentals = rentals;
        this.customerService = customerService;
        this.inventoryService = inventoryService;
    }

    public List<Rental> getAllRentals() {
        Collections.sort(rentals, new Comparator<Rental>() {
            @Override
            public int compare(Rental a, Rental b) {
                return Integer.compare(a.getRentalId(), b.getRentalId());
            }
        });
        return rentals;
    }

    public Rental findRentalById(int rentalId) {
        for (Rental rental : rentals) {
            if (rental.getRentalId() == rentalId) {
                return rental;
            }
        }
        return null;
    }

    public Rental createRental(int rentalId, int customerId, int equipmentId, LocalDate rentalDate, LocalDate returnDate)
            throws IOException {
        if (findRentalById(rentalId) != null) {
            throw new IllegalArgumentException("A rental with that ID already exists.");
        }

        Customer customer = customerService.findCustomerById(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found.");
        }
        if (customer.isBanned()) {
            throw new IllegalArgumentException("This customer is banned from renting equipment.");
        }

        Equipment equipment = inventoryService.findEquipmentById(equipmentId);
        if (equipment == null) {
            throw new IllegalArgumentException("Equipment not found.");
        }
        if (equipment.getStatus() != EquipmentStatus.AVAILABLE) {
            throw new IllegalArgumentException("Equipment is not available.");
        }
        if (returnDate.isBefore(rentalDate)) {
            throw new IllegalArgumentException("Return date cannot be before rental date.");
        }

        double cost = calculateRentalCost(equipment.getDailyRate(), rentalDate, returnDate, customer.getDiscountRate());
        Rental rental = new Rental(rentalId, LocalDate.now(), customerId, equipmentId, rentalDate, returnDate, cost, false);

        rentals.add(rental);
        equipment.setStatus(EquipmentStatus.RENTED);

        repository.saveRentals(rentals);
        inventoryService.updateEquipmentStatus(equipmentId, EquipmentStatus.RENTED);

        return rental;
    }

    public void returnRental(int rentalId) throws IOException {
        Rental rental = findRentalById(rentalId);
        if (rental == null) {
            throw new IllegalArgumentException("Rental not found.");
        }
        if (rental.isReturned()) {
            throw new IllegalArgumentException("This rental has already been returned.");
        }

        rental.setReturned(true);
        inventoryService.setEquipmentAvailable(rental.getEquipmentId());
        repository.saveRentals(rentals);
    }

    public double calculateRentalCost(double dailyRate, LocalDate rentalDate, LocalDate returnDate, double discountRate) {
        long days = ChronoUnit.DAYS.between(rentalDate, returnDate);
        if (days <= 0) {
            days = 1;
        }
        double subtotal = dailyRate * days;
        return subtotal - (subtotal * discountRate);
    }
}
