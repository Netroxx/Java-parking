package model;

public class CarSpace {

    private String row;
    private int number;
    private boolean isOccupied;
    private boolean isReserved;
    private double baseValue;

    public CarSpace() {
    }

    public CarSpace(String row, int number) {
        this.row = row.toUpperCase();
        this.number = number;
        this.isOccupied = false;
        this.isReserved = false;
    }

    public CarSpace(String row, int number, double baseValue) {
        this.row = row.toUpperCase();
        this.number = number;
        this.baseValue = baseValue;
        this.isOccupied = false;
        this.isReserved = false;
    }

    public CarSpace(double baseValue) {
        this.baseValue = baseValue;
        this.isOccupied = false;
        this.isReserved = false;
    }

    public String getSpotId() {
        return String.format("%s%02d", row, number);
    }

    public String getRow() {
        return row;
    }

    public void setRow(String row) {
        this.row = row.toUpperCase();
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public void setOccupied(boolean isOccupied) {
        this.isOccupied = isOccupied;
    }

    public boolean isReserved() {
        return isReserved;
    }

    public void setReserved(boolean reserved) {
        this.isReserved = reserved;
    }

    public String getSpotTypeLabel() {
        if (this instanceof Vip) return "VIP";
        if (this instanceof Elder) return "IDOSO";
        if (this instanceof Pcd) return "PCD";
        if (this instanceof ElectricSpace) return "ELÉTRICO";
        return "REGULAR";
    }

    public void allocateSpot(RentalOfCarSpace rentalOfCarSpace) {
        if (!isOccupied) {
            this.isOccupied = true;
            this.isReserved = false;
        }
    }

    public void freeSpot() {
        if (isOccupied) {
            this.isOccupied = false;
        }
    }

    public double getBaseValue() {
        return baseValue;
    }

    public void setBaseValue(double baseValue) {
        this.baseValue = baseValue;
    }
}
