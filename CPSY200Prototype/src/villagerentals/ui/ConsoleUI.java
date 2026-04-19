package villagerentals.ui;

import villagerentals.model.Category;
import villagerentals.model.Customer;
import villagerentals.model.Equipment;
import villagerentals.model.EquipmentStatus;
import villagerentals.model.Rental;
import villagerentals.service.CustomerService;
import villagerentals.service.InventoryService;
import villagerentals.service.RentalService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Simple console-based prototype UI for Eclipse/Java SE 1.8.
 */
public class ConsoleUI {
    private final InventoryService inventoryService;
    private final CustomerService customerService;
    private final RentalService rentalService;
    private final Scanner scanner;

    public ConsoleUI(InventoryService inventoryService, CustomerService customerService, RentalService rentalService) {
        this.inventoryService = inventoryService;
        this.customerService = customerService;
        this.rentalService = rentalService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int option = readInt("Select an option: ");

            try {
                switch (option) {
                    case 1:
                        displayEquipment();
                        break;
                    case 2:
                        addEquipment();
                        break;
                    case 3:
                        removeEquipment();
                        break;
                    case 4:
                        setEquipmentAvailable();
                        break;
                    case 5:
                        displayCustomers();
                        break;
                    case 6:
                        addCustomer();
                        break;
                    case 7:
                        updateCustomer();
                        break;
                    case 8:
                        createRental();
                        break;
                    case 9:
                        returnRental();
                        break;
                    case 10:
                        displayRentals();
                        break;
                    case 11:
                        addCategory();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Exiting Village Rentals Prototype.");
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            } catch (IOException ex) {
                System.out.println("File error: " + ex.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== Village Rentals Prototype =====");
        System.out.println("1. Display all equipment");
        System.out.println("2. Add equipment");
        System.out.println("3. Remove equipment from inventory");
        System.out.println("4. Manually set equipment to AVAILABLE");
        System.out.println("5. Display all clients");
        System.out.println("6. Add new client");
        System.out.println("7. Update existing client");
        System.out.println("8. Process rental");
        System.out.println("9. Return rental");
        System.out.println("10. Display all rentals");
        System.out.println("11. Add category");
        System.out.println("0. Exit");
    }

    private void displayEquipment() {
        System.out.println();
        System.out.println("----- Equipment -----");
        List<Equipment> equipmentList = inventoryService.getAllEquipment();
        for (Equipment equipment : equipmentList) {
            System.out.println(equipment);
        }
    }

    private void addEquipment() throws IOException {
        System.out.println();
        System.out.println("----- Add Equipment -----");
        displayCategories();
        int equipmentId = readInt("Equipment ID: ");
        int categoryId = readInt("Category ID: ");
        String name = readLine("Name: ");
        String description = readLine("Description: ");
        double dailyRate = readDouble("Daily rate: ");

        inventoryService.addEquipment(equipmentId, categoryId, name, description, dailyRate);
        System.out.println("Equipment added successfully.");
    }

    private void removeEquipment() throws IOException {
        System.out.println();
        System.out.println("----- Remove Equipment From Inventory -----");
        int equipmentId = readInt("Equipment ID: ");
        System.out.println("1. SOLD");
        System.out.println("2. DAMAGED_FOR_PARTS");
        int option = readInt("Choose removal status: ");
        EquipmentStatus status = (option == 1) ? EquipmentStatus.SOLD : EquipmentStatus.DAMAGED_FOR_PARTS;

        inventoryService.removeEquipment(equipmentId, status);
        System.out.println("Equipment status updated successfully.");
    }

    private void setEquipmentAvailable() throws IOException {
        System.out.println();
        System.out.println("----- Manually Set Equipment To AVAILABLE -----");
        int equipmentId = readInt("Equipment ID: ");
        inventoryService.setEquipmentAvailable(equipmentId);
        System.out.println("Equipment is now AVAILABLE.");
    }

    private void displayCustomers() {
        System.out.println();
        System.out.println("----- Clients -----");
        List<Customer> customers = customerService.getAllCustomers();
        for (Customer customer : customers) {
            System.out.println(customer);
        }
    }

    private void addCustomer() throws IOException {
        System.out.println();
        System.out.println("----- Add Client -----");
        int customerId = readInt("Customer ID: ");
        String lastName = readLine("Last name: ");
        String firstName = readLine("First name: ");
        String phone = readLine("Phone: ");
        String email = readLine("Email: ");

        customerService.addCustomer(customerId, lastName, firstName, phone, email);
        System.out.println("Client added successfully.");
    }

    private void updateCustomer() throws IOException {
        System.out.println();
        System.out.println("----- Update Existing Client -----");
        int customerId = readInt("Customer ID: ");
        Customer current = customerService.findCustomerById(customerId);
        if (current == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        System.out.println("Leave text blank to keep current value.");
        String lastName = readOptionalLine("Last name [" + current.getLastName() + "]: ", current.getLastName());
        String firstName = readOptionalLine("First name [" + current.getFirstName() + "]: ", current.getFirstName());
        String phone = readOptionalLine("Phone [" + current.getContactPhone() + "]: ", current.getContactPhone());
        String email = readOptionalLine("Email [" + current.getEmail() + "]: ", current.getEmail());

        String bannedText = readOptionalLine("Banned (true/false) [" + current.isBanned() + "]: ",
                String.valueOf(current.isBanned()));
        String discountText = readOptionalLine("Discount rate 0.00 to 1.00 [" + current.getDiscountRate() + "]: ",
                String.valueOf(current.getDiscountRate()));

        boolean banned = Boolean.parseBoolean(bannedText);
        double discountRate = Double.parseDouble(discountText);

        customerService.updateCustomer(customerId, lastName, firstName, phone, email, banned, discountRate);
        System.out.println("Client updated successfully.");
    }

    private void createRental() throws IOException {
        System.out.println();
        System.out.println("----- Process Rental -----");
        int rentalId = readInt("Rental ID: ");
        int customerId = readInt("Customer ID: ");
        int equipmentId = readInt("Equipment ID: ");
        LocalDate rentalDate = readDate("Rental date (yyyy-MM-dd): ");
        LocalDate returnDate = readDate("Return date (yyyy-MM-dd): ");

        Rental rental = rentalService.createRental(rentalId, customerId, equipmentId, rentalDate, returnDate);
        System.out.println("Rental created successfully.");
        System.out.println(rental);
    }

    private void returnRental() throws IOException {
        System.out.println();
        System.out.println("----- Return Rental -----");
        int rentalId = readInt("Rental ID: ");
        rentalService.returnRental(rentalId);
        System.out.println("Rental returned successfully. Equipment set to AVAILABLE.");
    }

    private void displayRentals() {
        System.out.println();
        System.out.println("----- Rentals -----");
        List<Rental> rentals = rentalService.getAllRentals();
        for (Rental rental : rentals) {
            System.out.println(rental);
        }
    }

    private void addCategory() throws IOException {
        System.out.println();
        System.out.println("----- Add Category -----");
        int categoryId = readInt("Category ID: ");
        String name = readLine("Category name: ");
        inventoryService.addCategory(categoryId, name);
        System.out.println("Category added successfully.");
    }

    private void displayCategories() {
        System.out.println("Available categories:");
        for (Category category : inventoryService.getAllCategories()) {
            System.out.println(category);
        }
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid decimal number.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return LocalDate.parse(scanner.nextLine().trim());
            } catch (DateTimeParseException ex) {
                System.out.println("Please enter a valid date in yyyy-MM-dd format.");
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String readOptionalLine(String prompt, String defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }
}
