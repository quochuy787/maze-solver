package ui.gui.theme;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;

/**
 * Flat rounded button with hover and pressed states.
 */
public class RoundedButton extends JButton {

    private static final int ARC = 14;

    private Color baseColor = AppTheme.ACCENT;
    private Color hoverColor = AppTheme.ACCENT_HOVER;
    private Color displayColor;
    private boolean hovered;

    /**
     * @param text button label
     */
    public RoundedButton(String text) {
        super(text);
        displayColor = baseColor;
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(AppTheme.uiFontBold(AppTheme.SIZE_CONTROL));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(148, 40));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hovered = true;
                    displayColor = hoverColor;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                displayColor = baseColor;
                repaint();
            }
        });
    }

    /**
     * @param base   normal background
     * @param hover  hover background
     */
    public void setColors(Color base, Color hover) {
        this.baseColor = base;
        this.hoverColor = hover;
        this.displayColor = hovered && isEnabled() ? hover : base;
        repaint();
    }   

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill = isEnabled() ? displayColor : AppTheme.BORDER;
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);

        if (getModel().isPressed() && isEnabled()) {
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        }

        g2.setColor(isEnabled() ? getForeground() : AppTheme.TEXT_MUTED);
        g2.setFont(getFont());
        String text = getText();
        int tw = g2.getFontMetrics().stringWidth(text);
        int th = g2.getFontMetrics().getAscent();
        g2.drawString(text, (getWidth() - tw) / 2, (getHeight() + th) / 2 - 2);

        g2.dispose();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        displayColor = enabled ? (hovered ? hoverColor : baseColor) : AppTheme.BORDER;
        setForeground(enabled ? Color.WHITE : AppTheme.TEXT_MUTED);
        repaint();
    }
}
