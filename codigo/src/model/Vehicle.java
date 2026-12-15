package model;

public class Vehicle {
    public enum Category {
        CARRO("Carro"),
        MOTO("Moto"),
        SUV("SUV / Utilitário"),
        ELETRICO("Elétrico (EV)");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private String plate;
    private String model;
    private String color;
    private Category category;

    public Vehicle(String plate, String model) {
        this(plate, model, "Não informada", Category.CARRO);
    }

    public Vehicle(String plate, String model, String color, Category category) {
        this.plate = plate != null ? plate.trim().toUpperCase() : "";
        this.model = model != null ? model.trim() : "";
        this.color = (color == null || color.trim().isEmpty()) ? "Não informada" : color.trim();
        this.category = category != null ? category : Category.CARRO;
    }

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = plate != null ? plate.trim().toUpperCase() : "";
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category != null ? category : Category.CARRO;
    }
}
