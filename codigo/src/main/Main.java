package main;

import java.awt.EventQueue;

import controller.MainMenuController;
import dao.ParkDao;
import model.Park;
import model.RevenueTracker;
import view.MainMenuView;

public class Main {

    public static void main(String[] args) {
        Park park = new Park(5, 6);

        RevenueTracker revenueTracker = new RevenueTracker(park);
        park.setRevenueTracker(revenueTracker);

        // Try to load saved local file data; if empty, seed realistic demo data
        ParkDao parkDao = new ParkDao();
        parkDao.loadPark(park);
        if (park.getClients().isEmpty()) {
            park.seedDemoData();
        }

        runGraphicalInterface(park);
    }

    private static void runGraphicalInterface(Park park) {
        EventQueue.invokeLater(() -> {
            MainMenuView mainMenu = new MainMenuView(park.getRows(), park.getColumns());
            new MainMenuController(mainMenu, park);
            mainMenu.setVisible(true);
        });
    }
}
