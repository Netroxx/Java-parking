package model;

import java.time.LocalDate;

public class ClientMonthly extends Client {
    private double monthlyFee;
    private LocalDate expirationDate;

    public ClientMonthly(int id, String name) {
        super(id, name);
        this.monthlyFee = 280.0;
        this.expirationDate = LocalDate.now().plusMonths(1);
    }

    public ClientMonthly(int id, String name, String phone, String email, double monthlyFee) {
        super(id, name, phone, email);
        this.monthlyFee = monthlyFee;
        this.expirationDate = LocalDate.now().plusMonths(1);
    }

    public double getMonthlyFee() {
        return monthlyFee;
    }

    public void setMonthlyFee(double monthlyFee) {
        this.monthlyFee = monthlyFee;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public boolean isPlanActive() {
        return expirationDate == null || !LocalDate.now().isAfter(expirationDate);
    }

    @Override
    public String getClientTypeLabel() {
        return "MENSALISTA";
    }
}
