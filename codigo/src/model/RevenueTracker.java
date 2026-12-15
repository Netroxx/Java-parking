package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RevenueTracker {
    private List<ParkingHistory> parkingRecords;
    private Park park;

    public static class ClientRevenue {
        private int clientId;
        private String clientName;
        private double revenue;
        private int visits;

        public ClientRevenue(int clientId, String clientName, double revenue) {
            this(clientId, clientName, revenue, 1);
        }

        public ClientRevenue(int clientId, String clientName, double revenue, int visits) {
            this.clientId = clientId;
            this.clientName = clientName;
            this.revenue = revenue;
            this.visits = visits;
        }

        public int getClientId() { return clientId; }
        public String getClientName() { return clientName; }
        public double getRevenue() { return revenue; }
        public int getVisits() { return visits; }
    }

    public RevenueTracker(Park park) {
        this.parkingRecords = new ArrayList<>();
        this.park = park;
    }

    public void addParkingRecord(ParkingHistory record) {
        parkingRecords.add(record);
    }

    public List<ParkingHistory> getAllRecords() {
        return new ArrayList<>(parkingRecords);
    }

    public int getTotalParkingCount() {
        return parkingRecords.size();
    }

    public double getTotalRevenue() {
        return parkingRecords.stream()
                .mapToDouble(ParkingHistory::getPrice)
                .sum();
    }

    public double getTodayRevenue() {
        LocalDate today = LocalDate.now();
        return parkingRecords.stream()
                .filter(r -> r.getEndTime() != null && r.getEndTime().toLocalDate().equals(today))
                .mapToDouble(ParkingHistory::getPrice)
                .sum();
    }

    public double getAverageRevenue() {
        if (parkingRecords.isEmpty()) return 0.0;
        return getTotalRevenue() / parkingRecords.size();
    }

    public double getMonthlyRevenue(int year, int month) {
        return parkingRecords.stream()
                .filter(record -> {
                    LocalDateTime endTime = record.getEndTime();
                    return endTime != null && endTime.getYear() == year && endTime.getMonthValue() == month;
                })
                .mapToDouble(ParkingHistory::getPrice)
                .sum();
    }

    public Map<String, Double> getRevenueBySpotType() {
        Map<String, Double> result = new LinkedHashMap<>();
        result.put("VIP", 0.0);
        result.put("ELÉTRICO", 0.0);
        result.put("IDOSO", 0.0);
        result.put("PCD", 0.0);
        result.put("REGULAR", 0.0);

        for (ParkingHistory record : parkingRecords) {
            String type = record.getSpotType() != null ? record.getSpotType() : "REGULAR";
            result.merge(type, record.getPrice(), Double::sum);
        }
        return result;
    }

    public List<ClientRevenue> getTopClientsForMonth(int year, int month, int limit) {
        Map<Integer, Double> clientRevenues = new HashMap<>();
        Map<Integer, Integer> clientVisits = new HashMap<>();

        parkingRecords.stream()
                .filter(record -> {
                    LocalDateTime endTime = record.getEndTime();
                    return endTime != null && endTime.getYear() == year && endTime.getMonthValue() == month;
                })
                .forEach(record -> {
                    clientRevenues.merge(record.getClientId(), record.getPrice(), Double::sum);
                    clientVisits.merge(record.getClientId(), 1, Integer::sum);
                });

        return clientRevenues.entrySet().stream()
                .map(entry -> {
                    Client client = park.findClientById(entry.getKey());
                    String clientName = client != null ? client.getName() : "Cliente #" + entry.getKey();
                    return new ClientRevenue(
                            entry.getKey(),
                            clientName,
                            entry.getValue(),
                            clientVisits.getOrDefault(entry.getKey(), 0)
                    );
                })
                .sorted(Comparator.comparingDouble(ClientRevenue::getRevenue).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<ClientRevenue> getAllTimeTopClients(int limit) {
        Map<Integer, Double> clientRevenues = new HashMap<>();
        Map<Integer, Integer> clientVisits = new HashMap<>();

        for (ParkingHistory record : parkingRecords) {
            clientRevenues.merge(record.getClientId(), record.getPrice(), Double::sum);
            clientVisits.merge(record.getClientId(), 1, Integer::sum);
        }

        return clientRevenues.entrySet().stream()
                .map(entry -> {
                    Client client = park.findClientById(entry.getKey());
                    String clientName = client != null ? client.getName() : "Cliente #" + entry.getKey();
                    return new ClientRevenue(
                            entry.getKey(),
                            clientName,
                            entry.getValue(),
                            clientVisits.getOrDefault(entry.getKey(), 0)
                    );
                })
                .sorted(Comparator.comparingDouble(ClientRevenue::getRevenue).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public int getMonthlyParkingCount(int year, int month) {
        return (int) parkingRecords.stream()
                .filter(record -> {
                    LocalDateTime endTime = record.getEndTime();
                    return endTime != null && endTime.getYear() == year && endTime.getMonthValue() == month;
                })
                .count();
    }
}
