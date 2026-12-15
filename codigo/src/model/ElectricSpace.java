package model;

public class ElectricSpace extends CarSpace {
    private static final double INCREASE = 0.10;
    private boolean fastCharger;
    private double chargingFee;

    public ElectricSpace(boolean fastCharger, double baseValue) {
        super(baseValue);
        this.fastCharger = fastCharger;
        this.chargingFee = 6.0;
    }

    public boolean hasFastCharger() {
        return fastCharger;
    }

    public void setFastCharger(boolean fastCharger) {
        this.fastCharger = fastCharger;
    }

    public double getChargingFee() {
        return chargingFee;
    }

    public void setChargingFee(double chargingFee) {
        this.chargingFee = chargingFee;
    }

    public double getIncrease() {
        return INCREASE;
    }

    public double getTotalValue() {
        return super.getBaseValue() * (1 + INCREASE) + chargingFee;
    }
}
