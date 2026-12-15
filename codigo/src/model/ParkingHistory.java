package model;

import java.time.LocalDateTime;

public class ParkingHistory {
    private int clientId;
    private String clientName;
    private String spotId;
    private String spotType;
    private String vehiclePlate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private double price;

    public ParkingHistory(int clientId, String spotId, String vehiclePlate,
                          LocalDateTime startTime, LocalDateTime endTime, double price) {
        this(clientId, "Cliente #" + clientId, spotId, "REGULAR", vehiclePlate, startTime, endTime, price);
    }

    public ParkingHistory(int clientId, String clientName, String spotId, String spotType,
                          String vehiclePlate, LocalDateTime startTime, LocalDateTime endTime, double price) {
        this.clientId = clientId;
        this.clientName = clientName != null ? clientName : "Cliente #" + clientId;
        this.spotId = spotId;
        this.spotType = spotType != null ? spotType : "REGULAR";
        this.vehiclePlate = vehiclePlate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.price = price;
    }

    public int getClientId() { return clientId; }
    public String getClientName() { return clientName; }
    public String getSpotId() { return spotId; }
    public String getSpotType() { return spotType; }
    public String getVehiclePlate() { return vehiclePlate; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public double getPrice() { return price; }
}
