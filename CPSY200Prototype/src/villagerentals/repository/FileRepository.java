package villagerentals.repository;

import villagerentals.model.Category;
import villagerentals.model.Customer;
import villagerentals.model.Equipment;
import villagerentals.model.EquipmentStatus;
import villagerentals.model.Rental;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles loading and saving application data to CSV files.
 */
public class FileRepository {
    private final File dataDirectory;

    public FileRepository(String dataDirectoryPath) {
        this.dataDirectory = new File(dataDirectoryPath);
    }

    public void initializeDataFiles() throws IOException {
        if (!dataDirectory.exists()) {
            dataDirectory.mkdirs();
        }

        createIfMissing("categories.csv",
                "category_id,name\n" +
                "10,Power tools\n" +
                "20,Yard equipment\n" +
                "30,Compressors\n" +
                "40,Generators\n" +
                "50,Air Tools\n");

        createIfMissing("equipment.csv",
                "equipment_id,category_id,name,description,daily_rate,status\n" +
                "101,10,Hammer drill,Powerful drill for concrete and masonry,25.99,AVAILABLE\n" +
                "201,20,Chainsaw,Gas-powered chainsaw for cutting wood,49.99,AVAILABLE\n" +
                "202,20,Lawn mower,Self-propelled lawn mower with mulching function,19.99,AVAILABLE\n" +
                "301,30,Small Compressor,5 Gallon Compressor-Portable,14.99,AVAILABLE\n" +
                "501,50,Brad Nailer,Brad Nailer. Requires 3/4 to 1 1/2 Brad Nails,10.99,AVAILABLE\n");

        createIfMissing("customers.csv",
                "customer_id,last_name,first_name,contact_phone,email,banned,discount_rate\n" +
                "1001,Doe,John,(555) 555-1212,jd@sample.net,false,0.00\n" +
                "1002,Smith,Jane,(555) 555-3434,js@live.com,false,0.00\n" +
                "1003,Lee,Michael,(555) 555-5656,ml@sample.net,false,0.00\n");

        createIfMissing("rentals.csv",
                "rental_id,created_date,customer_id,equipment_id,rental_date,return_date,cost,returned\n" +
                "1000,2024-02-15,1001,201,2024-02-20,2024-02-23,149.97,true\n" +
                "1001,2024-02-16,1002,501,2024-02-21,2024-02-25,43.96,true\n");
    }

    private void createIfMissing(String fileName, String defaultContents) throws IOException {
        File file = new File(dataDirectory, fileName);
        if (!file.exists()) {
            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            writer.write(defaultContents);
            writer.close();
        }
    }

    public List<Category> loadCategories() throws IOException {
        List<Category> categories = new ArrayList<Category>();
        BufferedReader reader = new BufferedReader(new FileReader(new File(dataDirectory, "categories.csv")));
        String line = reader.readLine();
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] parts = CsvUtils.parseLine(line);
            categories.add(new Category(Integer.parseInt(parts[0]), parts[1]));
        }
        reader.close();
        return categories;
    }

    public List<Equipment> loadEquipment() throws IOException {
        List<Equipment> equipmentList = new ArrayList<Equipment>();
        BufferedReader reader = new BufferedReader(new FileReader(new File(dataDirectory, "equipment.csv")));
        String line = reader.readLine();
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] parts = CsvUtils.parseLine(line);
            equipmentList.add(new Equipment(
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]),
                    parts[2],
                    parts[3],
                    Double.parseDouble(parts[4]),
                    EquipmentStatus.valueOf(parts[5])
            ));
        }
        reader.close();
        return equipmentList;
    }

    public List<Customer> loadCustomers() throws IOException {
        List<Customer> customers = new ArrayList<Customer>();
        BufferedReader reader = new BufferedReader(new FileReader(new File(dataDirectory, "customers.csv")));
        String line = reader.readLine();
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] parts = CsvUtils.parseLine(line);
            customers.add(new Customer(
                    Integer.parseInt(parts[0]),
                    parts[1],
                    parts[2],
                    parts[3],
                    parts[4],
                    Boolean.parseBoolean(parts[5]),
                    Double.parseDouble(parts[6])
            ));
        }
        reader.close();
        return customers;
    }

    public List<Rental> loadRentals() throws IOException {
        List<Rental> rentals = new ArrayList<Rental>();
        BufferedReader reader = new BufferedReader(new FileReader(new File(dataDirectory, "rentals.csv")));
        String line = reader.readLine();
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] parts = CsvUtils.parseLine(line);
            rentals.add(new Rental(
                    Integer.parseInt(parts[0]),
                    LocalDate.parse(parts[1]),
                    Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3]),
                    LocalDate.parse(parts[4]),
                    LocalDate.parse(parts[5]),
                    Double.parseDouble(parts[6]),
                    Boolean.parseBoolean(parts[7])
            ));
        }
        reader.close();
        return rentals;
    }

    public void saveCategories(List<Category> categories) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(new File(dataDirectory, "categories.csv")));
        writer.write("category_id,name\n");
        for (Category category : categories) {
            writer.write(category.getCategoryId() + "," + CsvUtils.escape(category.getName()) + "\n");
        }
        writer.close();
    }

    public void saveEquipment(List<Equipment> equipmentList) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(new File(dataDirectory, "equipment.csv")));
        writer.write("equipment_id,category_id,name,description,daily_rate,status\n");
        for (Equipment equipment : equipmentList) {
            writer.write(equipment.getEquipmentId() + "," +
                    equipment.getCategoryId() + "," +
                    CsvUtils.escape(equipment.getName()) + "," +
                    CsvUtils.escape(equipment.getDescription()) + "," +
                    String.format(java.util.Locale.US, "%.2f", equipment.getDailyRate()) + "," +
                    equipment.getStatus().name() + "\n");
        }
        writer.close();
    }

    public void saveCustomers(List<Customer> customers) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(new File(dataDirectory, "customers.csv")));
        writer.write("customer_id,last_name,first_name,contact_phone,email,banned,discount_rate\n");
        for (Customer customer : customers) {
            writer.write(customer.getCustomerId() + "," +
                    CsvUtils.escape(customer.getLastName()) + "," +
                    CsvUtils.escape(customer.getFirstName()) + "," +
                    CsvUtils.escape(customer.getContactPhone()) + "," +
                    CsvUtils.escape(customer.getEmail()) + "," +
                    customer.isBanned() + "," +
                    String.format(java.util.Locale.US, "%.2f", customer.getDiscountRate()) + "\n");
        }
        writer.close();
    }

    public void saveRentals(List<Rental> rentals) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(new File(dataDirectory, "rentals.csv")));
        writer.write("rental_id,created_date,customer_id,equipment_id,rental_date,return_date,cost,returned\n");
        for (Rental rental : rentals) {
            writer.write(rental.getRentalId() + "," +
                    rental.getCreatedDate() + "," +
                    rental.getCustomerId() + "," +
                    rental.getEquipmentId() + "," +
                    rental.getRentalDate() + "," +
                    rental.getReturnDate() + "," +
                    String.format(java.util.Locale.US, "%.2f", rental.getCost()) + "," +
                    rental.isReturned() + "\n");
        }
        writer.close();
    }
}
