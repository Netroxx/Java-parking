package view;

import model.ParkingHistory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ParkingHistoryPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private JTextField txtClientId;
    private JTextField txtPlate;
    private JTextField txtStartDate;
    private JTextField txtEndDate;
    private JButton btnFilter;
    private JButton btnShowAll;
    private JButton btnExportCsv;
    private JLabel lblSummary;
    private DefaultTableModel tableModel;

    public ParkingHistoryPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        add(UIUtils.createPageHeader(
                "Histórico de Estacionamento",
                "Consulte estadias finalizadas por cliente, placa ou intervalo de datas e exporte em CSV"
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);

        // Filter card
        UIUtils.RoundedPanel filterCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        filterCard.setLayout(new BorderLayout(12, 10));
        filterCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel fields = new JPanel(new GridLayout(1, 8, 8, 0));
        fields.setOpaque(false);

        fields.add(createLabel("ID Cliente:"));
        txtClientId = UIUtils.createTextField(6);
        fields.add(txtClientId);

        fields.add(createLabel("Placa:"));
        txtPlate = UIUtils.createTextField(8);
        fields.add(txtPlate);

        fields.add(createLabel("Início (AAAA-MM-DD):"));
        txtStartDate = UIUtils.createTextField(10);
        fields.add(txtStartDate);

        fields.add(createLabel("Fim (AAAA-MM-DD):"));
        txtEndDate = UIUtils.createTextField(10);
        fields.add(txtEndDate);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        btnFilter = UIUtils.createPrimaryButton("Filtrar");
        btnShowAll = UIUtils.createNeutralButton("Mostrar Tudo");
        btnExportCsv = UIUtils.createSuccessButton("Exportar CSV");
        buttons.add(btnFilter);
        buttons.add(btnShowAll);
        buttons.add(btnExportCsv);

        filterCard.add(fields, BorderLayout.CENTER);
        filterCard.add(buttons, BorderLayout.SOUTH);

        // Table card
        UIUtils.RoundedPanel tableCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        lblSummary = new JLabel("0 registros encontrados | Total: R$ 0,00");
        lblSummary.setFont(Theme.FONT_BODY_BOLD);
        lblSummary.setForeground(Theme.TEXT_SECONDARY);
        tableCard.add(lblSummary, BorderLayout.NORTH);

        String[] cols = {"ID Cliente", "Cliente", "Vaga", "Categoria", "Placa", "Entrada", "Saída", "Valor"};
        tableModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        UIUtils.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        tableCard.add(scroll, BorderLayout.CENTER);

        center.add(filterCard, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.RIGHT);
        l.setFont(Theme.FONT_BODY_BOLD);
        l.setForeground(Theme.TEXT_SECONDARY);
        return l;
    }

    public void updateHistoryTable(List<ParkingHistory> history) {
        tableModel.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        double total = 0.0;
        for (ParkingHistory h : history) {
            total += h.getPrice();
            tableModel.addRow(new Object[]{
                    h.getClientId(),
                    h.getClientName(),
                    h.getSpotId(),
                    h.getSpotType(),
                    h.getVehiclePlate(),
                    h.getStartTime() != null ? h.getStartTime().format(fmt) : "-",
                    h.getEndTime() != null ? h.getEndTime().format(fmt) : "-",
                    String.format("R$ %.2f", h.getPrice())
            });
        }
        lblSummary.setText(String.format("%d registro(s) encontrado(s)  |  Receita total do filtro: R$ %.2f",
                history.size(), total));
    }

    public String getClientId() { return txtClientId.getText().trim(); }
    public String getPlate() { return txtPlate.getText().trim(); }
    public String getStartDate() { return txtStartDate.getText().trim(); }
    public String getEndDate() { return txtEndDate.getText().trim(); }

    public void clearFilters() {
        txtClientId.setText("");
        txtPlate.setText("");
        txtStartDate.setText("");
        txtEndDate.setText("");
    }

    public void addFilterListener(ActionListener l) { btnFilter.addActionListener(l); }
    public void addShowAllListener(ActionListener l) { btnShowAll.addActionListener(l); }
    public void addExportCsvListener(ActionListener l) { btnExportCsv.addActionListener(l); }

    public void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.ERROR_MESSAGE);
    }
}
