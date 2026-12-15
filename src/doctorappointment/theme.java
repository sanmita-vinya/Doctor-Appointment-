
package doctorappointment;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.function.IntConsumer;

/**
 * Dusty Rose + Burgundy Healthcare Theme
 * Light appearance for Doctor Appointment System.
 */
public class theme {

    // ==============================
    // MAIN COLOUR PALETTE
    // ==============================

    public static final Color BG =
            new Color(0xFBF3F4);

    public static final Color TEXT =
            new Color(0x392B32);

    public static final Color SUBTEXT =
            new Color(0x907D85);

    public static final Color PRIMARY =
            new Color(0x633B4B);

    public static final Color SECONDARY =
            new Color(0xEBD3D9);

    public static final Color WHITE =
            Color.WHITE;

    public static final Color DANGER =
            new Color(0xF1C6CE);

    public static final Color SUCCESS =
            new Color(0xD5E8DC);

    public static final Color GOLD =
            new Color(0xD6A64B);

    public static final Color STAR_EMPTY =
            new Color(0xE8DDE0);

    // ==============================
    // ADDITIONAL COLOURS
    // ==============================

    public static final Color BURGUNDY =
            new Color(0x633B4B);

    public static final Color DUSTY_ROSE =
            new Color(0xAD7184);

    public static final Color BLUSH =
            new Color(0xEBD3D9);

    public static final Color LIGHT_PINK =
            new Color(0xFBF3F4);

    public static final Color PALE_ROSE =
            new Color(0xF5E5E9);

    public static final Color BORDER =
            new Color(0xE8D5DB);

    public static final Color HOVER =
            new Color(0x875669);

    // Card colours
    public static final Color[] CARD_COLORS = {
        new Color(0xF5E5E9),
        new Color(0xEBD3D9),
        new Color(0xF8E8EB),
        new Color(0xF1DEE4),
        new Color(0xF7EDEF),
        new Color(0xE9D7DE)
    };

    // ==============================
    // FONT SETTINGS
    // ==============================

    public static Font font(int size, boolean bold) {

        return new Font(
                "SansSerif",
                bold ? Font.BOLD : Font.PLAIN,
                size
        );
    }

    // ==============================
    // LABEL COMPONENT
    // ==============================

    public static JLabel label(
            String text,
            int size,
            boolean bold,
            Color color
    ) {

        JLabel l = new JLabel(text);

        l.setFont(font(size, bold));
        l.setForeground(color);

        return l;
    }

    // ==============================
    // TEXT FIELD
    // ==============================

    public static JTextField textfield() {

        JTextField f = new JTextField();

        styleField(f);

        return f;
    }

    // ==============================
    // PASSWORD FIELD
    // ==============================

    public static JPasswordField passwordfield() {

        JPasswordField f = new JPasswordField();

        styleField(f);

        return f;
    }

    // ==============================
    // FIELD STYLING
    // ==============================

    private static void styleField(JTextField f) {

        f.setFont(font(14, false));

        f.setForeground(TEXT);
        f.setBackground(WHITE);
        f.setCaretColor(PRIMARY);

        f.setBorder(
                BorderFactory.createCompoundBorder(

                    BorderFactory.createLineBorder(
                            BORDER, 1, true
                    ),

                    BorderFactory.createEmptyBorder(
                            8, 12, 8, 12
                    )
                )
        );
    }

    // ==============================
    // COLOUR SHADE HELPER
    // ==============================

    private static Color shade(Color c, double f) {

        return new Color(
                Math.max(0, Math.min(255,
                        (int) (c.getRed() * f))),

                Math.max(0, Math.min(255,
                        (int) (c.getGreen() * f))),

                Math.max(0, Math.min(255,
                        (int) (c.getBlue() * f)))
        );
    }

    // ==============================
    // ROUNDED PANEL
    // ==============================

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

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(bg);

            g2.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    arc, arc
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // ==============================
    // ROUNDED BUTTON
    // ==============================

    public static class roundedbutton extends JButton {

        private final Color base;

        public roundedbutton(String text, Color base) {

            super(text);

            this.base = base;

            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);

            setForeground(WHITE);
            setFont(font(14, true));

