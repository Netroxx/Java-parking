package controller;

import dao.ParkDao;
import model.Park;
import model.PricingConfig;
import view.SettingsPanel;

public class SettingsController {
    private SettingsPanel view;
    private Park park;
    private Runnable onDataChanged;

    public SettingsController(SettingsPanel view, Park park, Runnable onDataChanged) {
        this.view = view;
        this.park = park;
        this.onDataChanged = onDataChanged;

        view.addApplySizeListener(e -> applySize());
        view.addSavePricingListener(e -> savePricing());
        view.addSaveBackupListener(e -> saveBackup());
        view.addSeedDemoListener(e -> seedDemo());

        refresh();
    }

    public void refresh() {
        view.refreshData(park);
    }

    private void applySize() {
        try {
            int rows = Integer.parseInt(view.getRowsInput());
            int cols = Integer.parseInt(view.getColsInput());
            if (!park.verifySize(rows) || !park.verifySize(cols)) {
                view.showError("Informe dimensões entre 4 e 20.");
                return;
            }
            park.resizePark(rows, cols);
            refresh();
            notifyChange();
            view.showSuccess("Estacionamento redimensionado para " + rows + " x " + cols + " (" + (rows * cols) + " vagas)!");
        } catch (NumberFormatException ex) {
            view.showError("Informe números inteiros válidos para fileiras e colunas.");
        }
    }

    private void savePricing() {
        try {
            double fraction = Double.parseDouble(view.getFractionPriceInput());
            double maxDaily = Double.parseDouble(view.getMaxDailyPriceInput());
            int grace = Integer.parseInt(view.getGracePeriodInput());
            double evFee = Double.parseDouble(view.getEvFeeInput());
            double monthly = Double.parseDouble(view.getMonthlyFeeInput());

            if (fraction <= 0 || maxDaily <= 0 || grace < 0 || evFee < 0 || monthly < 0) {
                view.showError("Verifique se os valores informados são válidos.");
                return;
            }

            PricingConfig cfg = park.getPricingConfig();
            cfg.setFractionPrice(fraction);
            cfg.setMaxDailyPrice(maxDaily);
            cfg.setGracePeriodMinutes(grace);
            cfg.setElectricChargingFee(evFee);
            cfg.setMonthlyPlanPrice(monthly);

            refresh();
            notifyChange();
            view.showSuccess("Tabela de tarifas atualizada com sucesso!");
        } catch (NumberFormatException ex) {
            view.showError("Informe valores numéricos válidos para as tarifas.");
        }
    }

    private void saveBackup() {
        ParkDao dao = new ParkDao();
        dao.savePark(park);
        view.showSuccess("Estado atual salvo em arquivo local (parkdao.txt).");
    }

    private void seedDemo() {
        if (!park.getClients().isEmpty()) {
            view.showError("Já existem clientes cadastrados. Os dados de demonstração são carregados apenas quando o sistema está vazio.");
            return;
        }
        park.seedDemoData();
        refresh();
        notifyChange();
        view.showSuccess("Dados de demonstração carregados com sucesso!");
    }

    private void notifyChange() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
