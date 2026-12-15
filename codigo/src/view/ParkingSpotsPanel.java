package view;

import model.CarSpace;
import model.Client;
import model.ElectricSpace;
import model.Elder;
import model.Pcd;
import model.Reservation;
import model.Vehicle;
import model.Vip;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.BiConsumer;

public class ParkingSpotsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private JPanel parkingGrid;
    private JLabel[][] spotLabels;
    private int currentRows = 0;
    private int currentCols = 0;

    private JTextField txtSearchPlate;
    private JButton btnLocatePlate;
    private JLabel lblSelectedInfo;

    private JTextField txtClientId;
    private JTextField txtPlate;
    private JTextField txtYear;
    private JTextField txtMonth;
    private JTextField txtDay;
    private JTextField txtHour;
    private JTextField txtMinute;

    private JButton btnFillNow;
    private JButton btnOccupy;
    private JButton btnFree;
    private JButton btnReserve;

    private JTable clientTable;
    private DefaultTableModel tableModel;

    private int selectedRow = -1;
    private int selectedColumn = -1;
    private BiConsumer<Integer, Integer> spotClickHandler;

    public ParkingSpotsPanel(int rows, int columns) {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // Top header + search plate
        JPanel headerBar = new JPanel(new BorderLayout(12, 0));
        headerBar.setOpaque(false);
        headerBar.add(UIUtils.createPageHeader(
                "Mapa Interativo de Vagas",
                "Clique em uma vaga para consultar detalhes, ocupar, reservar ou finalizar estadia"
        ), BorderLayout.WEST);

        JPanel locatePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        locatePanel.setOpaque(false);
        txtSearchPlate = UIUtils.createTextField(12);
        txtSearchPlate.setToolTipText("Digite a placa para localizar");
        btnLocatePlate = UIUtils.createPrimaryButton("Localizar Placa");
        locatePanel.add(new JLabel("Placa:"));
        locatePanel.add(txtSearchPlate);
        locatePanel.add(btnLocatePlate);
        headerBar.add(locatePanel, BorderLayout.EAST);

        add(headerBar, BorderLayout.NORTH);

        // Center split: Left (Legend + Grid) | Right (Controls + Clients Table)
        JPanel split = new JPanel(new BorderLayout(16, 0));
        split.setOpaque(false);

        UIUtils.RoundedPanel mapCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        mapCard.setLayout(new BorderLayout(0, 10));
        mapCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        mapCard.add(buildLegendBar(), BorderLayout.NORTH);

        parkingGrid = new JPanel();
        parkingGrid.setOpaque(false);
        JScrollPane gridScroll = new JScrollPane(parkingGrid);
        gridScroll.setBorder(null);
        gridScroll.setOpaque(false);
        gridScroll.getViewport().setOpaque(false);
        mapCard.add(gridScroll, BorderLayout.CENTER);

        JLabel lblExit = new JLabel("ENTRADA (Fileira A)  |  SAÍDA (Última Fileira)", SwingConstants.CENTER);
        lblExit.setFont(Theme.FONT_SMALL);
        lblExit.setForeground(Theme.TEXT_MUTED);
        mapCard.add(lblExit, BorderLayout.SOUTH);

        // Right sidebar control panel
        JPanel rightCol = new JPanel(new BorderLayout(0, 12));
        rightCol.setOpaque(false);
        rightCol.setPreferredSize(new Dimension(370, 560));

        rightCol.add(buildControlCard(), BorderLayout.NORTH);
        rightCol.add(buildClientTableCard(), BorderLayout.CENTER);

        split.add(mapCard, BorderLayout.CENTER);
        split.add(rightCol, BorderLayout.EAST);

        add(split, BorderLayout.CENTER);

        rebuildGrid(rows, columns);
        fillCurrentDateTime();
    }

    private JPanel buildLegendBar() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        legend.setOpaque(false);
        legend.add(createLegendBadge("VIP", Theme.SPOT_VIP_BG, Theme.SPOT_VIP_BORDER));
        legend.add(createLegendBadge("ELÉTRICO", Theme.SPOT_EV_BG, Theme.SPOT_EV_BORDER));
        legend.add(createLegendBadge("IDOSO", Theme.SPOT_ELDER_BG, Theme.SPOT_ELDER_BORDER));
        legend.add(createLegendBadge("PCD", Theme.SPOT_PCD_BG, Theme.SPOT_PCD_BORDER));
        legend.add(createLegendBadge("REGULAR", Theme.SPOT_REGULAR_BG, Theme.SPOT_REGULAR_BORDER));
        legend.add(createLegendBadge("RESERVADA", Theme.SPOT_RESERVED_BG, Theme.SPOT_RESERVED_BORDER));
        legend.add(createLegendBadge("OCUPADA", Theme.SPOT_OCCUPIED_BG, Theme.SPOT_OCCUPIED_BORDER));
        return legend;
    }

    private JLabel createLegendBadge(String text, Color bg, Color border) {
        JLabel badge = new JLabel(text);
        badge.setFont(Theme.FONT_SMALL);
        badge.setForeground(Theme.TEXT_PRIMARY);
        badge.setOpaque(true);
        badge.setBackground(bg);
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border, 1, true),
                new EmptyBorder(3, 8, 3, 8)
        ));
        return badge;
    }

    private JPanel buildControlCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        lblSelectedInfo = new JLabel("Selecione uma vaga no mapa");
        lblSelectedInfo.setFont(Theme.FONT_SECTION);
        lblSelectedInfo.setForeground(Theme.PRIMARY);
        card.add(lblSelectedInfo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setOpaque(false);

        form.add(createLabel("ID do Cliente:"));
        txtClientId = UIUtils.createTextField(10);
        form.add(txtClientId);

        form.add(createLabel("Placa do Veículo:"));
        txtPlate = UIUtils.createTextField(10);
        form.add(txtPlate);

        form.add(createLabel("Data (AAAA / MM / DD):"));
        JPanel dateRow = new JPanel(new GridLayout(1, 3, 4, 0));
        dateRow.setOpaque(false);
        txtYear = UIUtils.createTextField(4);
        txtMonth = UIUtils.createTextField(2);
        txtDay = UIUtils.createTextField(2);
        dateRow.add(txtYear);
        dateRow.add(txtMonth);
        dateRow.add(txtDay);
        form.add(dateRow);

        form.add(createLabel("Hora (HH / MM):"));
        JPanel timeRow = new JPanel(new GridLayout(1, 2, 4, 0));
        timeRow.setOpaque(false);
        txtHour = UIUtils.createTextField(2);
        txtMinute = UIUtils.createTextField(2);
        timeRow.add(txtHour);
        timeRow.add(txtMinute);
        form.add(timeRow);

        form.add(new JLabel(""));
        btnFillNow = UIUtils.createNeutralButton("Usar Data/Hora Atual");
        btnFillNow.addActionListener(e -> fillCurrentDateTime());
        form.add(btnFillNow);

        card.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setOpaque(false);
        btnOccupy = UIUtils.createSuccessButton("Ocupar");
        btnFree = UIUtils.createDangerButton("Liberar");
        btnReserve = UIUtils.createWarningButton("Reservar");
        btnOccupy.setEnabled(false);
        btnFree.setEnabled(false);
        btnReserve.setEnabled(false);
        btnPanel.add(btnOccupy);
        btnPanel.add(btnFree);
        btnPanel.add(btnReserve);
        card.add(btnPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildClientTableCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Clientes & Veículos (clique para preencher)");
        title.setFont(Theme.FONT_BODY_BOLD);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Cliente", "Placa", "Modelo"};
        tableModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        clientTable = new JTable(tableModel);
        UIUtils.styleTable(clientTable);
        clientTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && clientTable.getSelectedRow() >= 0) {
                int r = clientTable.getSelectedRow();
                String id = String.valueOf(tableModel.getValueAt(r, 0));
                String plate = String.valueOf(tableModel.getValueAt(r, 2));
                txtClientId.setText(id);
                if (!"-".equals(plate)) {
                    txtPlate.setText(plate);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(clientTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BODY_BOLD);
        l.setForeground(Theme.TEXT_SECONDARY);
        return l;
    }

    public void rebuildGrid(int rows, int columns) {
        rows = Math.max(1, rows);
        columns = Math.max(1, columns);
        this.currentRows = rows;
        this.currentCols = columns;
        this.selectedRow = -1;
        this.selectedColumn = -1;

        parkingGrid.removeAll();
        parkingGrid.setLayout(new GridLayout(rows, columns, 8, 8));
        spotLabels = new JLabel[rows][columns];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                JLabel spot = new JLabel("", SwingConstants.CENTER);
                spot.setOpaque(true);
                spot.setFont(Theme.FONT_BODY_BOLD);
                spot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                spot.setPreferredSize(new Dimension(92, 68));
                final int r = i;
                final int c = j;
                spot.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (spotClickHandler != null) {
                            spotClickHandler.accept(r, c);
                        }
                    }
                });
                spotLabels[i][j] = spot;
                parkingGrid.add(spot);
            }
        }
        parkingGrid.revalidate();
        parkingGrid.repaint();
    }

    public void setSpotClickHandler(BiConsumer<Integer, Integer> handler) {
        this.spotClickHandler = handler;
    }

    public void updateParkingSpots(CarSpace[][] parkingSpaces, String[][] plates, java.util.List<Reservation> activeReservations) {
        if (parkingSpaces.length != currentRows || parkingSpaces[0].length != currentCols) {
            rebuildGrid(parkingSpaces.length, parkingSpaces[0].length);
        }

        for (int i = 0; i < parkingSpaces.length; i++) {
            for (int j = 0; j < parkingSpaces[i].length; j++) {
                CarSpace spot = parkingSpaces[i][j];
                JLabel lbl = spotLabels[i][j];
                String spotId = spot.getSpotId();
                String type = spot.getSpotTypeLabel();

                Color bg;
                Color border;
                String subLine = type;

                if (spot.isOccupied()) {
                    bg = Theme.SPOT_OCCUPIED_BG;
                    border = Theme.SPOT_OCCUPIED_BORDER;
                    String plate = (plates != null && plates[i][j] != null) ? plates[i][j] : "OCUPADA";
                    subLine = "<b>" + plate + "</b>";
                } else if (spot.isReserved()) {
                    bg = Theme.SPOT_RESERVED_BG;
                    border = Theme.SPOT_RESERVED_BORDER;
                    subLine = "RESERVADA";
                    if (activeReservations != null) {
                        for (Reservation r : activeReservations) {
                            if (r.getRow() == i && r.getColumn() == j) {
                                subLine = "RES: " + r.getVehiclePlate();
                                break;
                            }
                        }
                    }
                } else if (spot instanceof Vip) {
                    bg = Theme.SPOT_VIP_BG;
                    border = Theme.SPOT_VIP_BORDER;
                } else if (spot instanceof ElectricSpace) {
                    bg = Theme.SPOT_EV_BG;
                    border = Theme.SPOT_EV_BORDER;
                } else if (spot instanceof Elder) {
                    bg = Theme.SPOT_ELDER_BG;
                    border = Theme.SPOT_ELDER_BORDER;
                } else if (spot instanceof Pcd) {
                    bg = Theme.SPOT_PCD_BG;
                    border = Theme.SPOT_PCD_BORDER;
                } else {
                    bg = Theme.SPOT_REGULAR_BG;
                    border = Theme.SPOT_REGULAR_BORDER;
                }

                lbl.setBackground(bg);
                lbl.setForeground(Theme.TEXT_PRIMARY);
                lbl.setText("<html><center><span style='font-size:11px'><b>" + spotId + "</b></span><br>"
                        + "<span style='font-size:9px'>" + subLine + "</span></center></html>");

                boolean isSelected = (i == selectedRow && j == selectedColumn);
                lbl.setBorder(BorderFactory.createLineBorder(
                        isSelected ? Theme.SPOT_SELECTED_BORDER : border,
                        isSelected ? 3 : 1,
                        true
                ));

                lbl.setToolTipText("Vaga " + spotId + " (" + type + ") - "
                        + (spot.isOccupied() ? "Ocupada" : (spot.isReserved() ? "Reservada" : "Disponível")));
            }
        }
    }

    public void selectSpot(int row, int col, CarSpace spot, String plate) {
        this.selectedRow = row;
        this.selectedColumn = col;
        String status = spot.isOccupied() ? "OCUPADA (" + plate + ")"
                : (spot.isReserved() ? "RESERVADA" : "LIVRE");
        lblSelectedInfo.setText("Vaga " + spot.getSpotId() + " [" + spot.getSpotTypeLabel() + "] - " + status);
        btnOccupy.setEnabled(!spot.isOccupied());
        btnFree.setEnabled(spot.isOccupied());
        btnReserve.setEnabled(!spot.isOccupied() && !spot.isReserved());
    }

    public void updateClientTable(List<Client> clients) {
        tableModel.setRowCount(0);
        for (Client client : clients) {
            if (client.getVehicles().isEmpty()) {
                tableModel.addRow(new Object[]{client.getId(), client.getName(), "-", "-"});
            } else {
                for (Vehicle v : client.getVehicles()) {
                    tableModel.addRow(new Object[]{client.getId(), client.getName(), v.getPlate(), v.getModel()});
                }
            }
        }
    }

    public void fillCurrentDateTime() {
        LocalDateTime now = LocalDateTime.now();
        txtYear.setText(String.valueOf(now.getYear()));
        txtMonth.setText(String.format("%02d", now.getMonthValue()));
        txtDay.setText(String.format("%02d", now.getDayOfMonth()));
        txtHour.setText(String.format("%02d", now.getHour()));
        txtMinute.setText(String.format("%02d", now.getMinute()));
    }

    public void clearSelection() {
        selectedRow = -1;
        selectedColumn = -1;
        lblSelectedInfo.setText("Selecione uma vaga no mapa");
        btnOccupy.setEnabled(false);
        btnFree.setEnabled(false);
        btnReserve.setEnabled(false);
    }

    public int getSelectedRow() { return selectedRow; }
    public int getSelectedColumn() { return selectedColumn; }
    public String getClientId() { return txtClientId.getText().trim(); }
    public String getLicensePlate() { return txtPlate.getText().trim(); }
    public String getYear() { return txtYear.getText().trim(); }
    public String getMonth() { return txtMonth.getText().trim(); }
    public String getDay() { return txtDay.getText().trim(); }
    public String getHour() { return txtHour.getText().trim(); }
    public String getMinute() { return txtMinute.getText().trim(); }
    public String getSearchPlate() { return txtSearchPlate.getText().trim(); }

    public void addOccupyListener(ActionListener l) { btnOccupy.addActionListener(l); }
    public void addFreeListener(ActionListener l) { btnFree.addActionListener(l); }
    public void addReserveListener(ActionListener l) { btnReserve.addActionListener(l); }
    public void addLocateListener(ActionListener l) {
        btnLocatePlate.addActionListener(l);
        txtSearchPlate.addActionListener(l);
    }

    public void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.ERROR_MESSAGE);
    }

    public void showReceipt(String clientName, String clientId, String spotId, String spotType,
                            String vehicleInfo, String duration, double price, boolean isMonthly) {
        StringBuilder sb = new StringBuilder();
        sb.append("========== RECIBO DE ESTACIONAMENTO ==========\n\n");
        sb.append("Cliente: ").append(clientName).append(" (ID #").append(clientId).append(")\n");
        sb.append("Vaga: ").append(spotId).append(" [").append(spotType).append("]\n");
        sb.append("Veículo: ").append(vehicleInfo).append("\n");
        sb.append("Tempo de Permanência: ").append(duration).append("\n");
        if (isMonthly) {
            sb.append("Plano: MENSALISTA ATIVO (Isento de cobrança avulsa)\n");
        }
        sb.append(String.format("Total Pago: R$ %.2f\n", price));
        sb.append("\n==============================================");

        JOptionPane.showMessageDialog(this, sb.toString(), "Recibo - Java Parking", JOptionPane.INFORMATION_MESSAGE);
    }
}
