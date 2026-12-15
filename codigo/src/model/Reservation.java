package model;

import java.time.LocalDateTime;

public class Reservation {
    public enum Status {
        ACTIVE,
        CHECKED_IN,
        CANCELLED
    }

    private int reservationId;
    private int clientId;
    private String vehiclePlate;
    private int row;
    private int column;
    private String spotId;
    private LocalDateTime reservedFor;
    private LocalDateTime createdAt;
    private Status status;
    private String notes;

    public Reservation(int reservationId, int clientId, String vehiclePlate,
                       int row, int column, String spotId, LocalDateTime reservedFor, String notes) {
        this.reservationId = reservationId;
        this.clientId = clientId;
        this.vehiclePlate = vehiclePlate.toUpperCase();
        this.row = row;
        this.column = column;
        this.spotId = spotId;
        this.reservedFor = reservedFor;
        this.createdAt = LocalDateTime.now();
        this.status = Status.ACTIVE;
        this.notes = notes == null ? "" : notes;
    }

    public int getReservationId() {
        return reservationId;
    }

    public int getClientId() {
        return clientId;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public String getSpotId() {
        return spotId;
    }

    public LocalDateTime getReservedFor() {
        return reservedFor;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
