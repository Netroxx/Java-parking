package controller;

import model.CarSpace;
import model.Client;
import model.ClientMonthly;
import model.Park;
import model.ParkingHistory;
import model.Reservation;
import model.RevenueTracker;
import model.Vehicle;
import view.MainMenuView;
import view.ParkingHistoryPanel;
import view.ParkingSpotsPanel;
import view.RevenuePanel;

import javax.swing.JFileChooser;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class MainMenuController {

    private MainMenuView view;
    private Park park;

    private ClientsVehiclesController clientsController;
    private ReservationsController reservationsController;
    private SettingsController settingsController;
    private List<ParkingHistory> lastFilteredHistory;

    public MainMenuController(MainMenuView view, Park park) {
        this.view = view;
        this.park = park;
        this.lastFilteredHistory = park.getAllParkingHistory();

        wireNavigation();
        wireDashboard();
        wireParkingMap();
        wireHistory();
        wireRevenue();

        clientsController = new ClientsVehiclesController(
                view.getClientsVehiclesPanel(), park, this::refreshAllViews);
        reservationsController = new ReservationsController(
                view.getReservationsPanel(), park, this::refreshAllViews);
        settingsController = new SettingsController(
                view.getSettingsPanel(), park, this::refreshAllViews);

        refreshAllViews();
    }

    private void wireNavigation() {
        view.addNavListener(MainMenuView.PAGE_DASHBOARD, e -> navigateTo(MainMenuView.PAGE_DASHBOARD));
        view.addNavListener(MainMenuView.PAGE_MAP, e -> navigateTo(MainMenuView.PAGE_MAP));
        view.addNavListener(MainMenuView.PAGE_CLIENTS, e -> navigateTo(MainMenuView.PAGE_CLIENTS));
        view.addNavListener(MainMenuView.PAGE_RESERVATIONS, e -> navigateTo(MainMenuView.PAGE_RESERVATIONS));
        view.addNavListener(MainMenuView.PAGE_HISTORY, e -> navigateTo(MainMenuView.PAGE_HISTORY));
        view.addNavListener(MainMenuView.PAGE_REVENUE, e -> navigateTo(MainMenuView.PAGE_REVENUE));
        view.addNavListener(MainMenuView.PAGE_SETTINGS, e -> navigateTo(MainMenuView.PAGE_SETTINGS));
    }

    private void navigateTo(String pageKey) {
        refreshAllViews();
        view.setActivePage(pageKey);
    }

    private void wireDashboard() {
        view.getDashboardPanel().addQuickMapListener(e -> navigateTo(MainMenuView.PAGE_MAP));
        view.getDashboardPanel().addQuickClientListener(e -> navigateTo(MainMenuView.PAGE_CLIENTS));
        view.getDashboardPanel().addSeedDemoListener(e -> {
            if (!park.getClients().isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(view,
                        "O sistema já possui clientes cadastrados.",
                        "Dados Demo", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            park.seedDemoData();
            refreshAllViews();
            javax.swing.JOptionPane.showMessageDialog(view,
                    "Dados de demonstração carregados com sucesso!",
                    "Dados Demo", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void wireParkingMap() {
        ParkingSpotsPanel map = view.getParkingSpotsPanel();
        map.setSpotClickHandler((row, col) -> {
            CarSpace spot = park.getParkingSpaces()[row][col];
            String plate = park.getParkingVehiclePlates()[row][col];
            map.selectSpot(row, col, spot, plate != null ? plate : "");
            map.updateParkingSpots(park.getParkingSpaces(), park.getParkingVehiclePlates(), park.getActiveReservations());
        });

        map.addOccupyListener(e -> handleOccupySpot());
        map.addFreeListener(e -> handleFreeSpot());
        map.addReserveListener(e -> handleQuickReserve());
        map.addLocateListener(e -> handleLocatePlate());
    }

    private void handleOccupySpot() {
        ParkingSpotsPanel map = view.getParkingSpotsPanel();
        int row = map.getSelectedRow();
        int col = map.getSelectedColumn();
        if (row < 0 || col < 0) {
            map.showError("Selecione uma vaga no mapa.");
            return;
        }

        String clientIdStr = map.getClientId();
        String plate = map.getLicensePlate().toUpperCase();
        if (clientIdStr.isEmpty() || plate.isEmpty()) {
            map.showError("Informe o ID do cliente e a placa do veículo (ou clique em uma linha da tabela).");
            return;
        }

        int clientId;
        LocalDateTime entryTime;
        try {
            clientId = Integer.parseInt(clientIdStr);
            entryTime = parseDateTime(map.getYear(), map.getMonth(), map.getDay(), map.getHour(), map.getMinute());
        } catch (NumberFormatException | DateTimeException ex) {
            map.showError("Verifique se o ID do cliente e a data/hora são válidos.");
            return;
        }

        if (park.findSpotByPlate(plate) != null) {
            map.showError("O veículo com placa " + plate + " já está estacionado em outra vaga!");
            return;
        }

        Reservation res = park.findActiveReservationForSpot(row, col);
        if (res != null && !res.getVehiclePlate().equalsIgnoreCase(plate)) {
            map.showError("Esta vaga está reservada para a placa " + res.getVehiclePlate() + ".");
            return;
        }

        boolean ok = park.occupySpot(row, col, clientId, plate,
                entryTime.getYear(), entryTime.getMonthValue(), entryTime.getDayOfMonth(),
                entryTime.getHour(), entryTime.getMinute());

        if (ok) {
            map.clearSelection();
            refreshAllViews();
            map.showSuccess("Vaga " + park.getParkingSpaces()[row][col].getSpotId() + " ocupada com sucesso!");
        } else {
            map.showError("Não foi possível ocupar a vaga. Verifique se o cliente existe e se a placa pertence a ele.");
        }
    }

    private void handleFreeSpot() {
        ParkingSpotsPanel map = view.getParkingSpotsPanel();
        int row = map.getSelectedRow();
        int col = map.getSelectedColumn();
        if (row < 0 || col < 0 || !park.isSpotOccupied(row, col)) {
            map.showError("Selecione uma vaga ocupada para liberar.");
            return;
        }

        LocalDateTime exitTime;
        try {
            exitTime = parseDateTime(map.getYear(), map.getMonth(), map.getDay(), map.getHour(), map.getMinute());
        } catch (NumberFormatException | DateTimeException ex) {
            map.showError("Informe uma data e hora de saída válidas.");
            return;
        }

        LocalDateTime startTime = park.getParkingStartTimes()[row][col];
        if (startTime != null && exitTime.isBefore(startTime)) {
            map.showError("A data/hora de saída não pode ser anterior à entrada (" +
                    startTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + ").");
            return;
        }

        CarSpace spot = park.getParkingSpaces()[row][col];
        String spotId = spot.getSpotId();
        String spotType = spot.getSpotTypeLabel();
        String plate = park.getParkingVehiclePlates()[row][col];
        Client client = park.findClientByVehiclePlate(plate);
        Vehicle vehicle = client != null ? client.findVehicleByPlate(plate) : null;

        park.getRentalOfCarSpace().setCarSpace(spot);
        String duration = park.getRentalOfCarSpace().calculateTime(startTime, exitTime);
        double price = park.getRentalOfCarSpace().calculatePrice(startTime, exitTime, client);
        boolean isMonthly = (client instanceof ClientMonthly && ((ClientMonthly) client).isPlanActive());

        if (park.freeSpot(row, col, exitTime.getYear(), exitTime.getMonthValue(), exitTime.getDayOfMonth(),
                exitTime.getHour(), exitTime.getMinute())) {
            int cId = client != null ? client.getId() : 0;
            String cName = client != null ? client.getName() : "Cliente Avulso";
            String vehicleInfo = vehicle != null
                    ? vehicle.getModel() + " (" + vehicle.getPlate() + ")"
                    : (plate != null ? plate : "Desconhecido");

            ParkingHistory record = new ParkingHistory(
                    cId, cName, spotId, spotType, plate != null ? plate : "-", startTime, exitTime, price);
            park.addParkingHistory(record);
            park.getRevenueTracker().addParkingRecord(record);

            map.showReceipt(cName, String.valueOf(cId), spotId, spotType, vehicleInfo, duration, price, isMonthly);
            map.clearSelection();
            refreshAllViews();
        }
    }

    private void handleQuickReserve() {
        ParkingSpotsPanel map = view.getParkingSpotsPanel();
        int row = map.getSelectedRow();
        int col = map.getSelectedColumn();
        if (row < 0 || col < 0) {
            map.showError("Selecione uma vaga livre para reservar.");
            return;
        }
        String clientIdStr = map.getClientId();
        String plate = map.getLicensePlate().toUpperCase();
        if (clientIdStr.isEmpty() || plate.isEmpty()) {
            map.showError("Informe o ID do cliente e a placa do veículo para reservar.");
            return;
        }

        try {
            int clientId = Integer.parseInt(clientIdStr);
            LocalDateTime when = parseDateTime(map.getYear(), map.getMonth(), map.getDay(), map.getHour(), map.getMinute());
            Reservation res = park.createReservation(row, col, clientId, plate, when, "Reserva rápida via Mapa");
            if (res == null) {
                map.showError("Não foi possível reservar. Verifique cliente, placa e disponibilidade da vaga.");
                return;
            }
            map.clearSelection();
            refreshAllViews();
            map.showSuccess("Vaga " + res.getSpotId() + " reservada com sucesso (Reserva #" + res.getReservationId() + ")!");
        } catch (NumberFormatException | DateTimeException ex) {
            map.showError("Verifique ID do cliente e data/hora informados.");
        }
    }

    private void handleLocatePlate() {
        ParkingSpotsPanel map = view.getParkingSpotsPanel();
        String plate = map.getSearchPlate().toUpperCase();
        if (plate.isEmpty()) {
            map.showError("Digite uma placa para localizar.");
            return;
        }
        int[] coords = park.findSpotByPlate(plate);
        if (coords == null) {
            map.showError("Nenhum veículo com a placa " + plate + " está estacionado no momento.");
            return;
        }
        CarSpace spot = park.getParkingSpaces()[coords[0]][coords[1]];
        map.selectSpot(coords[0], coords[1], spot, plate);
        map.updateParkingSpots(park.getParkingSpaces(), park.getParkingVehiclePlates(), park.getActiveReservations());
        map.showSuccess("Veículo " + plate + " localizado na vaga " + spot.getSpotId() + " (" + spot.getSpotTypeLabel() + ")!");
    }

    private void wireHistory() {
        ParkingHistoryPanel hp = view.getParkingHistoryPanel();
        hp.addFilterListener(e -> applyHistoryFilter());
        hp.addShowAllListener(e -> {
            hp.clearFilters();
            lastFilteredHistory = park.getAllParkingHistory();
            hp.updateHistoryTable(lastFilteredHistory);
        });
        hp.addExportCsvListener(e -> exportHistoryToCsv(hp));
    }

    private void applyHistoryFilter() {
        ParkingHistoryPanel hp = view.getParkingHistoryPanel();
        Integer clientId = null;
        if (!hp.getClientId().isEmpty()) {
            try {
                clientId = Integer.parseInt(hp.getClientId());
            } catch (NumberFormatException ex) {
                hp.showError("ID do cliente deve ser um número inteiro.");
                return;
            }
        }

        LocalDateTime start = null;
        LocalDateTime end = null;
        try {
            if (!hp.getStartDate().isEmpty()) {
                start = LocalDate.parse(hp.getStartDate()).atStartOfDay();
            }
            if (!hp.getEndDate().isEmpty()) {
                end = LocalDate.parse(hp.getEndDate()).atTime(23, 59, 59);
            }
        } catch (DateTimeParseException ex) {
            hp.showError("Formato de data inválido. Use AAAA-MM-DD (ex: 2026-12-14).");
            return;
        }

        lastFilteredHistory = park.filterParkingHistory(clientId, hp.getPlate(), start, end);
        hp.updateHistoryTable(lastFilteredHistory);
    }

    private void wireRevenue() {
        RevenuePanel rp = view.getRevenuePanel();
        rp.addCalculateListener(e -> refreshRevenuePanel());
        rp.addExportCsvListener(e -> exportRevenueToCsv(rp));
    }

    private void refreshRevenuePanel() {
        RevenuePanel rp = view.getRevenuePanel();
        RevenueTracker tracker = park.getRevenueTracker();

        int year = LocalDate.now().getYear();
        int month = LocalDate.now().getMonthValue();
        try {
            if (!rp.getYear().isEmpty()) year = Integer.parseInt(rp.getYear());
            if (!rp.getMonth().isEmpty()) month = Integer.parseInt(rp.getMonth());
            if (month < 1 || month > 12) {
                rp.showError("O mês deve estar entre 1 e 12.");
                return;
            }
        } catch (NumberFormatException ex) {
            rp.showError("Informe números válidos para ano e mês.");
            return;
        }

        double total = tracker.getTotalRevenue();
        double today = tracker.getTodayRevenue();
        double avg = tracker.getAverageRevenue();
        double monthly = tracker.getMonthlyRevenue(year, month);
        int monthCount = tracker.getMonthlyParkingCount(year, month);
        double monthlyAvg = monthCount > 0 ? monthly / monthCount : 0.0;

        rp.updateKpis(total, today, avg, monthly, monthlyAvg);
        List<RevenueTracker.ClientRevenue> top = tracker.getTopClientsForMonth(year, month, 20);
        if (top.isEmpty()) {
            top = tracker.getAllTimeTopClients(20);
        }
        rp.updateRanking(top);
        rp.updateChart(tracker.getRevenueBySpotType());
    }

    private void exportHistoryToCsv(ParkingHistoryPanel hp) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("historico_javaparking.csv"));
        if (chooser.showSaveDialog(view) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("ClientId,ClientName,SpotId,SpotType,Plate,StartTime,EndTime,Price\n");
            for (ParkingHistory h : lastFilteredHistory) {
                writer.write(String.format("%d,\"%s\",%s,%s,%s,%s,%s,%.2f\n",
                        h.getClientId(),
                        h.getClientName().replace("\"", "'"),
                        h.getSpotId(),
                        h.getSpotType(),
                        h.getVehiclePlate(),
                        h.getStartTime() != null ? h.getStartTime().format(fmt) : "",
                        h.getEndTime() != null ? h.getEndTime().format(fmt) : "",
                        h.getPrice()));
            }
            hp.showSuccess("Histórico exportado com sucesso para:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            hp.showError("Erro ao exportar CSV: " + ex.getMessage());
        }
    }

    private void exportRevenueToCsv(RevenuePanel rp) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("relatorio_financeiro_javaparking.csv"));
        if (chooser.showSaveDialog(view) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        RevenueTracker tracker = park.getRevenueTracker();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("Metric,Value\n");
            writer.write(String.format("TotalRevenue,%.2f\n", tracker.getTotalRevenue()));
            writer.write(String.format("TodayRevenue,%.2f\n", tracker.getTodayRevenue()));
            writer.write(String.format("AverageTicket,%.2f\n", tracker.getAverageRevenue()));
            writer.write(String.format("TotalCompletedStays,%d\n", tracker.getTotalParkingCount()));
            writer.write("\nSpotType,Revenue\n");
            for (var entry : tracker.getRevenueBySpotType().entrySet()) {
                writer.write(String.format("%s,%.2f\n", entry.getKey(), entry.getValue()));
            }
            rp.showSuccess("Relatório financeiro exportado para:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            rp.showError("Erro ao exportar relatório: " + ex.getMessage());
        }
    }

    private LocalDateTime parseDateTime(String y, String m, String d, String h, String min) {
        return LocalDateTime.of(
                Integer.parseInt(y),
                Integer.parseInt(m),
                Integer.parseInt(d),
                Integer.parseInt(h),
                Integer.parseInt(min)
        );
    }

    public void refreshAllViews() {
        view.getDashboardPanel().refreshData(park);
        view.getParkingSpotsPanel().updateParkingSpots(
                park.getParkingSpaces(), park.getParkingVehiclePlates(), park.getActiveReservations());
        view.getParkingSpotsPanel().updateClientTable(park.getClients());
        if (clientsController != null) clientsController.refresh();
        if (reservationsController != null) reservationsController.refresh();
        if (settingsController != null) settingsController.refresh();

        lastFilteredHistory = park.getAllParkingHistory();
        view.getParkingHistoryPanel().updateHistoryTable(lastFilteredHistory);
        refreshRevenuePanel();
    }
}
