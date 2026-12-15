package model;

import java.time.Duration;
import java.time.LocalDateTime;

public class RentalOfCarSpace {
    private CarSpace carSpace;
    private LocalDateTime startRental;
    private LocalDateTime endRental;
    private Vehicle vehicle;
    private int rentalId;
    private PricingConfig pricingConfig;

    public RentalOfCarSpace(CarSpace carSpace, LocalDateTime startRental, LocalDateTime endRental, Vehicle vehicle,
                            int rentalId) {
        this.carSpace = carSpace;
        this.startRental = startRental;
        this.endRental = endRental;
        this.vehicle = vehicle;
        this.rentalId = rentalId;
        this.pricingConfig = new PricingConfig();
    }

    public RentalOfCarSpace() {
        this.pricingConfig = new PricingConfig();
    }

    public RentalOfCarSpace(PricingConfig pricingConfig) {
        this.pricingConfig = pricingConfig != null ? pricingConfig : new PricingConfig();
    }

    public PricingConfig getPricingConfig() {
        return pricingConfig;
    }

    public void setPricingConfig(PricingConfig pricingConfig) {
        if (pricingConfig != null) {
            this.pricingConfig = pricingConfig;
        }
    }

    public CarSpace getCarSpace() {
        return carSpace;
    }

    public void setCarSpace(CarSpace carSpace) {
        this.carSpace = carSpace;
    }

    public LocalDateTime getStartRental() {
        return startRental;
    }

    public void setStartRental(LocalDateTime startRental) {
        this.startRental = startRental;
    }

    public LocalDateTime getEndRental() {
        return endRental;
    }

    public void setEndRental(LocalDateTime endRental) {
        this.endRental = endRental;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public String calculateTime(LocalDateTime startRental, LocalDateTime endRental) {
        Duration duration = Duration.between(startRental, endRental);
        if (duration.isNegative()) {
            duration = Duration.ZERO;
        }
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        long seconds = duration.toSeconds() % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public Double calculatePrice(LocalDateTime startRental, LocalDateTime endRental) {
        return calculatePrice(startRental, endRental, null);
    }

    public Double calculatePrice(LocalDateTime startRental, LocalDateTime endRental, Client client) {
        if (client instanceof ClientMonthly && ((ClientMonthly) client).isPlanActive()) {
            return 0.0;
        }

        double fractionPrice = pricingConfig.getFractionPrice();
        double maxPrice = pricingConfig.getMaxDailyPrice();
        int graceMinutes = pricingConfig.getGracePeriodMinutes();

        Duration duration = Duration.between(startRental, endRental);
        long totalMinutes = Math.max(0, duration.toMinutes());

        if (graceMinutes > 0 && totalMinutes <= graceMinutes) {
            return 0.0;
        }

        long fractions = totalMinutes == 0 ? 1 : (totalMinutes + 14) / 15;
        double totalPrice = fractionPrice * fractions;

        // Spot type modifiers
        if (this.carSpace instanceof Vip) {
            totalPrice *= (1 + ((Vip) this.carSpace).getIncrease());
        } else if (this.carSpace instanceof Elder) {
            totalPrice *= (1 - ((Elder) this.carSpace).getDiscount());
        } else if (this.carSpace instanceof Pcd) {
            totalPrice *= (1 - ((Pcd) this.carSpace).getDiscount());
        } else if (this.carSpace instanceof ElectricSpace) {
            totalPrice = totalPrice * (1 + ((ElectricSpace) this.carSpace).getIncrease())
                    + pricingConfig.getElectricChargingFee();
        }

        // Apply maximum daily price cap
        if (totalPrice > maxPrice) {
            totalPrice = maxPrice;
        }

        return Math.round(totalPrice * 100.0) / 100.0;
    }
}
