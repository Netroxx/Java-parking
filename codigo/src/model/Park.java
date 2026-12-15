package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

import dao.ParkDao;

public class Park {

    private CarSpace[][] parkingSpaces;
    private int rows;
    private int columns;
    private List<Client> clients;
    private LocalDateTime[][] parkingStartTimes;
    private int minSize = 4;
    private int maxSize = 20;
    private int numberParkingSpaces;

    private PricingConfig pricingConfig;
    private RentalOfCarSpace rentalOfCarSpace;
    private ParkDao parkDao;
    private String[][] parkingVehiclePlates;

    private List<ParkingHistory> parkingHistory = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private int nextReservationId = 1;
    private RevenueTracker revenueTracker;

    public Park() {
        this(8, 8);
    }

    public Park(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
        this.parkingSpaces = new CarSpace[rows][columns];
        this.clients = new ArrayList<>();
        this.parkingStartTimes = new LocalDateTime[rows][columns];
        this.pricingConfig = new PricingConfig();
        initializeParkingSpaces();
        this.rentalOfCarSpace = new RentalOfCarSpace(pricingConfig);
        this.parkDao = new ParkDao();
        this.parkingVehiclePlates = new String[rows][columns];
        this.revenueTracker = new RevenueTracker(this);
        this.numberParkingSpaces = rows * columns;
    }

    private void initializeParkingSpaces() {
        double baseValue = pricingConfig != null ? pricingConfig.getFractionPrice() : 4.0;
        for (int i = 0; i < rows; i++) {
            String rowLetter = String.valueOf((char) ('A' + i));
            for (int j = 0; j < columns; j++) {
                if (i == 0) {
                    parkingSpaces[i][j] = new Vip(true, true, baseValue);
                } else if (i == 1) {
                    if (j < columns / 2 || (columns % 2 != 0 && j == columns / 2)) {
                        parkingSpaces[i][j] = new Elder(baseValue);
                    } else {
                        parkingSpaces[i][j] = new Pcd(true, baseValue);
                    }
                } else if (i == 2 && rows >= 4 && j < Math.max(1, columns / 2)) {
                    parkingSpaces[i][j] = new ElectricSpace(true, baseValue);
                } else {
                    parkingSpaces[i][j] = new CarSpace(rowLetter, j + 1, baseValue);
                }
                parkingSpaces[i][j].setRow(rowLetter);
                parkingSpaces[i][j].setNumber(j + 1);
            }
        }
    }

    public void resizePark(int newRows, int newColumns) {
        this.rows = newRows;
        this.columns = newColumns;
        this.parkingSpaces = new CarSpace[newRows][newColumns];
        this.parkingStartTimes = new LocalDateTime[newRows][newColumns];
        this.parkingVehiclePlates = new String[newRows][newColumns];
        this.numberParkingSpaces = newRows * newColumns;
        // Cancel active reservations on resize
        for (Reservation r : reservations) {
            if (r.getStatus() == Reservation.Status.ACTIVE) {
                r.setStatus(Reservation.Status.CANCELLED);
            }
        }
        initializeParkingSpaces();
        parkDao.savePark(this);
    }

    public PricingConfig getPricingConfig() {
        return pricingConfig;
    }

    public void setPricingConfig(PricingConfig pricingConfig) {
        if (pricingConfig != null) {
            this.pricingConfig = pricingConfig;
            this.rentalOfCarSpace.setPricingConfig(pricingConfig);
        }
    }

    public int getNextClientId() {
        int max = 0;
        for (Client c : clients) {
            if (c.getId() > max) {
                max = c.getId();
            }
        }
        return max + 1;
    }

    public int getNumberParkingSpaces() {
        return rows * columns;
    }

    public void setNumberParkingSpaces(int numberParkingSpaces) {
        this.numberParkingSpaces = numberParkingSpaces;
    }

