package view;

import model.Park;
import model.PricingConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

public class SettingsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private JLabel lblCurrentSize;
    private JTextField txtRows;
    private JTextField txtCols;
    private JButton btnApplySize;

    private JTextField txtFractionPrice;
    private JTextField txtMaxDailyPrice;
    private JTextField txtGracePeriod;
    private JTextField txtEvFee;
    private JTextField txtMonthlyFee;
    private JButton btnSavePricing;

    private JButton btnSaveBackup;
    private JButton btnSeedDemo;

    public SettingsPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_CANVAS);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        add(UIUtils.createPageHeader(
                "Configurações & Tarifas",
                "Personalize o layout do estacionamento, tabela de preços, carência gratuita e planos"
        ), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);

        // Card 1: Pricing
        UIUtils.RoundedPanel pricingCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        pricingCard.setLayout(new BorderLayout(0, 14));
        pricingCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblPricing = new JLabel("Tabela de Tarifas & Regras");
        lblPricing.setFont(Theme.FONT_SECTION);
        lblPricing.setForeground(Theme.TEXT_PRIMARY);
        pricingCard.add(lblPricing, BorderLayout.NORTH);

        JPanel pricingForm = new JPanel(new GridLayout(5, 2, 10, 12));
        pricingForm.setOpaque(false);

        pricingForm.add(createLabel("Fração 15 min (R$):"));
        txtFractionPrice = UIUtils.createTextField(10);
        pricingForm.add(txtFractionPrice);

        pricingForm.add(createLabel("Teto Diário Máximo (R$):"));
        txtMaxDailyPrice = UIUtils.createTextField(10);
        pricingForm.add(txtMaxDailyPrice);

        pricingForm.add(createLabel("Carência Gratuita (min):"));
        txtGracePeriod = UIUtils.createTextField(10);
        pricingForm.add(txtGracePeriod);

        pricingForm.add(createLabel("Taxa Recarga Elétrica (R$):"));
        txtEvFee = UIUtils.createTextField(10);
        pricingForm.add(txtEvFee);

        pricingForm.add(createLabel("Plano Mensalista (R$/mês):"));
        txtMonthlyFee = UIUtils.createTextField(10);
        pricingForm.add(txtMonthlyFee);

        pricingCard.add(pricingForm, BorderLayout.CENTER);
        btnSavePricing = UIUtils.createSuccessButton("Salvar Tarifas");
        pricingCard.add(btnSavePricing, BorderLayout.SOUTH);

        // Right column: Size + Backup
        JPanel rightCol = new JPanel();
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setOpaque(false);

        UIUtils.RoundedPanel sizeCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        sizeCard.setLayout(new BorderLayout(0, 12));
        sizeCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblSize = new JLabel("Dimensões do Estacionamento");
        lblSize.setFont(Theme.FONT_SECTION);
        lblSize.setForeground(Theme.TEXT_PRIMARY);
        sizeCard.add(lblSize, BorderLayout.NORTH);

        JPanel sizeForm = new JPanel(new GridLayout(3, 2, 10, 10));
        sizeForm.setOpaque(false);

        sizeForm.add(createLabel("Dimensão Atual:"));
        lblCurrentSize = new JLabel("5 x 5 (25 vagas)");
        lblCurrentSize.setFont(Theme.FONT_BODY_BOLD);
        lblCurrentSize.setForeground(Theme.PRIMARY);
        sizeForm.add(lblCurrentSize);

        sizeForm.add(createLabel("Fileiras (4 a 20):"));
        txtRows = UIUtils.createTextField(8);
        sizeForm.add(txtRows);

        sizeForm.add(createLabel("Colunas (4 a 20):"));
        txtCols = UIUtils.createTextField(8);
        sizeForm.add(txtCols);

        sizeCard.add(sizeForm, BorderLayout.CENTER);
        btnApplySize = UIUtils.createPrimaryButton("Redimensionar Estacionamento");
        sizeCard.add(btnApplySize, BorderLayout.SOUTH);

        UIUtils.RoundedPanel dataCard = new UIUtils.RoundedPanel(14, Theme.CARD_BG);
        dataCard.setLayout(new BorderLayout(0, 12));
        dataCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblData = new JLabel("Persistência & Dados");
        lblData.setFont(Theme.FONT_SECTION);
        lblData.setForeground(Theme.TEXT_PRIMARY);
        dataCard.add(lblData, BorderLayout.NORTH);

        JLabel lblDesc = new JLabel("<html>Salve o estado atual das vagas em arquivo local ou carregue dados de demonstração para testar os gráficos e relatórios.</html>");
        lblDesc.setFont(Theme.FONT_BODY);
        lblDesc.setForeground(Theme.TEXT_SECONDARY);
        dataCard.add(lblDesc, BorderLayout.CENTER);

        JPanel dataBtns = new JPanel(new GridLayout(1, 2, 10, 0));
        dataBtns.setOpaque(false);
        btnSaveBackup = UIUtils.createNeutralButton("Salvar Arquivo Local");
        btnSeedDemo = UIUtils.createWarningButton("Carregar Dados Demo");
        dataBtns.add(btnSaveBackup);
        dataBtns.add(btnSeedDemo);
        dataCard.add(dataBtns, BorderLayout.SOUTH);

        rightCol.add(sizeCard);
        rightCol.add(Box.createVerticalStrut(16));
        rightCol.add(dataCard);

        grid.add(pricingCard);
        grid.add(rightCol);
        add(grid, BorderLayout.CENTER);
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BODY_BOLD);
        l.setForeground(Theme.TEXT_SECONDARY);
        return l;
    }

    public void refreshData(Park park) {
        lblCurrentSize.setText(park.getRows() + " x " + park.getColumns() + " (" + park.getTotalSpots() + " vagas)");
        txtRows.setText(String.valueOf(park.getRows()));
        txtCols.setText(String.valueOf(park.getColumns()));

        PricingConfig cfg = park.getPricingConfig();
        txtFractionPrice.setText(String.format("%.2f", cfg.getFractionPrice()).replace(",", "."));
        txtMaxDailyPrice.setText(String.format("%.2f", cfg.getMaxDailyPrice()).replace(",", "."));
        txtGracePeriod.setText(String.valueOf(cfg.getGracePeriodMinutes()));
        txtEvFee.setText(String.format("%.2f", cfg.getElectricChargingFee()).replace(",", "."));
        txtMonthlyFee.setText(String.format("%.2f", cfg.getMonthlyPlanPrice()).replace(",", "."));
    }

    public String getRowsInput() { return txtRows.getText().trim(); }
    public String getColsInput() { return txtCols.getText().trim(); }
    public String getFractionPriceInput() { return txtFractionPrice.getText().trim().replace(",", "."); }
    public String getMaxDailyPriceInput() { return txtMaxDailyPrice.getText().trim().replace(",", "."); }
    public String getGracePeriodInput() { return txtGracePeriod.getText().trim(); }
    public String getEvFeeInput() { return txtEvFee.getText().trim().replace(",", "."); }
    public String getMonthlyFeeInput() { return txtMonthlyFee.getText().trim().replace(",", "."); }

    public void addApplySizeListener(ActionListener l) { btnApplySize.addActionListener(l); }
    public void addSavePricingListener(ActionListener l) { btnSavePricing.addActionListener(l); }
    public void addSaveBackupListener(ActionListener l) { btnSaveBackup.addActionListener(l); }
    public void addSeedDemoListener(ActionListener l) { btnSeedDemo.addActionListener(l); }

    public void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
