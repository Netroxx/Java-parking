package view;

import model.CarSpace;
import model.Client;
import model.Park;
import model.Vehicle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private JLabel lblOccupancyVal;
    private JLabel lblAvailableVal;
    private JLabel lblReservedVal;
    private JLabel lblRevenueVal;
    private JProgressBar occupancyBar;
    private JLabel lblOccupancyPercent;
    private BarChartPanel spotsChart;
    private BarChartPanel revenueChart;
    private DefaultTableModel activeTableModel;
    private JButton btnQuickMap;
    private JButton btnQuickClient;
    private JButton btnSeedDemo;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        // Top Header + Quick Actions
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(UIUtils.createPageHeader(
                "Painel Executivo",
                "Acompanhe ocupação em tempo real, receitas e veículos estacionados"
        ), BorderLayout.WEST);

        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        quickActions.setOpaque(false);
        btnSeedDemo = UIUtils.createNeutralButton("Carregar Demo");
        btnQuickClient = UIUtils.createPrimaryButton("+ Novo Cliente");
        btnQuickMap = UIUtils.createSuccessButton("Abrir Mapa de Vagas");
        quickActions.add(btnSeedDemo);
        quickActions.add(btnQuickClient);
        quickActions.add(btnQuickMap);
        topRow.add(quickActions, BorderLayout.EAST);

        add(topRow, BorderLayout.NORTH);

        // Main scrollable content
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        // 1. KPI Cards row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        lblOccupancyVal = new JLabel("0 / 0");
        lblAvailableVal = new JLabel("0");
        lblReservedVal = new JLabel("0");
        lblRevenueVal = new JLabel("R$ 0,00");

        kpiRow.add(UIUtils.createKpiCard("Vagas Ocupadas", lblOccupancyVal, "Lotação em tempo real", Theme.DANGER));
        kpiRow.add(UIUtils.createKpiCard("Vagas Livres", lblAvailableVal, "Prontas para uso", Theme.SUCCESS));
        kpiRow.add(UIUtils.createKpiCard("Reservas Ativas", lblReservedVal, "Aguardando check-in", Theme.WARNING));
        kpiRow.add(UIUtils.createKpiCard("Receita Acumulada", lblRevenueVal, "Total faturado", Theme.PRIMARY));

        body.add(kpiRow);
        body.add(Box.createVerticalStrut(14));

        // 2. Occupancy Progress Bar Card
        UIUtils.RoundedPanel progressCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        progressCard.setLayout(new BorderLayout(12, 8));
        progressCard.setBorder(new EmptyBorder(14, 18, 14, 18));
        progressCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JPanel progressHeader = new JPanel(new BorderLayout());
        progressHeader.setOpaque(false);
        JLabel lblBarTitle = new JLabel("Taxa de Ocupação Global");
        lblBarTitle.setFont(Theme.FONT_BODY_BOLD);
        lblBarTitle.setForeground(Theme.TEXT_PRIMARY);
        lblOccupancyPercent = new JLabel("0.0%");
        lblOccupancyPercent.setFont(Theme.FONT_BODY_BOLD);
        lblOccupancyPercent.setForeground(Theme.PRIMARY);
        progressHeader.add(lblBarTitle, BorderLayout.WEST);
        progressHeader.add(lblOccupancyPercent, BorderLayout.EAST);

        occupancyBar = new JProgressBar(0, 100);
        occupancyBar.setValue(0);
        occupancyBar.setStringPainted(false);
        occupancyBar.setPreferredSize(new Dimension(100, 12));
        occupancyBar.setForeground(Theme.PRIMARY);
        occupancyBar.setBackground(Theme.BORDER_LIGHT);
        occupancyBar.setBorderPainted(false);

        progressCard.add(progressHeader, BorderLayout.NORTH);
        progressCard.add(occupancyBar, BorderLayout.CENTER);
        body.add(progressCard);
        body.add(Box.createVerticalStrut(14));

        // 3. Charts Row
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        chartsRow.setOpaque(false);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        chartsRow.setPreferredSize(new Dimension(800, 230));

        UIUtils.RoundedPanel chartCard1 = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        chartCard1.setLayout(new BorderLayout());
        chartCard1.setBorder(new EmptyBorder(12, 14, 10, 14));
        spotsChart = new BarChartPanel("Vagas Ocupadas por Categoria", "");
        chartCard1.add(spotsChart, BorderLayout.CENTER);

        UIUtils.RoundedPanel chartCard2 = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        chartCard2.setLayout(new BorderLayout());
        chartCard2.setBorder(new EmptyBorder(12, 14, 10, 14));
        revenueChart = new BarChartPanel("Receita por Categoria de Vaga", "R$ ");
        chartCard2.add(revenueChart, BorderLayout.CENTER);

        chartsRow.add(chartCard1);
        chartsRow.add(chartCard2);
        body.add(chartsRow);
        body.add(Box.createVerticalStrut(14));

        // 4. Active Parked Vehicles Table
        UIUtils.RoundedPanel tableCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblActiveTitle = new JLabel("Veículos Estacionados no Momento");
        lblActiveTitle.setFont(Theme.FONT_SECTION);
        lblActiveTitle.setForeground(Theme.TEXT_PRIMARY);
        tableCard.add(lblActiveTitle, BorderLayout.NORTH);

        String[] cols = {"Vaga", "Tipo", "Placa", "Modelo", "Cliente", "Entrada", "Valor Estimado (Agora)"};
        activeTableModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable activeTable = new JTable(activeTableModel);
        UIUtils.styleTable(activeTable);
        JScrollPane scroll = new JScrollPane(activeTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        scroll.setPreferredSize(new Dimension(760, 180));
        tableCard.add(scroll, BorderLayout.CENTER);

        body.add(tableCard);

        JScrollPane mainScroll = new JScrollPane(body);
        mainScroll.setBorder(null);
        mainScroll.setOpaque(false);
        mainScroll.getViewport().setOpaque(false);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);

        add(mainScroll, BorderLayout.CENTER);
    }

    public void refreshData(Park park) {
        int occupied = park.getOccupiedCount();
        int total = park.getTotalSpots();
        int available = park.getAvailableCount();
        int reserved = park.getReservedCount();
        double rate = park.getOccupancyRate();
        double totalRev = park.getRevenueTracker().getTotalRevenue();

        lblOccupancyVal.setText(occupied + " / " + total);
        lblAvailableVal.setText(String.valueOf(available));
        lblReservedVal.setText(String.valueOf(reserved));
        lblRevenueVal.setText(String.format("R$ %.2f", totalRev));

        int pct = (int) Math.round(rate);
        occupancyBar.setValue(pct);
        occupancyBar.setForeground(pct >= 85 ? Theme.DANGER : (pct >= 60 ? Theme.WARNING : Theme.SUCCESS));
        lblOccupancyPercent.setText(String.format("%.1f%% (%d ocupadas, %d reservadas, %d livres)",
                rate, occupied, reserved, available));

        // Update charts
        Map<String, Double> occByType = new LinkedHashMap<>();
        for (Map.Entry<String, int[]> e : park.getSpotStatsByType().entrySet()) {
            occByType.put(e.getKey(), (double) e.getValue()[0]);
        }
        spotsChart.setData(occByType);
        revenueChart.setData(park.getRevenueTracker().getRevenueBySpotType());

        // Update active vehicles table
        activeTableModel.setRowCount(0);
        CarSpace[][] spaces = park.getParkingSpaces();
        LocalDateTime[][] starts = park.getParkingStartTimes();
        String[][] plates = park.getParkingVehiclePlates();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        LocalDateTime now = LocalDateTime.now();

        for (int i = 0; i < park.getRows(); i++) {
            for (int j = 0; j < park.getColumns(); j++) {
                CarSpace spot = spaces[i][j];
                if (spot.isOccupied()) {
                    String plate = plates[i][j];
                    LocalDateTime start = starts[i][j];
                    Client client = park.findClientByVehiclePlate(plate);
                    Vehicle vehicle = client != null ? client.findVehicleByPlate(plate) : null;

                    double estPrice = 0.0;
                    if (start != null) {
                        park.getRentalOfCarSpace().setCarSpace(spot);
                        LocalDateTime refEnd = now.isBefore(start) ? start : now;
                        estPrice = park.getRentalOfCarSpace().calculatePrice(start, refEnd, client);
                    }

                    activeTableModel.addRow(new Object[]{
                            spot.getSpotId(),
                            spot.getSpotTypeLabel(),
                            plate != null ? plate : "-",
                            vehicle != null ? vehicle.getModel() : "-",
                            client != null ? client.getName() + " (" + client.getClientTypeLabel() + ")" : "Desconhecido",
                            start != null ? start.format(fmt) : "-",
                            String.format("R$ %.2f", estPrice)
                    });
                }
            }
        }
    }

    public void addQuickMapListener(ActionListener l) { btnQuickMap.addActionListener(l); }
    public void addQuickClientListener(ActionListener l) { btnQuickClient.addActionListener(l); }
    public void addSeedDemoListener(ActionListener l) { btnSeedDemo.addActionListener(l); }
}
