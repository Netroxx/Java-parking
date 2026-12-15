package dao;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import model.CarSpace;
import model.Client;
import model.Park;
import model.Vehicle;

public class ParkDao {

    private static File resolveDataFile() {
        File nested = new File("codigo/parkdao.txt");
        if (nested.getParentFile() != null && nested.getParentFile().exists()) {
            return nested;
        }
        return new File("parkdao.txt");
    }

    public void savePark(Park park) {
        File file = resolveDataFile();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("Rows: " + park.getRows() + ", Columns: " + park.getColumns() + "\n");

            for (Client client : park.getClients()) {
                writer.write("Client: " + client.getName() + " (ID: " + client.getId() + ")\n");

                List<String> writtenPlates = new ArrayList<>();

                for (int i = 0; i < park.getRows(); i++) {
                    for (int j = 0; j < park.getColumns(); j++) {
                        CarSpace spot = park.getParkingSpaces()[i][j];
                        if (spot.isOccupied()) {
                            LocalDateTime startTime = park.getParkingStartTimes()[i][j];
                            String plate = park.getParkingVehiclePlates()[i][j];

                            if (startTime != null && plate != null) {
                                Vehicle vehicle = client.findVehicleByPlate(plate);
                                if (vehicle != null && !writtenPlates.contains(vehicle.getPlate())) {
                                    String formattedDate = startTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                                    writer.write("  Vehicle: " + vehicle.getPlate() + " (Model: " + vehicle.getModel() +
                                            ") - Spot: " + spot.getSpotId() + " - Occupied on: " + formattedDate + "\n");
                                    writtenPlates.add(vehicle.getPlate());
                                }
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error writing park state: " + e.getMessage());
        }
    }

    public void loadPark(Park park) {
        File file = resolveDataFile();
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            Client currentClient = null;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Client:")) {
                    String clientInfo = line.substring(8);
                    String[] parts = clientInfo.split(" \\(ID: ");
                    if (parts.length < 2) continue;
                    String clientName = parts[0];
                    int clientId = Integer.parseInt(parts[1].replace(")", "").trim());

                    currentClient = park.findClientById(clientId);
                    if (currentClient == null) {
                        currentClient = new Client(clientId, clientName);
                        park.addClient(currentClient);
                    }
                } else if (line.startsWith("  Vehicle:")) {
                    if (currentClient == null) continue;

                    String vehicleInfo = line.substring(11);
                    String[] vehicleParts = vehicleInfo.split(" \\(Model: |\\) - Spot: | - Occupied on: ");
                    if (vehicleParts.length < 4) continue;

                    String plate = vehicleParts[0].trim();
                    String model = vehicleParts[1].trim();
                    String spotId = vehicleParts[2].trim();
                    String dateTimeString = vehicleParts[3].trim();

                    int row = spotId.charAt(0) - 'A';
                    int column = Integer.parseInt(spotId.substring(1)) - 1;

                    if (currentClient.findVehicleByPlate(plate) == null) {
                        currentClient.addVehicle(new Vehicle(plate, model));
                    }

                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                    LocalDateTime startTime = LocalDateTime.parse(dateTimeString, formatter);

                    if (row >= 0 && row < park.getRows() && column >= 0 && column < park.getColumns()) {
                        park.occupySpot(row, column, currentClient.getId(), plate,
                                startTime.getYear(), startTime.getMonthValue(), startTime.getDayOfMonth(),
                                startTime.getHour(), startTime.getMinute());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Could not load saved park file: " + e.getMessage());
        }
    }
}
