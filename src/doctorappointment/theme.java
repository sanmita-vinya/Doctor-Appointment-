package doctorappointment;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.function.IntConsumer;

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
    public static final Color GOLD      = new Color(0xF2B33D);   // filled star
    public static final Color STAR_EMPTY = new Color(255, 255, 255, 190);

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

    /** Styled text field used in the forms. */
    public static JTextField textfield() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    public static JPasswordField passwordfield() {
        JPasswordField f = new JPasswordField();
        styleField(f);
        return f;
    }

    private static void styleField(JTextField f) {
        f.setFont(font(14, false));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE3D9D0), 1, true),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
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

    /**
     * Row of 5 stars. Shows a rating (partial stars allowed, e.g. 4.6).
     * If an IntConsumer is given, the stars are clickable (1 to 5).
     */
    public static class stars extends JComponent {
        private static final int GAP = 3;
        private double rating;
        private double hover = -1;
        private final int size;

        public stars(double rating, int size) {
            this(rating, size, null);
        }

        public stars(double rating, int size, IntConsumer onPick) {
            this.rating = rating;
            this.size = size;
            Dimension d = new Dimension(size * 5 + GAP * 4, size);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            if (onPick != null) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) { onPick.accept(starAt(e.getX())); }
                    @Override public void mouseExited(MouseEvent e) { hover = -1; repaint(); }
                });
                addMouseMotionListener(new MouseMotionAdapter() {
                    @Override public void mouseMoved(MouseEvent e) { hover = starAt(e.getX()); repaint(); }
                });
            }
        }

        private int starAt(int x) {
            return Math.max(1, Math.min(5, x / (size + GAP) + 1));
        }

        public void setRating(double r) {
            this.rating = r;
            repaint();
        }

        private Path2D.Double starShape(double x, double y, double s) {
            Path2D.Double p = new Path2D.Double();
            double cx = x + s / 2, cy = y + s / 2, outer = s / 2, inner = s / 5;
            for (int i = 0; i < 10; i++) {
                double r = (i % 2 == 0) ? outer : inner;
                double a = -Math.PI / 2 + i * Math.PI / 5;
                double px = cx + r * Math.cos(a), py = cy + r * Math.sin(a);
                if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
            }
            p.closePath();
            return p;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double shown = hover > 0 ? hover : rating;
            for (int i = 0; i < 5; i++) {
                int x = i * (size + GAP);
                Path2D.Double star = starShape(x, 0, size);
                g2.setColor(STAR_EMPTY);
                g2.fill(star);
                double part = Math.max(0, Math.min(1, shown - i));
                if (part > 0) {
                    Shape old = g2.getClip();
                    g2.clip(new Rectangle2D.Double(x, 0, size * part, size));
                    g2.setColor(GOLD);
                    g2.fill(star);
                    g2.setClip(old);
                }
            }
            g2.dispose();
        }
    }
}