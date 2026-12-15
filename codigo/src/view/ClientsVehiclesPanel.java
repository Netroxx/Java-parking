package view;

import model.Client;
import model.Vehicle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class ClientsVehiclesPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    // Client form
    private JTextField txtClientName;
    private JTextField txtClientPhone;
    private JTextField txtClientEmail;
    private JComboBox<String> cmbClientType;
    private JButton btnAddClient;
    private JButton btnAddAnonymous;

    // Vehicle form
    private JTextField txtVehicleClientId;
    private JTextField txtPlate;
    private JTextField txtModel;
    private JTextField txtColor;
    private JComboBox<Vehicle.Category> cmbCategory;
    private JButton btnAddVehicle;

    // Search & tables
    private JTextField txtSearch;
    private JButton btnSearch;
    private JButton btnRemoveClient;
    private JButton btnRemoveVehicle;
    private JTable clientTable;
    private DefaultTableModel clientTableModel;
    private JTable vehicleTable;
    private DefaultTableModel vehicleTableModel;

    public ClientsVehiclesPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        add(UIUtils.createPageHeader(
                "Clientes & Veículos",
                "Cadastre clientes (incluindo VIP, Idoso, PCD e Mensalistas) e gerencie seus veículos"
        ), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setOpaque(false);

        // Left forms column
        JPanel formsCol = new JPanel();
        formsCol.setLayout(new BoxLayout(formsCol, BoxLayout.Y_AXIS));
        formsCol.setOpaque(false);
        formsCol.setPreferredSize(new Dimension(340, 600));

        formsCol.add(buildClientFormCard());
        formsCol.add(Box.createVerticalStrut(14));
        formsCol.add(buildVehicleFormCard());

        // Right tables column
        JPanel tablesCol = buildTablesColumn();

        content.add(formsCol, BorderLayout.WEST);
        content.add(tablesCol, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildClientFormCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel title = new JLabel("Cadastrar Novo Cliente");
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(4, 2, 8, 8));
        grid.setOpaque(false);

        grid.add(createFieldLabel("Nome:"));
        txtClientName = UIUtils.createTextField(14);
        grid.add(txtClientName);

        grid.add(createFieldLabel("Telefone:"));
        txtClientPhone = UIUtils.createTextField(14);
        grid.add(txtClientPhone);

        grid.add(createFieldLabel("E-mail:"));
        txtClientEmail = UIUtils.createTextField(14);
        grid.add(txtClientEmail);

        grid.add(createFieldLabel("Perfil / Plano:"));
        cmbClientType = new JComboBox<>(new String[]{"NORMAL", "VIP", "IDOSO", "PCD", "MENSALISTA"});
        UIUtils.styleComboBox(cmbClientType);
        grid.add(cmbClientType);

        card.add(grid, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnAddClient = UIUtils.createPrimaryButton("Cadastrar");
        btnAddAnonymous = UIUtils.createNeutralButton("Avulso");
        btnRow.add(btnAddClient);
        btnRow.add(btnAddAnonymous);
        card.add(btnRow, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildVehicleFormCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel title = new JLabel("Vincular Veículo a Cliente");
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(5, 2, 8, 8));
        grid.setOpaque(false);

        grid.add(createFieldLabel("ID do Cliente:"));
        txtVehicleClientId = UIUtils.createTextField(14);
        grid.add(txtVehicleClientId);

        grid.add(createFieldLabel("Placa:"));
        txtPlate = UIUtils.createTextField(14);
        grid.add(txtPlate);

        grid.add(createFieldLabel("Modelo:"));
        txtModel = UIUtils.createTextField(14);
        grid.add(txtModel);

        grid.add(createFieldLabel("Cor:"));
        txtColor = UIUtils.createTextField(14);
        grid.add(txtColor);

        grid.add(createFieldLabel("Categoria:"));
        cmbCategory = new JComboBox<>(Vehicle.Category.values());
        UIUtils.styleComboBox(cmbCategory);
        grid.add(cmbCategory);

        card.add(grid, BorderLayout.CENTER);

        btnAddVehicle = UIUtils.createSuccessButton("Cadastrar Veículo");
        card.add(btnAddVehicle, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildTablesColumn() {
        JPanel col = new JPanel(new BorderLayout(0, 12));
        col.setOpaque(false);

        // Clients card
        UIUtils.RoundedPanel clientsCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        clientsCard.setLayout(new BorderLayout(0, 10));
        clientsCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        JLabel lblClients = new JLabel("Clientes Cadastrados");
        lblClients.setFont(Theme.FONT_SECTION);
        lblClients.setForeground(Theme.TEXT_PRIMARY);

        JPanel rightSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightSearch.setOpaque(false);
        txtSearch = UIUtils.createTextField(16);
        txtSearch.setToolTipText("Filtrar por nome, ID ou placa");
        btnSearch = UIUtils.createPrimaryButton("Buscar");
        btnRemoveClient = UIUtils.createDangerButton("Remover Cliente");
        rightSearch.add(txtSearch);
        rightSearch.add(btnSearch);
        rightSearch.add(btnRemoveClient);

        searchRow.add(lblClients, BorderLayout.WEST);
        searchRow.add(rightSearch, BorderLayout.EAST);
        clientsCard.add(searchRow, BorderLayout.NORTH);

        String[] clientCols = {"ID", "Nome", "Perfil", "Telefone", "E-mail", "Veículos"};
        clientTableModel = new DefaultTableModel(clientCols, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        clientTable = new JTable(clientTableModel);
        UIUtils.styleTable(clientTable);
        JScrollPane clientScroll = new JScrollPane(clientTable);
        clientScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        clientsCard.add(clientScroll, BorderLayout.CENTER);

        // Vehicles card
        UIUtils.RoundedPanel vehiclesCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        vehiclesCard.setLayout(new BorderLayout(0, 10));
        vehiclesCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        vehiclesCard.setPreferredSize(new Dimension(500, 220));

        JPanel vehHeader = new JPanel(new BorderLayout());
        vehHeader.setOpaque(false);
        JLabel lblVeh = new JLabel("Veículos do Cliente Selecionado (clique em um cliente acima)");
        lblVeh.setFont(Theme.FONT_SECTION);
        lblVeh.setForeground(Theme.TEXT_PRIMARY);
        btnRemoveVehicle = UIUtils.createDangerButton("Remover Veículo");
        vehHeader.add(lblVeh, BorderLayout.WEST);
        vehHeader.add(btnRemoveVehicle, BorderLayout.EAST);
        vehiclesCard.add(vehHeader, BorderLayout.NORTH);

        String[] vehCols = {"Placa", "Modelo", "Cor", "Categoria"};
        vehicleTableModel = new DefaultTableModel(vehCols, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        vehicleTable = new JTable(vehicleTableModel);
        UIUtils.styleTable(vehicleTable);
        JScrollPane vehScroll = new JScrollPane(vehicleTable);
        vehScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        vehiclesCard.add(vehScroll, BorderLayout.CENTER);

        col.add(clientsCard, BorderLayout.CENTER);
        col.add(vehiclesCard, BorderLayout.SOUTH);
        return col;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_BODY_BOLD);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        return lbl;
    }

    public void updateClientTable(List<Client> clients) {
        clientTableModel.setRowCount(0);
        for (Client c : clients) {
            clientTableModel.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getClientTypeLabel(),
                    c.getPhone().isEmpty() ? "-" : c.getPhone(),
                    c.getEmail().isEmpty() ? "-" : c.getEmail(),
                    c.getVehicles().size()
            });
        }
    }

    public void updateVehicleTable(List<Vehicle> vehicles) {
        vehicleTableModel.setRowCount(0);
        if (vehicles == null) return;
        for (Vehicle v : vehicles) {
            vehicleTableModel.addRow(new Object[]{
                    v.getPlate(),
                    v.getModel(),
                    v.getColor(),
                    v.getCategory().getDisplayName()
            });
        }
    }

    public Integer getSelectedClientId() {
        int row = clientTable.getSelectedRow();
        if (row < 0) return null;
        Object val = clientTableModel.getValueAt(row, 0);
        return val instanceof Integer ? (Integer) val : Integer.parseInt(val.toString());
    }

    public String getSelectedVehiclePlate() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) return null;
        return String.valueOf(vehicleTableModel.getValueAt(row, 0));
    }

    public JTable getClientTable() { return clientTable; }

    public void setVehicleClientId(int id) {
        txtVehicleClientId.setText(String.valueOf(id));
    }

    public String getClientName() { return txtClientName.getText().trim(); }
    public String getClientPhone() { return txtClientPhone.getText().trim(); }
    public String getClientEmail() { return txtClientEmail.getText().trim(); }
    public String getClientType() { return String.valueOf(cmbClientType.getSelectedItem()); }

    public String getVehicleClientId() { return txtVehicleClientId.getText().trim(); }
    public String getPlate() { return txtPlate.getText().trim(); }
    public String getModel() { return txtModel.getText().trim(); }
    public String getVehicleColor() { return txtColor.getText().trim(); }
    public Vehicle.Category getVehicleCategory() { return (Vehicle.Category) cmbCategory.getSelectedItem(); }
    public String getSearchQuery() { return txtSearch.getText().trim(); }

    public void clearClientForm() {
        txtClientName.setText("");
        txtClientPhone.setText("");
        txtClientEmail.setText("");
        cmbClientType.setSelectedIndex(0);
    }

    public void clearVehicleForm() {
        txtPlate.setText("");
        txtModel.setText("");
        txtColor.setText("");
        cmbCategory.setSelectedIndex(0);
    }

    public void addRegisterClientListener(ActionListener l) { btnAddClient.addActionListener(l); }
    public void addRegisterAnonymousListener(ActionListener l) { btnAddAnonymous.addActionListener(l); }
    public void addRegisterVehicleListener(ActionListener l) { btnAddVehicle.addActionListener(l); }
    public void addSearchListener(ActionListener l) {
        btnSearch.addActionListener(l);
        txtSearch.addActionListener(l);
    }
    public void addRemoveClientListener(ActionListener l) { btnRemoveClient.addActionListener(l); }
    public void addRemoveVehicleListener(ActionListener l) { btnRemoveVehicle.addActionListener(l); }

    public void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.ERROR_MESSAGE);
    }
}
