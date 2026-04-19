package villagerentals.model;

/**
 * Represents a rental equipment item.
 */
public class Equipment {
    private int equipmentId;
    private int categoryId;
    private String name;
    private String description;
    private double dailyRate;
    private EquipmentStatus status;

    public Equipment(int equipmentId, int categoryId, String name, String description, double dailyRate, EquipmentStatus status) {
        this.equipmentId = equipmentId;
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.dailyRate = dailyRate;
        this.status = status;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format(
            "Equipment{id=%d, categoryId=%d, name='%s', description='%s', dailyRate=%.2f, status=%s}",
            equipmentId, categoryId, name, description, dailyRate, status
        );
    }
}
