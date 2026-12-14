package doctorappointment;

import javax.swing.*;
import java.awt.*;

/** Pastel colours, fonts and small reusable UI components. */
public class theme {
    public static final Color BG        = new Color(0xFFF9F3);
    public static final Color TEXT      = new Color(0x4A4458);
    public static final Color SUBTEXT   = new Color(0x8A8499);
    public static final Color LAVENDER  = new Color(0xE6DFF7);
    public static final Color MINT      = new Color(0xD5F2E3);
    public static final Color PEACH     = new Color(0xFFE3D3);
    public static final Color PINK      = new Color(0xFADCE5);
    public static final Color SKY       = new Color(0xD3E8F8);
    public static final Color LEMON     = new Color(0xFFF1C1);
    public static final Color PRIMARY   = new Color(0xC3B1F0);   // main button colour
    public static final Color SECONDARY = new Color(0xE9E4F3);   // back / cancel buttons
    public static final Color DANGER    = new Color(0xF8C5CC);
    public static final Color WHITE     = Color.WHITE;

    public static final Color[] CARD_COLORS = {LAVENDER, MINT, PEACH, PINK, SKY, LEMON};

    public static Font font(int size, boolean bold) {
        return new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size);
    }

    public static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(size, bold));
        l.setForeground(color);
        return l;
    }

    private static Color shade(Color c, double f) {
        return new Color(Math.max(0, (int) (c.getRed() * f)),
                Math.max(0, (int) (c.getGreen() * f)),
                Math.max(0, (int) (c.getBlue() * f)));
    }

    /** Panel with rounded corners and a solid pastel background. */
    public static class roundedpanel extends JPanel {
        private final Color bg;
        private final int arc;

        public roundedpanel(Color bg, int arc) {
            this.bg = bg;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Rounded pastel button with a hover effect. */
    public static class roundedbutton extends JButton {
        private final Color base;

        public roundedbutton(String text, Color base) {
            super(text);
            this.base = base;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(TEXT);
            setFont(font(14, true));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover() ? shade(base, 0.93) : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Circle showing the doctor's initials. */
    public static class avatar extends JComponent {
        private final String initials;
        private final Color color;
        private final int size;

        public avatar(String doctorName, Color color, int size) {
            this.color = color;
            this.size = size;
            StringBuilder sb = new StringBuilder();
            for (String part : doctorName.replace("Dr.", "").trim().split("\\s+")) {
                if (sb.length() < 2 && !part.isEmpty()) sb.append(part.charAt(0));
            }
            this.initials = sb.toString().toUpperCase();
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(0, 0, size - 1, size - 1);
            g2.setColor(TEXT);
            g2.setFont(font(size / 3, true));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initials, (size - fm.stringWidth(initials)) / 2,
                    (size - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
