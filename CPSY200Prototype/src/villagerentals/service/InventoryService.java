package villagerentals.service;

import villagerentals.model.Category;
import villagerentals.model.Equipment;
import villagerentals.model.EquipmentStatus;
import villagerentals.repository.FileRepository;

import java.io.IOException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Handles category and equipment inventory operations.
 */
public class InventoryService {
    private final FileRepository repository;
    private final List<Category> categories;
    private final List<Equipment> equipmentList;

    public InventoryService(FileRepository repository, List<Category> categories, List<Equipment> equipmentList) {
        this.repository = repository;
        this.categories = categories;
        this.equipmentList = equipmentList;
    }

    public List<Category> getAllCategories() {
        Collections.sort(categories, new Comparator<Category>() {
            @Override
            public int compare(Category a, Category b) {
                return Integer.compare(a.getCategoryId(), b.getCategoryId());
            }
        });
        return categories;
    }

    public List<Equipment> getAllEquipment() {
        Collections.sort(equipmentList, new Comparator<Equipment>() {
            @Override
            public int compare(Equipment a, Equipment b) {
                return Integer.compare(a.getEquipmentId(), b.getEquipmentId());
            }
        });
        return equipmentList;
    }

    public Category findCategoryById(int categoryId) {
        for (Category category : categories) {
            if (category.getCategoryId() == categoryId) {
                return category;
            }
        }
        return null;
    }

    public Equipment findEquipmentById(int equipmentId) {
        for (Equipment equipment : equipmentList) {
            if (equipment.getEquipmentId() == equipmentId) {
                return equipment;
            }
        }
        return null;
    }

    public void addCategory(int categoryId, String name) throws IOException {
        if (findCategoryById(categoryId) != null) {
            throw new IllegalArgumentException("A category with that ID already exists.");
        }
        categories.add(new Category(categoryId, name));
        repository.saveCategories(categories);
    }

    public void addEquipment(int equipmentId, int categoryId, String name, String description, double dailyRate) throws IOException {
        if (findEquipmentById(equipmentId) != null) {
            throw new IllegalArgumentException("An equipment item with that ID already exists.");
        }
        if (findCategoryById(categoryId) == null) {
            throw new IllegalArgumentException("Category does not exist.");
        }
        equipmentList.add(new Equipment(equipmentId, categoryId, name, description, dailyRate, EquipmentStatus.AVAILABLE));
        repository.saveEquipment(equipmentList);
    }

    public void removeEquipment(int equipmentId, EquipmentStatus newStatus) throws IOException {
        Equipment equipment = findEquipmentById(equipmentId);
        if (equipment == null) {
            throw new IllegalArgumentException("Equipment not found.");
        }
        if (newStatus != EquipmentStatus.SOLD && newStatus != EquipmentStatus.DAMAGED_FOR_PARTS) {
            throw new IllegalArgumentException("Equipment removal status must be SOLD or DAMAGED_FOR_PARTS.");
        }
        equipment.setStatus(newStatus);
        repository.saveEquipment(equipmentList);
    }

    public void setEquipmentAvailable(int equipmentId) throws IOException {
        Equipment equipment = findEquipmentById(equipmentId);
        if (equipment == null) {
            throw new IllegalArgumentException("Equipment not found.");
        }
        equipment.setStatus(EquipmentStatus.AVAILABLE);
        repository.saveEquipment(equipmentList);
    }

    public void updateEquipmentStatus(int equipmentId, EquipmentStatus status) throws IOException {
        Equipment equipment = findEquipmentById(equipmentId);
        if (equipment == null) {
            throw new IllegalArgumentException("Equipment not found.");
        }
        equipment.setStatus(status);
        repository.saveEquipment(equipmentList);
    }
}
