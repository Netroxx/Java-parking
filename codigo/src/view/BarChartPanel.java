package view;

import javax.swing.JPanel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class BarChartPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private String title;
    private String valuePrefix;
    private Map<String, Double> data = new LinkedHashMap<>();
    private Color[] palette = new Color[]{
            Theme.WARNING,
            Theme.INFO,
            Theme.PRIMARY,
            Theme.PURPLE,
            Theme.SUCCESS
    };

    public BarChartPanel(String title, String valuePrefix) {
        this.title = title;
        this.valuePrefix = valuePrefix != null ? valuePrefix : "";
        setOpaque(false);
        setPreferredSize(new Dimension(360, 210));
    }

    public void setData(Map<String, Double> newData) {
        this.data = new LinkedHashMap<>();
        if (newData != null) {
            this.data.putAll(newData);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Title
        g2.setFont(Theme.FONT_SECTION);
        g2.setColor(Theme.TEXT_PRIMARY);
        g2.drawString(title, 6, 20);

        if (data.isEmpty()) {
            g2.setFont(Theme.FONT_BODY);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString("Sem dados para exibir", 6, h / 2);
            g2.dispose();
            return;
        }

        double maxVal = 1.0;
        for (Double v : data.values()) {
            if (v != null && v > maxVal) {
                maxVal = v;
            }
        }

        int topPad = 42;
        int bottomPad = 34;
        int leftPad = 14;
        int rightPad = 14;
        int chartH = Math.max(40, h - topPad - bottomPad);
        int chartW = Math.max(60, w - leftPad - rightPad);

        // Baseline
        g2.setColor(Theme.BORDER_LIGHT);
        g2.drawLine(leftPad, topPad + chartH, leftPad + chartW, topPad + chartH);

        int count = data.size();
        int slotW = chartW / count;
        int barW = Math.min(54, Math.max(22, slotW - 20));

        int idx = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            double val = entry.getValue() != null ? entry.getValue() : 0.0;
            int barH = (int) Math.round((val / maxVal) * (chartH - 18));
            int x = leftPad + idx * slotW + (slotW - barW) / 2;
            int y = topPad + chartH - barH;

            Color barColor = palette[idx % palette.length];
            g2.setColor(barColor);
            if (barH > 0) {
                g2.fillRoundRect(x, y, barW, barH, 8, 8);
            } else {
                g2.fillRoundRect(x, topPad + chartH - 3, barW, 3, 2, 2);
            }

            // Value text above bar
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_PRIMARY);
            String valStr = valuePrefix.isEmpty()
                    ? String.format("%.0f", val)
                    : String.format("%s%.2f", valuePrefix, val);
            FontMetrics fm = g2.getFontMetrics();
            int valW = fm.stringWidth(valStr);
            g2.drawString(valStr, x + (barW - valW) / 2, Math.max(topPad + 10, y - 6));

            // Category label below baseline
            g2.setColor(Theme.TEXT_SECONDARY);
            String label = entry.getKey();
            int lblW = fm.stringWidth(label);
            g2.drawString(label, x + (barW - lblW) / 2, topPad + chartH + 18);

            idx++;
        }

        g2.dispose();
    }
}
