package villagerentals;

import villagerentals.model.Category;
import villagerentals.model.Customer;
import villagerentals.model.Equipment;
import villagerentals.model.Rental;
import villagerentals.repository.FileRepository;
import villagerentals.service.CustomerService;
import villagerentals.service.InventoryService;
import villagerentals.service.RentalService;
import villagerentals.ui.ConsoleUI;

import java.io.IOException;
import java.util.List;

/**
 * Entry point for the Village Rentals prototype.
 */
public class Main {
    public static void main(String[] args) {
        try {
            String dataDirectory = "data";
            FileRepository repository = new FileRepository(dataDirectory);
            repository.initializeDataFiles();

            List<Category> categories = repository.loadCategories();
            List<Equipment> equipmentList = repository.loadEquipment();
            List<Customer> customers = repository.loadCustomers();
            List<Rental> rentals = repository.loadRentals();

            InventoryService inventoryService = new InventoryService(repository, categories, equipmentList);
            CustomerService customerService = new CustomerService(repository, customers);
            RentalService rentalService = new RentalService(repository, rentals, customerService, inventoryService);

            ConsoleUI consoleUI = new ConsoleUI(inventoryService, customerService, rentalService);
            consoleUI.start();
        } catch (IOException ex) {
            System.out.println("Unable to start the application: " + ex.getMessage());
        }
    }
}
