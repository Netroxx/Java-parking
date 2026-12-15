package view;

import model.RevenueTracker.ClientRevenue;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class RevenuePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private JLabel lblTotalRevenue;
    private JLabel lblTodayRevenue;
    private JLabel lblAverageRevenue;
    private JLabel lblMonthlyRevenue;
    private JLabel lblMonthlyAverage;

    private JTextField txtYear;
    private JTextField txtMonth;
    private JButton btnCalculate;
    private JButton btnExportCsv;

    private DefaultTableModel rankingModel;
    private BarChartPanel categoryChart;

    public RevenuePanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        add(UIUtils.createPageHeader(
                "Financeiro & Relatórios",
                "Analise faturamento total, médias mensais, ranking de clientes e receita por tipo de vaga"
        ), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);

        // Top KPIs
        JPanel kpiRow = new JPanel(new GridLayout(1, 5, 12, 0));
        kpiRow.setOpaque(false);
        kpiRow.setPreferredSize(new Dimension(800, 112));

        lblTotalRevenue = new JLabel("R$ 0,00");
        lblTodayRevenue = new JLabel("R$ 0,00");
        lblAverageRevenue = new JLabel("R$ 0,00");
        lblMonthlyRevenue = new JLabel("R$ 0,00");
        lblMonthlyAverage = new JLabel("R$ 0,00");

        kpiRow.add(UIUtils.createKpiCard("Receita Total", lblTotalRevenue, "Acumulado geral", Theme.PRIMARY));
        kpiRow.add(UIUtils.createKpiCard("Receita Hoje", lblTodayRevenue, "Fechamentos do dia", Theme.SUCCESS));
        kpiRow.add(UIUtils.createKpiCard("Ticket Médio", lblAverageRevenue, "Média por estadia", Theme.INFO));
        kpiRow.add(UIUtils.createKpiCard("Receita do Mês", lblMonthlyRevenue, "Período filtrado", Theme.PURPLE));
        kpiRow.add(UIUtils.createKpiCard("Média do Mês", lblMonthlyAverage, "Ticket médio mensal", Theme.WARNING));

        // Period Filter Bar
        UIUtils.RoundedPanel filterCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));

        JLabel lblPeriod = new JLabel("Filtrar Período:");
        lblPeriod.setFont(Theme.FONT_BODY_BOLD);
        lblPeriod.setForeground(Theme.TEXT_PRIMARY);
        filterCard.add(lblPeriod);

        filterCard.add(new JLabel("Ano:"));
        txtYear = UIUtils.createTextField(6);
        txtYear.setText(String.valueOf(LocalDate.now().getYear()));
        filterCard.add(txtYear);

        filterCard.add(new JLabel("Mês (1-12):"));
        txtMonth = UIUtils.createTextField(4);
        txtMonth.setText(String.valueOf(LocalDate.now().getMonthValue()));
        filterCard.add(txtMonth);

        btnCalculate = UIUtils.createPrimaryButton("Atualizar Período");
        btnExportCsv = UIUtils.createSuccessButton("Exportar Relatório CSV");
        filterCard.add(btnCalculate);
        filterCard.add(btnExportCsv);

        JPanel topBlock = new JPanel(new BorderLayout(0, 12));
        topBlock.setOpaque(false);
        topBlock.add(kpiRow, BorderLayout.NORTH);
        topBlock.add(filterCard, BorderLayout.SOUTH);

        // Bottom split: Ranking Table + Revenue Bar Chart
        JPanel bottomSplit = new JPanel(new GridLayout(1, 2, 14, 0));
        bottomSplit.setOpaque(false);

        UIUtils.RoundedPanel tableCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblRank = new JLabel("Ranking de Clientes");
        lblRank.setFont(Theme.FONT_SECTION);
        lblRank.setForeground(Theme.TEXT_PRIMARY);
        tableCard.add(lblRank, BorderLayout.NORTH);

        String[] cols = {"#", "ID", "Cliente", "Estadias", "Receita"};
        rankingModel = new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(rankingModel);
        UIUtils.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        tableCard.add(scroll, BorderLayout.CENTER);

        UIUtils.RoundedPanel chartCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        chartCard.setLayout(new BorderLayout());
        chartCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        categoryChart = new BarChartPanel("Faturamento por Tipo de Vaga", "R$ ");
        chartCard.add(categoryChart, BorderLayout.CENTER);

        bottomSplit.add(tableCard);
        bottomSplit.add(chartCard);

        center.add(topBlock, BorderLayout.NORTH);
        center.add(bottomSplit, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    public void updateKpis(double total, double today, double avg, double monthly, double monthlyAvg) {
        lblTotalRevenue.setText(String.format("R$ %.2f", total));
        lblTodayRevenue.setText(String.format("R$ %.2f", today));
        lblAverageRevenue.setText(String.format("R$ %.2f", avg));
        lblMonthlyRevenue.setText(String.format("R$ %.2f", monthly));
        lblMonthlyAverage.setText(String.format("R$ %.2f", monthlyAvg));
    }

    public void updateRanking(List<ClientRevenue> clients) {
        rankingModel.setRowCount(0);
        int rank = 1;
        for (ClientRevenue c : clients) {
            rankingModel.addRow(new Object[]{
                    rank++,
                    c.getClientId(),
                    c.getClientName(),
                    c.getVisits(),
                    String.format("R$ %.2f", c.getRevenue())
            });
        }
    }

    public void updateChart(Map<String, Double> byType) {
        categoryChart.setData(byType);
    }

    public String getYear() { return txtYear.getText().trim(); }
    public String getMonth() { return txtMonth.getText().trim(); }

    public void addCalculateListener(ActionListener l) { btnCalculate.addActionListener(l); }
    public void addExportCsvListener(ActionListener l) { btnExportCsv.addActionListener(l); }

    public void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.ERROR_MESSAGE);
    }
}