            setCursor(
                    Cursor.getPredefinedCursor(
                            Cursor.HAND_CURSOR
                    )
            );

            setBorder(
                    BorderFactory.createEmptyBorder(
                            10, 22, 10, 22
                    )
            );
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            Color buttonColor = getModel().isRollover()
                    ? shade(base, 0.90)
                    : base;

            g2.setColor(buttonColor);

            g2.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    22, 22
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // ==============================
    // DOCTOR AVATAR
    // ==============================

    public static class avatar extends JComponent {

        private final String initials;
        private final Color color;
        private final int size;

        public avatar(
                String doctorName,
                Color color,
                int size
        ) {

            this.color = color;
            this.size = size;

            StringBuilder sb = new StringBuilder();

            for (String part :
                    doctorName.replace("Dr.", "")
                            .trim().split("\\s+")) {

                if (sb.length() < 2 && !part.isEmpty()) {

                    sb.append(part.charAt(0));
                }
            }

            this.initials = sb.toString().toUpperCase();

            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            g2.setColor(color);

            g2.fillOval(
                    0, 0,
                    size - 1, size - 1
            );

            g2.setColor(BURGUNDY);

            g2.setFont(font(size / 3, true));

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(
                    initials,
                    (size - fm.stringWidth(initials)) / 2,
                    (size - fm.getHeight()) / 2
                            + fm.getAscent()
            );

            g2.dispose();
        }
    }

    // ==============================
    // STAR RATING COMPONENT
    // ==============================

    public static class stars extends JComponent {

        private static final int GAP = 3;

        private double rating;
        private double hover = -1;

        private final int size;

        public stars(double rating, int size) {

            this(rating, size, null);
        }

        public stars(
                double rating,
                int size,
                IntConsumer onPick
        ) {

            this.rating = rating;
            this.size = size;

            Dimension d = new Dimension(
                    size * 5 + GAP * 4,
                    size
            );

            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);

            if (onPick != null) {

                setCursor(
                        Cursor.getPredefinedCursor(
                                Cursor.HAND_CURSOR
                        )
                );

                addMouseListener(new MouseAdapter() {

                    @Override
                    public void mouseClicked(MouseEvent e) {

                        onPick.accept(starAt(e.getX()));
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {

                        hover = -1;
                        repaint();
                    }
                });

                addMouseMotionListener(
                        new MouseMotionAdapter() {

                    @Override
                    public void mouseMoved(MouseEvent e) {

                        hover = starAt(e.getX());
                        repaint();
                    }
                });
            }
        }

        private int starAt(int x) {

            return Math.max(
                    1,
                    Math.min(
                            5,
                            x / (size + GAP) + 1
                    )
            );
        }

        public void setRating(double r) {

            this.rating = r;
            repaint();
        }

        private Path2D.Double starShape(
                double x,
                double y,
                double s
        ) {

            Path2D.Double p = new Path2D.Double();

            double cx = x + s / 2;
            double cy = y + s / 2;

            double outer = s / 2;
            double inner = s / 5;

            for (int i = 0; i < 10; i++) {

                double r = (i % 2 == 0)
                        ? outer : inner;

                double a = -Math.PI / 2
                        + i * Math.PI / 5;

                double px = cx + r * Math.cos(a);
                double py = cy + r * Math.sin(a);

                if (i == 0) {

                    p.moveTo(px, py);

                } else {

                    p.lineTo(px, py);
                }
            }

            p.closePath();

            return p;
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            double shown = hover > 0
                    ? hover : rating;

            for (int i = 0; i < 5; i++) {

                int x = i * (size + GAP);

                Path2D.Double star =
                        starShape(x, 0, size);

                g2.setColor(STAR_EMPTY);
                g2.fill(star);

                double part = Math.max(
                        0,
                        Math.min(1, shown - i)
                );

                if (part > 0) {

                    Shape old = g2.getClip();

                    g2.clip(
                            new Rectangle2D.Double(
                                    x, 0,
                                    size * part, size
                            )
                    );

                    g2.setColor(GOLD);
                    g2.fill(star);

                    g2.setClip(old);
                }
            }

            g2.dispose();
        }
    }
}
