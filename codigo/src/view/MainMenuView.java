package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainMenuView extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final String PAGE_DASHBOARD = "DASHBOARD";
    public static final String PAGE_MAP = "MAP";
    public static final String PAGE_CLIENTS = "CLIENTS";
    public static final String PAGE_RESERVATIONS = "RESERVATIONS";
    public static final String PAGE_HISTORY = "HISTORY";
    public static final String PAGE_REVENUE = "REVENUE";
    public static final String PAGE_SETTINGS = "SETTINGS";

    private CardLayout cardLayout;
    private JPanel workspacePanel;
    private Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activePage = PAGE_DASHBOARD;

    private DashboardPanel dashboardPanel;
    private ParkingSpotsPanel parkingSpotsPanel;
    private ClientsVehiclesPanel clientsVehiclesPanel;
    private ReservationsPanel reservationsPanel;
    private ParkingHistoryPanel parkingHistoryPanel;
    private RevenuePanel revenuePanel;
    private SettingsPanel settingsPanel;

    public MainMenuView() {
        this(5, 5);
    }

    public MainMenuView(int rows, int cols) {
        UIUtils.applyGlobalLookAndFeel();
        setTitle("Java Parking Pro — Gestão Inteligente de Estacionamento");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 740));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_CANVAS);
        setContentPane(root);

        // Sidebar
        root.add(buildSidebar(), BorderLayout.WEST);

        // Main Workspace (CardLayout)
        cardLayout = new CardLayout();
        workspacePanel = new JPanel(cardLayout);
        workspacePanel.setBackground(Theme.BG_CANVAS);

        dashboardPanel = new DashboardPanel();
        parkingSpotsPanel = new ParkingSpotsPanel(rows, cols);
        clientsVehiclesPanel = new ClientsVehiclesPanel();
        reservationsPanel = new ReservationsPanel();
        parkingHistoryPanel = new ParkingHistoryPanel();
        revenuePanel = new RevenuePanel();
        settingsPanel = new SettingsPanel();

        workspacePanel.add(dashboardPanel, PAGE_DASHBOARD);
        workspacePanel.add(parkingSpotsPanel, PAGE_MAP);
        workspacePanel.add(clientsVehiclesPanel, PAGE_CLIENTS);
        workspacePanel.add(reservationsPanel, PAGE_RESERVATIONS);
        workspacePanel.add(parkingHistoryPanel, PAGE_HISTORY);
        workspacePanel.add(revenuePanel, PAGE_REVENUE);
        workspacePanel.add(settingsPanel, PAGE_SETTINGS);

        root.add(workspacePanel, BorderLayout.CENTER);
        setActivePage(PAGE_DASHBOARD);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(235, 760));
        sidebar.setBorder(new EmptyBorder(22, 14, 18, 14));

        // Brand block
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(0, 8, 24, 8));

        JLabel lblLogo = new JLabel("JAVA PARKING");
        lblLogo.setFont(new Font(Theme.FONT_FAMILY, Font.BOLD, 20));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblTag = new JLabel("Smart Parking Management");
        lblTag.setFont(Theme.FONT_SMALL);
        lblTag.setForeground(Theme.TEXT_MUTED);

        brand.add(lblLogo);
        brand.add(Box.createVerticalStrut(3));
        brand.add(lblTag);
        sidebar.add(brand, BorderLayout.NORTH);

        // Navigation menu
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);

        addNavItem(navList, PAGE_DASHBOARD, "Painel Executivo");
        addNavItem(navList, PAGE_MAP, "Mapa de Vagas");
        addNavItem(navList, PAGE_CLIENTS, "Clientes & Veículos");
        addNavItem(navList, PAGE_RESERVATIONS, "Reservas");
        addNavItem(navList, PAGE_HISTORY, "Histórico");
        addNavItem(navList, PAGE_REVENUE, "Financeiro");
        addNavItem(navList, PAGE_SETTINGS, "Configurações");

        sidebar.add(navList, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(12, 8, 0, 8));

        JLabel lblAuthor = new JLabel("Pedro Marçal Ballesteros");
        lblAuthor.setFont(Theme.FONT_SMALL);
        lblAuthor.setForeground(Theme.TEXT_MUTED);

        JLabel lblVer = new JLabel("v2.0 • Java 17 Swing");
        lblVer.setFont(Theme.FONT_SMALL);
        lblVer.setForeground(new Color(100, 116, 139));

        footer.add(lblAuthor);
        footer.add(lblVer);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addNavItem(JPanel container, String pageKey, String label) {
        JButton btn = new JButton(label) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(Theme.SIDEBAR_TEXT);
        btn.setBackground(Theme.SIDEBAR_BG);
        btn.setBorder(new EmptyBorder(11, 14, 11, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!pageKey.equals(activePage)) {
                    btn.setBackground(Theme.SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!pageKey.equals(activePage)) {
                    btn.setBackground(Theme.SIDEBAR_BG);
                }
            }
        });

        navButtons.put(pageKey, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    public void setActivePage(String pageKey) {
        this.activePage = pageKey;
        cardLayout.show(workspacePanel, pageKey);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean isCurrent = entry.getKey().equals(pageKey);
            JButton b = entry.getValue();
            b.setBackground(isCurrent ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR_BG);
            b.setForeground(isCurrent ? Theme.SIDEBAR_TEXT_ACTIVE : Theme.SIDEBAR_TEXT);
        }
    }

    public void addNavListener(String pageKey, ActionListener listener) {
        JButton btn = navButtons.get(pageKey);
        if (btn != null) {
            btn.addActionListener(listener);
        }
    }

    public DashboardPanel getDashboardPanel() { return dashboardPanel; }
    public ParkingSpotsPanel getParkingSpotsPanel() { return parkingSpotsPanel; }
    public ClientsVehiclesPanel getClientsVehiclesPanel() { return clientsVehiclesPanel; }
    public ReservationsPanel getReservationsPanel() { return reservationsPanel; }
    public ParkingHistoryPanel getParkingHistoryPanel() { return parkingHistoryPanel; }
    public RevenuePanel getRevenuePanel() { return revenuePanel; }
    public SettingsPanel getSettingsPanel() { return settingsPanel; }

    // Legacy compatibility listeners
    public void addClientListener(ActionListener listener) { addNavListener(PAGE_CLIENTS, listener); }
    public void addVehicleListener(ActionListener listener) { addNavListener(PAGE_CLIENTS, listener); }
    public void addParkingSpotsListener(ActionListener listener) { addNavListener(PAGE_MAP, listener); }
    public void addParkingSizeListener(ActionListener listener) { addNavListener(PAGE_SETTINGS, listener); }
    public void addViewHistoryListener(ActionListener listener) { addNavListener(PAGE_HISTORY, listener); }
    public void addRevenueListener(ActionListener listener) { addNavListener(PAGE_REVENUE, listener); }
}
