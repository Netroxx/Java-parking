package model;

public class ClientElder extends Client {
    private static final double DISCOUNT = 0.15;
    private double discountPrice;

    public ClientElder(int id, String name) {
        super(id, name);
    }

    public ClientElder(int id, String name, String phone, String email) {
        super(id, name, phone, email);
    }

    public ClientElder(double baseValue) {
        super(baseValue);
        this.discountPrice = calculateDiscountPrice(baseValue);
    }

    private double calculateDiscountPrice(double baseValue) {
        return baseValue * (1 - DISCOUNT);
    }

    public double getDiscountPrice() {
        return discountPrice;
    }

    public double getTotalValue() {
        return discountPrice;
    }

    @Override
    public String getClientTypeLabel() {
        return "IDOSO";
    }
}
