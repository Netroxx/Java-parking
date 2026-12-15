package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Client {
    private int id;
    private String name;
    private String phone;
    private String email;
    private List<Vehicle> vehicles;
    private double baseValue;

    public Client(int id, String name) {
        this.id = id;
        this.name = name;
        this.phone = "";
        this.email = "";
        this.vehicles = new ArrayList<>();
    }

    public Client(int id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone == null ? "" : phone;
        this.email = email == null ? "" : email;
        this.vehicles = new ArrayList<>();
    }

    public Client(int id, String name, double baseValue) {
        this.id = id;
        this.name = name;
        this.phone = "";
        this.email = "";
        this.vehicles = new ArrayList<>();
        this.baseValue = baseValue;
    }

    public Client(double baseValue) {
        this.baseValue = baseValue;
        this.phone = "";
        this.email = "";
        this.vehicles = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone == null ? "" : phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? "" : email;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public double getBaseValue() {
        return baseValue;
    }

    public void setBaseValue(double baseValue) {
        this.baseValue = baseValue;
    }

    public String getClientTypeLabel() {
        return "NORMAL";
    }

    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
    }

    public boolean removeVehicleByPlate(String plate) {
        return vehicles.removeIf(v -> v.getPlate().equalsIgnoreCase(plate));
    }

    public Vehicle findVehicleByPlate(String plate) {
        for (Vehicle v : vehicles) {
            if (v.getPlate().equalsIgnoreCase(plate)) {
                return v;
            }
        }
        return null;
    }

    public void showVehicles() {
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles registered for " + name);
        } else {
            for (Vehicle v : vehicles) {
                System.out.println("Vehicle: " + v.getModel() + " - Plate: " + v.getPlate());
            }
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Client client = (Client) obj;
        return id == client.id && Objects.equals(name, client.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}