    public int[] findSpotByPlate(String plate) {
        if (plate == null || plate.trim().isEmpty()) return null;
        String target = plate.trim().toUpperCase();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                if (parkingSpaces[i][j].isOccupied() && parkingVehiclePlates[i][j] != null
                        && parkingVehiclePlates[i][j].equalsIgnoreCase(target)) {
                    return new int[]{i, j};
                }
            }
        }
        return null;
    }

    public Client findClientByVehiclePlate(String plate) {
        if (plate == null) return null;
        for (Client client : clients) {
            for (Vehicle vehicle : client.getVehicles()) {
                if (vehicle.getPlate().equalsIgnoreCase(plate)) {
                    return client;
                }
            }
        }
        return null;
    }

    public boolean occupySpot(int row, int column, int clientId, String licensePlate, int year, int month, int day,
                              int hour, int minute) {
        if (row < 0 || row >= rows || column < 0 || column >= columns) {
            return false;
        }
        if (parkingSpaces[row][column].isOccupied()) {
            return false;
        }

        // If reserved, allow only the reserved vehicle
        Reservation activeRes = findActiveReservationForSpot(row, column);
        if (activeRes != null && !activeRes.getVehiclePlate().equalsIgnoreCase(licensePlate.trim())) {
            return false;
        }

        // Prevent same vehicle parked in two places simultaneously
        if (findSpotByPlate(licensePlate) != null) {
            return false;
        }

        Client client = findClientById(clientId);
        if (client == null) {
            return false;
        }

        Vehicle selectedVehicle = client.findVehicleByPlate(licensePlate);
        if (selectedVehicle == null) {
            return false;
        }

        LocalDateTime startParkingTime = LocalDateTime.of(year, month, day, hour, minute);
        parkingStartTimes[row][column] = startParkingTime;
        parkingSpaces[row][column].allocateSpot(rentalOfCarSpace);
        parkingVehiclePlates[row][column] = selectedVehicle.getPlate();

        if (activeRes != null) {
            activeRes.setStatus(Reservation.Status.CHECKED_IN);
        }

        parkDao.savePark(this);
        return true;
    }

    public boolean freeSpot(int row, int column, int year, int month, int day, int hour, int minute) {
        if (row < 0 || row >= rows || column < 0 || column >= columns) {
            return false;
        }
        LocalDateTime startParkingTime = parkingStartTimes[row][column];
        LocalDateTime endParkingTime = LocalDateTime.of(year, month, day, hour, minute);

        if (parkingSpaces[row][column].isOccupied()) {
            if (startParkingTime != null && endParkingTime.isBefore(startParkingTime)) {
                return false;
            }
            String vehiclePlate = parkingVehiclePlates[row][column];
            Client parkingClient = findClientByVehiclePlate(vehiclePlate);

            rentalOfCarSpace.setCarSpace(parkingSpaces[row][column]);
            parkingSpaces[row][column].freeSpot();
            parkingStartTimes[row][column] = null;
            parkingVehiclePlates[row][column] = null;

            double price = rentalOfCarSpace.calculatePrice(startParkingTime, endParkingTime, parkingClient);
            String duration = rentalOfCarSpace.calculateTime(startParkingTime, endParkingTime);

            StringBuilder receipt = new StringBuilder();
            receipt.append("=== Parking Receipt ===\n");
            if (parkingClient != null) {
                receipt.append("Client: ").append(parkingClient.getName()).append("\n");
                receipt.append("Client ID: ").append(parkingClient.getId()).append("\n");
            }
            receipt.append("Spot: ").append(parkingSpaces[row][column].getSpotId()).append("\n");
            receipt.append("Duration: ").append(duration).append("\n");
            receipt.append("Total Price: R$").append(String.format("%.2f", price));

            System.out.println(receipt.toString());
            parkDao.savePark(this);
            return true;
        }
        return false;
    }

    // --- Reservations ---
    public Reservation createReservation(int row, int column, int clientId, String licensePlate,
                                         LocalDateTime reservedFor, String notes) {
        if (row < 0 || row >= rows || column < 0 || column >= columns) return null;
        CarSpace spot = parkingSpaces[row][column];
        if (spot.isOccupied() || spot.isReserved()) return null;

        Client client = findClientById(clientId);
        if (client == null) return null;

        Vehicle vehicle = client.findVehicleByPlate(licensePlate);
        if (vehicle == null) return null;

        spot.setReserved(true);
        Reservation reservation = new Reservation(
                nextReservationId++,
                clientId,
                vehicle.getPlate(),
                row,
                column,
                spot.getSpotId(),
                reservedFor,
                notes
        );
        reservations.add(reservation);
        return reservation;
    }

    public boolean cancelReservation(int reservationId) {
        for (Reservation r : reservations) {
            if (r.getReservationId() == reservationId && r.getStatus() == Reservation.Status.ACTIVE) {
                r.setStatus(Reservation.Status.CANCELLED);
                if (r.getRow() < rows && r.getColumn() < columns) {
                    parkingSpaces[r.getRow()][r.getColumn()].setReserved(false);
                }
                return true;
            }
        }
        return false;
    }

    public boolean checkInReservation(int reservationId, LocalDateTime checkInTime) {
        for (Reservation r : reservations) {
            if (r.getReservationId() == reservationId && r.getStatus() == Reservation.Status.ACTIVE) {
                return occupySpot(
                        r.getRow(), r.getColumn(), r.getClientId(), r.getVehiclePlate(),
                        checkInTime.getYear(), checkInTime.getMonthValue(), checkInTime.getDayOfMonth(),
                        checkInTime.getHour(), checkInTime.getMinute()
                );
            }
        }
        return false;
    }

    public Reservation findActiveReservationForSpot(int row, int col) {
        for (Reservation r : reservations) {
            if (r.getStatus() == Reservation.Status.ACTIVE && r.getRow() == row && r.getColumn() == col) {
                return r;
            }
        }
        return null;
    }

    public List<Reservation> getReservations() {
        return new ArrayList<>(reservations);
    }

    public List<Reservation> getActiveReservations() {
        return reservations.stream()
                .filter(r -> r.getStatus() == Reservation.Status.ACTIVE)
                .collect(Collectors.toList());
    }

    // --- Dashboard & Stats ---
    public int getTotalSpots() {
        return rows * columns;
    }

    public int getOccupiedCount() {
        int count = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                if (parkingSpaces[i][j].isOccupied()) count++;
            }
        }
        return count;
    }

    public int getReservedCount() {
        int count = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                if (!parkingSpaces[i][j].isOccupied() && parkingSpaces[i][j].isReserved()) count++;
            }
        }
        return count;
    }

    public int getAvailableCount() {
        return getTotalSpots() - getOccupiedCount() - getReservedCount();
    }

    public double getOccupancyRate() {
        int total = getTotalSpots();
        if (total == 0) return 0.0;
        return (getOccupiedCount() * 100.0) / total;
    }

    public Map<String, int[]> getSpotStatsByType() {
        // value = [occupied, reserved, total]
        Map<String, int[]> stats = new LinkedHashMap<>();
        stats.put("VIP", new int[3]);
        stats.put("ELÉTRICO", new int[3]);
        stats.put("IDOSO", new int[3]);
        stats.put("PCD", new int[3]);
        stats.put("REGULAR", new int[3]);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                CarSpace spot = parkingSpaces[i][j];
                String type = spot.getSpotTypeLabel();
                int[] arr = stats.computeIfAbsent(type, k -> new int[3]);
                arr[2]++;
                if (spot.isOccupied()) arr[0]++;
                else if (spot.isReserved()) arr[1]++;
            }
        }
        return stats;
    }

    public void listCarSpacesAvailables() {
        System.out.println("Parking Entrance");
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                CarSpace spot = parkingSpaces[i][j];
                System.out.print((spot.isOccupied() ? "[X]" : "[ ]") + spot.getSpotId() + " ");
            }
            System.out.println();
        }
        System.out.println("Parking Exit");
    }

    public void addClient(Client client) {
        clients.add(client);
    }

    public boolean removeClientById(int clientId) {
        Client c = findClientById(clientId);
        if (c == null) return false;
        // Cannot remove client if one of their vehicles is currently parked
        for (Vehicle v : c.getVehicles()) {
            if (findSpotByPlate(v.getPlate()) != null) {
                return false;
            }
        }
        return clients.remove(c);
    }

    public Client findClientById(int id) {
        for (Client client : clients) {
            if (client.getId() == id) {
                return client;
            }
        }
        return null;
    }

    public void registerVehicleForClient() {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Enter the client ID: ");
            int clientId = sc.nextInt();
            sc.nextLine();

            Client client = findClientById(clientId);
            if (client == null) {
                System.out.println("Client not found.");
                return;
            }

            System.out.print("Enter vehicle license plate: ");
            String licensePlate = sc.nextLine();

            System.out.print("Enter vehicle model: ");
            String model = sc.nextLine();

            Vehicle newVehicle = new Vehicle(licensePlate, model);
            client.addVehicle(newVehicle);
        }
    }

    public void listClientsAndVehicles() {
        for (Client client : clients) {
            System.out.println("Client ID: " + client.getId() + ", Name: " + client.getName());
            for (Vehicle vehicle : client.getVehicles()) {
                System.out.println("    - " + vehicle.getPlate() + " (" + vehicle.getModel() + ")");
            }
        }
    }

    public List<Client> getClients() {
        return new ArrayList<>(clients);
    }

    public CarSpace[][] getParkingSpaces() {
        return parkingSpaces;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public void setRows(int rows) {
        this.rows = rows;
    }

    public void setColumns(int columns) {
        this.columns = columns;
    }

    public LocalDateTime[][] getParkingStartTimes() {
        return parkingStartTimes;
    }

    public void setParkingStartTimes(LocalDateTime[][] parkingStartTimes) {
        this.parkingStartTimes = parkingStartTimes;
    }

    public void setClients(List<Client> clients) {
        this.clients = clients;
    }

    public boolean isSpotOccupied(int row, int column) {
        return getParkingSpaces()[row][column].isOccupied();
    }

    public String[][] getParkingVehiclePlates() {
        return parkingVehiclePlates;
    }

    public void setParkingVehiclePlates(String[][] parkingVehiclePlates) {
        this.parkingVehiclePlates = parkingVehiclePlates;
    }

    public boolean verifySize(int value) {
        return value >= minSize && value <= maxSize;
    }

    public RentalOfCarSpace getRentalOfCarSpace() {
        return rentalOfCarSpace;
    }

    public void setParkingSpaces(CarSpace[][] parkingSpaces) {
        this.parkingSpaces = parkingSpaces;
    }

    public void addParkingHistory(ParkingHistory record) {
        parkingHistory.add(record);
    }

    public List<ParkingHistory> getAllParkingHistory() {
        return new ArrayList<>(parkingHistory);
    }

    public List<ParkingHistory> getParkingHistoryByClient(int clientId, LocalDateTime startDate, LocalDateTime endDate) {
        return parkingHistory.stream()
                .filter(record -> record.getClientId() == clientId)
                .filter(record -> {
                    if (startDate != null && endDate != null) {
                        return !record.getStartTime().isBefore(startDate) &&
                                !record.getEndTime().isAfter(endDate);
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    public List<ParkingHistory> filterParkingHistory(Integer clientId, String plateQuery,
                                                     LocalDateTime startDate, LocalDateTime endDate) {
        return parkingHistory.stream()
                .filter(r -> clientId == null || r.getClientId() == clientId)
                .filter(r -> plateQuery == null || plateQuery.trim().isEmpty()
                        || r.getVehiclePlate().toUpperCase().contains(plateQuery.trim().toUpperCase()))
                .filter(r -> startDate == null || !r.getStartTime().isBefore(startDate))
                .filter(r -> endDate == null || !r.getEndTime().isAfter(endDate))
                .collect(Collectors.toList());
    }

    public void setRevenueTracker(RevenueTracker revenueTracker) {
        this.revenueTracker = revenueTracker;
    }

    public RevenueTracker getRevenueTracker() {
        return revenueTracker;
    }

    /**
     * Populates realistic demo data so the user can immediately explore the dashboard,
     * parking map, reservations, history, and financial charts.
     */
    public void seedDemoData() {
        if (!clients.isEmpty()) {
            return;
        }
        Client c1 = new ClientVip(1, "Pedro Marçal", "(31) 99912-3456", "pedro@javaparking.com");
        c1.addVehicle(new Vehicle("ABC1D23", "BMW 320i", "Preto", Vehicle.Category.CARRO));
        c1.addVehicle(new Vehicle("EVX9K88", "BYD Seal", "Azul", Vehicle.Category.ELETRICO));

        Client c2 = new Client(2, "Mariana Silva", "(31) 98821-4400", "mariana@email.com");
        c2.addVehicle(new Vehicle("BRA2E19", "Honda Civic", "Prata", Vehicle.Category.CARRO));

        Client c3 = new ClientElder(3, "Carlos Andrade", "(31) 99100-7788", "carlos.a@email.com");
        c3.addVehicle(new Vehicle("KLM4F55", "Toyota Corolla", "Branco", Vehicle.Category.CARRO));

        Client c4 = new ClientPcd(4, "Ana Paula Costa", "(31) 99654-1122", "ana.costa@email.com");
        c4.addVehicle(new Vehicle("PCD8G10", "Jeep Compass", "Cinza", Vehicle.Category.SUV));

        Client c5 = new ClientMonthly(5, "Lucas Ferreira", "(31) 98444-9090", "lucas.f@email.com",
                pricingConfig.getMonthlyPlanPrice());
        c5.addVehicle(new Vehicle("MNS7H32", "Yamaha MT-07", "Azul", Vehicle.Category.MOTO));

        addClient(c1);
        addClient(c2);
        addClient(c3);
        addClient(c4);
        addClient(c5);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twoHoursAgo = now.minusHours(2);
        LocalDateTime oneHourAgo = now.minusHours(1);

        // Occupy a few spots right now
        if (rows >= 4 && columns >= 4) {
            occupySpot(0, 0, 1, "ABC1D23", twoHoursAgo.getYear(), twoHoursAgo.getMonthValue(),
                    twoHoursAgo.getDayOfMonth(), twoHoursAgo.getHour(), twoHoursAgo.getMinute());
            occupySpot(1, 0, 3, "KLM4F55", oneHourAgo.getYear(), oneHourAgo.getMonthValue(),
                    oneHourAgo.getDayOfMonth(), oneHourAgo.getHour(), oneHourAgo.getMinute());
            occupySpot(2, 0, 1, "EVX9K88", oneHourAgo.getYear(), oneHourAgo.getMonthValue(),
                    oneHourAgo.getDayOfMonth(), oneHourAgo.getHour(), oneHourAgo.getMinute());
            occupySpot(3, 1, 5, "MNS7H32", twoHoursAgo.getYear(), twoHoursAgo.getMonthValue(),
                    twoHoursAgo.getDayOfMonth(), twoHoursAgo.getHour(), twoHoursAgo.getMinute());

            // Create an active reservation
            createReservation(0, 2, 2, "BRA2E19", now.plusHours(1), "Cliente chega às " +
                    String.format("%02d:%02d", now.plusHours(1).getHour(), now.plusHours(1).getMinute()));
        }

        // Seed some completed history records for charts & reports
        ParkingHistory h1 = new ParkingHistory(1, c1.getName(), "A02", "VIP", "ABC1D23",
                now.minusDays(2).minusHours(3), now.minusDays(2), 48.00);
        ParkingHistory h2 = new ParkingHistory(2, c2.getName(), "D01", "REGULAR", "BRA2E19",
                now.minusDays(1).minusHours(2), now.minusDays(1), 32.00);
        ParkingHistory h3 = new ParkingHistory(3, c3.getName(), "B01", "IDOSO", "KLM4F55",
                now.minusHours(5), now.minusHours(3), 27.20);
        ParkingHistory h4 = new ParkingHistory(4, c4.getName(), "B04", "PCD", "PCD8G10",
                now.minusHours(4), now.minusHours(2).minusMinutes(30), 20.88);
        ParkingHistory h5 = new ParkingHistory(1, c1.getName(), "C01", "ELÉTRICO", "EVX9K88",
                now.minusHours(6), now.minusHours(4), 41.20);

        for (ParkingHistory h : new ParkingHistory[]{h1, h2, h3, h4, h5}) {
            addParkingHistory(h);
            revenueTracker.addParkingRecord(h);
        }
    }
}
