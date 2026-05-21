package ui.gui.theme;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Compact legend row: color dot + label.
 */
public class LegendItem extends JPanel {

    private final Color swatchColor;

    /**
     * @param color swatch color
     * @param label legend text
     */
    public LegendItem(Color color, String label) {
        super(new FlowLayout(FlowLayout.LEFT, 6, 0));
        setOpaque(false);
        this.swatchColor = color;
        JLabel text = new JLabel(label);
        text.setFont(AppTheme.uiFont(AppTheme.SIZE_SMALL));
        text.setForeground(AppTheme.TEXT);
        add(new Swatch());
        add(text);
    }

    private class Swatch extends JPanel {
        Swatch() {
            setOpaque(false);
            setPreferredSize(new Dimension(12, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(swatchColor);
            g2.fillOval(0, 0, 11, 11);
            g2.setColor(AppTheme.BORDER);
            g2.drawOval(0, 0, 11, 11);
            g2.dispose();
        }
    }
}
