package view;

import model.CarSpace;
import model.Client;
import model.Park;
import model.Reservation;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReservationsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private JComboBox<String> cmbAvailableSpots;
    private JTextField txtClientId;
    private JTextField txtPlate;
    private JTextField txtDateTime;
    private JTextField txtNotes;
    private JButton btnFillNextHour;
    private JButton btnCreateReservation;
    private JButton btnCheckIn;
    private JButton btnCancel;
    private JTable reservationsTable;
    private DefaultTableModel tableModel;

    public ReservationsPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        add(UIUtils.createPageHeader(
                "Reservas de Vagas",
                "Agende vagas antecipadamente, realize check-in direto ou cancele reservas"
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setOpaque(false);

        // Left form card
        UIUtils.RoundedPanel formCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        formCard.setPreferredSize(new Dimension(340, 420));

        JLabel lblTitle = new JLabel("Nova Reserva");
        lblTitle.setFont(Theme.FONT_SECTION);
        lblTitle.setForeground(Theme.TEXT_PRIMARY);
        formCard.add(lblTitle, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(6, 2, 8, 10));
        grid.setOpaque(false);

        grid.add(createLabel("Vaga Livre:"));
        cmbAvailableSpots = new JComboBox<>();
        UIUtils.styleComboBox(cmbAvailableSpots);
        grid.add(cmbAvailableSpots);

        grid.add(createLabel("ID do Cliente:"));
        txtClientId = UIUtils.createTextField(12);
        grid.add(txtClientId);

        grid.add(createLabel("Placa do Veículo:"));
        txtPlate = UIUtils.createTextField(12);
        grid.add(txtPlate);

        grid.add(createLabel("Data/Hora (dd/MM/yyyy HH:mm):"));
        txtDateTime = UIUtils.createTextField(12);
        grid.add(txtDateTime);

        grid.add(createLabel("Observação:"));
        txtNotes = UIUtils.createTextField(12);
        grid.add(txtNotes);

        grid.add(new JLabel(""));
        btnFillNextHour = UIUtils.createNeutralButton("Preencher +1h");
        grid.add(btnFillNextHour);

        formCard.add(grid, BorderLayout.CENTER);

        btnCreateReservation = UIUtils.createWarningButton("Confirmar Reserva");
        formCard.add(btnCreateReservation, BorderLayout.SOUTH);

        // Right table card
        UIUtils.RoundedPanel tableCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel lblList = new JLabel("Reservas Registradas");
        lblList.setFont(Theme.FONT_SECTION);
        lblList.setForeground(Theme.TEXT_PRIMARY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        btnCheckIn = UIUtils.createSuccessButton("Check-in Agora");
        btnCancel = UIUtils.createDangerButton("Cancelar Reserva");
        actions.add(btnCheckIn);
        actions.add(btnCancel);

        tableHeader.add(lblList, BorderLayout.WEST);
        tableHeader.add(actions, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] cols = {"ID", "Vaga", "Cliente", "Placa", "Horário Previsto", "Status", "Observações"};
        tableModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        reservationsTable = new JTable(tableModel);
        UIUtils.styleTable(reservationsTable);
        JScrollPane scroll = new JScrollPane(reservationsTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        tableCard.add(scroll, BorderLayout.CENTER);

        content.add(formCard, BorderLayout.WEST);
        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        fillNextHour();
        btnFillNextHour.addActionListener(e -> fillNextHour());
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BODY_BOLD);
        l.setForeground(Theme.TEXT_SECONDARY);
        return l;
    }

    public void fillNextHour() {
        LocalDateTime target = LocalDateTime.now().plusHours(1);
        txtDateTime.setText(target.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
    }

    public void refreshData(Park park) {
        cmbAvailableSpots.removeAllItems();
        CarSpace[][] spaces = park.getParkingSpaces();
        for (int i = 0; i < park.getRows(); i++) {
            for (int j = 0; j < park.getColumns(); j++) {
                CarSpace spot = spaces[i][j];
                if (!spot.isOccupied() && !spot.isReserved()) {
                    cmbAvailableSpots.addItem(spot.getSpotId() + " (" + spot.getSpotTypeLabel() + ")");
                }
            }
        }

        tableModel.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        List<Reservation> list = park.getReservations();
        for (Reservation r : list) {
            Client c = park.findClientById(r.getClientId());
            String statusLabel = r.getStatus() == Reservation.Status.ACTIVE ? "ATIVA"
                    : (r.getStatus() == Reservation.Status.CHECKED_IN ? "CHECK-IN" : "CANCELADA");
            tableModel.addRow(new Object[]{
                    r.getReservationId(),
                    r.getSpotId(),
                    c != null ? c.getName() + " (#" + c.getId() + ")" : "#" + r.getClientId(),
                    r.getVehiclePlate(),
                    r.getReservedFor().format(fmt),
                    statusLabel,
                    r.getNotes().isEmpty() ? "-" : r.getNotes()
            });
        }
    }

    public String getSelectedSpotItem() {
        Object item = cmbAvailableSpots.getSelectedItem();
        return item != null ? item.toString() : "";
    }

    public String getClientIdText() { return txtClientId.getText().trim(); }
    public String getPlateText() { return txtPlate.getText().trim(); }
    public String getDateTimeText() { return txtDateTime.getText().trim(); }
    public String getNotesText() { return txtNotes.getText().trim(); }

    public Integer getSelectedReservationId() {
        int row = reservationsTable.getSelectedRow();
        if (row < 0) return null;
        return Integer.parseInt(tableModel.getValueAt(row, 0).toString());
    }

    public void clearForm() {
        txtClientId.setText("");
        txtPlate.setText("");
        txtNotes.setText("");
        fillNextHour();
    }

    public void addCreateListener(ActionListener l) { btnCreateReservation.addActionListener(l); }
    public void addCheckInListener(ActionListener l) { btnCheckIn.addActionListener(l); }
    public void addCancelListener(ActionListener l) { btnCancel.addActionListener(l); }

    public void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
