package view;

import java.awt.Color;
import java.awt.Font;

public final class Theme {
    private Theme() {}

    // Core surface colors
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);        // Slate 900
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);     // Slate 800
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);   // Blue 600
    public static final Color SIDEBAR_TEXT = new Color(203, 213, 225);   // Slate 300
    public static final Color SIDEBAR_TEXT_ACTIVE = Color.WHITE;

    public static final Color BG_CANVAS = new Color(241, 245, 249);      // Slate 100
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);   // Slate 200
    public static final Color BORDER_FOCUS = new Color(59, 130, 246);    // Blue 500

    // Text colors
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);      // Slate 900
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139); // Slate 500
    public static final Color TEXT_MUTED = new Color(148, 163, 184);     // Slate 400

    // Semantic brand colors
    public static final Color PRIMARY = new Color(37, 99, 235);          // Blue 600
    public static final Color PRIMARY_HOVER = new Color(29, 78, 216);    // Blue 700
    public static final Color SUCCESS = new Color(16, 185, 129);         // Emerald 500
    public static final Color SUCCESS_DARK = new Color(5, 150, 105);     // Emerald 600
    public static final Color DANGER = new Color(239, 68, 68);           // Red 500
    public static final Color DANGER_DARK = new Color(220, 38, 38);      // Red 600
    public static final Color WARNING = new Color(245, 158, 11);         // Amber 500
    public static final Color INFO = new Color(6, 182, 212);             // Cyan 500
    public static final Color PURPLE = new Color(139, 92, 246);          // Violet 500
    public static final Color NEUTRAL_BTN = new Color(71, 85, 105);      // Slate 600

    // Parking spot colors (fill + border)
    public static final Color SPOT_VIP_BG = new Color(254, 243, 199);
    public static final Color SPOT_VIP_BORDER = new Color(217, 119, 6);

    public static final Color SPOT_EV_BG = new Color(207, 250, 254);
    public static final Color SPOT_EV_BORDER = new Color(8, 145, 178);

    public static final Color SPOT_ELDER_BG = new Color(219, 234, 254);
    public static final Color SPOT_ELDER_BORDER = new Color(37, 99, 235);

    public static final Color SPOT_PCD_BG = new Color(237, 233, 254);
    public static final Color SPOT_PCD_BORDER = new Color(124, 58, 237);

    public static final Color SPOT_REGULAR_BG = new Color(220, 252, 231);
    public static final Color SPOT_REGULAR_BORDER = new Color(22, 163, 74);

    public static final Color SPOT_RESERVED_BG = new Color(255, 237, 213);
    public static final Color SPOT_RESERVED_BORDER = new Color(234, 88, 12);

    public static final Color SPOT_OCCUPIED_BG = new Color(254, 226, 226);
    public static final Color SPOT_OCCUPIED_BORDER = new Color(220, 38, 38);

    public static final Color SPOT_SELECTED_BORDER = new Color(15, 23, 42);

    // Typography
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_KPI = new Font(FONT_FAMILY, Font.BOLD, 26);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 13);
}
