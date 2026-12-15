package model;

public class PricingConfig {
    private double fractionPrice = 4.0;
    private double maxDailyPrice = 50.0;
    private int gracePeriodMinutes = 0;
    private double electricChargingFee = 6.0;
    private double monthlyPlanPrice = 280.0;

    public PricingConfig() {
    }

    public PricingConfig(double fractionPrice, double maxDailyPrice, int gracePeriodMinutes,
                         double electricChargingFee, double monthlyPlanPrice) {
        this.fractionPrice = fractionPrice;
        this.maxDailyPrice = maxDailyPrice;
        this.gracePeriodMinutes = gracePeriodMinutes;
        this.electricChargingFee = electricChargingFee;
        this.monthlyPlanPrice = monthlyPlanPrice;
    }

    public double getFractionPrice() {
        return fractionPrice;
    }

    public void setFractionPrice(double fractionPrice) {
        if (fractionPrice > 0) {
            this.fractionPrice = fractionPrice;
        }
    }

    public double getMaxDailyPrice() {
        return maxDailyPrice;
    }

    public void setMaxDailyPrice(double maxDailyPrice) {
        if (maxDailyPrice > 0) {
            this.maxDailyPrice = maxDailyPrice;
        }
    }

    public int getGracePeriodMinutes() {
        return gracePeriodMinutes;
    }

    public void setGracePeriodMinutes(int gracePeriodMinutes) {
        if (gracePeriodMinutes >= 0) {
            this.gracePeriodMinutes = gracePeriodMinutes;
        }
    }

    public double getElectricChargingFee() {
        return electricChargingFee;
    }

    public void setElectricChargingFee(double electricChargingFee) {
        if (electricChargingFee >= 0) {
            this.electricChargingFee = electricChargingFee;
        }
    }

    public double getMonthlyPlanPrice() {
        return monthlyPlanPrice;
    }

    public void setMonthlyPlanPrice(double monthlyPlanPrice) {
        if (monthlyPlanPrice >= 0) {
            this.monthlyPlanPrice = monthlyPlanPrice;
        }
    }
}
