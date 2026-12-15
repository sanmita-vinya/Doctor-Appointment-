
package doctorappointment;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/** Home screen: search bar, login, doctor cards and My Appointments. */
public class homepanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("hh:mm a");

    private final appointmentmanager manager;
    private final Consumer<doctor> onDoctorSelected;
    private final Runnable onLogin, onLogout;

    private final JPanel appointmentList = new JPanel();
    private final JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));

    private final JLabel greeting =
            theme.label(" ", 14, true, theme.BURGUNDY);

    private final theme.roundedbutton loginBtn =
            new theme.roundedbutton("Login", theme.BURGUNDY);

    private final theme.roundedbutton logoutBtn =
            new theme.roundedbutton("Logout", theme.PALE_ROSE);

    /** Search box with a placeholder hint. */
    private final JTextField search = new JTextField() {

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (getText().isEmpty()) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                );

                g2.setColor(theme.SUBTEXT);
                g2.setFont(getFont());

                FontMetrics fm = g2.getFontMetrics();

                g2.drawString(
                        "Search doctors by name or specialization",
                        getInsets().left,
                        (getHeight() + fm.getAscent()
                                - fm.getDescent()) / 2
                );

                g2.dispose();
            }
        }
    };

    public homepanel(
            appointmentmanager manager,
            Consumer<doctor> onDoctorSelected,
            Runnable onLogin,
            Runnable onLogout) {

        this.manager = manager;
        this.onDoctorSelected = onDoctorSelected;
        this.onLogin = onLogin;
        this.onLogout = onLogout;

        setLayout(new BorderLayout(18, 18));
        setBackground(theme.BG);

        setBorder(
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        );

        add(buildHeader(), BorderLayout.NORTH);
        add(buildDoctorSection(), BorderLayout.CENTER);
        add(buildAppointmentSection(), BorderLayout.EAST);

        refresh();
    }

    // --------------------------------------------------
    // HEADER
    // --------------------------------------------------

    private JPanel buildHeader() {

        // Deep burgundy header background
        theme.roundedpanel header =
                new theme.roundedpanel(
                        new Color(0x542D3E), 28
                );

        header.setLayout(new BorderLayout(20, 0));

        header.setBorder(
                BorderFactory.createEmptyBorder(
                        18, 28, 18, 28
                )
        );

        // Left side: Clinic title and subtitle
        JPanel left = new JPanel();

        left.setOpaque(false);

        left.setLayout(
                new BoxLayout(left, BoxLayout.Y_AXIS)
        );

        JLabel title = theme.label(
                "MediCare Clinic",
                28,
                true,
                Color.WHITE
        );

        JLabel subtitle = theme.label(
                "Find a doctor and book your appointment",
                14,
                false,
                new Color(0xF5E5E9)
        );

        left.add(title);
        left.add(Box.createVerticalStrut(5));
        left.add(subtitle);

        // Search bar
        search.setFont(theme.font(14, false));
        search.setBackground(Color.WHITE);
        search.setForeground(theme.TEXT);
        search.setCaretColor(theme.BURGUNDY);

        search.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                theme.BORDER, 1, true
                        ),
                        BorderFactory.createEmptyBorder(
                                10, 14, 10, 14
                        )
                )
        );

        search.setPreferredSize(
                new Dimension(320, 44)
        );

        search.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        fillDoctorCards();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        fillDoctorCards();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        fillDoctorCards();
                    }
                }
        );

        // Login and logout actions
        loginBtn.setForeground(Color.WHITE);
        logoutBtn.setForeground(theme.BURGUNDY);

        loginBtn.addActionListener(e -> onLogin.run());
        logoutBtn.addActionListener(e -> onLogout.run());

        // Right side controls
        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );

        right.setOpaque(false);

        greeting.setForeground(Color.WHITE);

        right.add(search);
        right.add(greeting);
        right.add(loginBtn);
        right.add(logoutBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    // --------------------------------------------------
    // DOCTOR SECTION
    // --------------------------------------------------

    private JComponent buildDoctorSection() {

        JPanel section = new JPanel(
                new BorderLayout(0, 10)
        );

        section.setOpaque(false);

        JLabel heading = theme.label(
                "Our Doctors",
                20,
                true,
                theme.BURGUNDY
        );

        section.add(heading, BorderLayout.NORTH);

        grid.setOpaque(false);

        JPanel wrapper = new JPanel(
                new BorderLayout()
        );

        wrapper.setOpaque(false);
        wrapper.add(grid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);

        scroll.setBorder(null);
        scroll.setOpaque(false);

        scroll.getViewport().setOpaque(false);

        scroll.getVerticalScrollBar().setUnitIncrement(14);

        section.add(scroll, BorderLayout.CENTER);

        return section;
    }

    /** Fills the grid with doctor cards matching the search text. */
    private void fillDoctorCards() {

        String q = search.getText().trim().toLowerCase();

        grid.removeAll();

        List<doctor> doctors = manager.getDoctors();

        int shown = 0;

        for (int i = 0; i < doctors.size(); i++) {

            doctor d = doctors.get(i);

            boolean match =
                    q.isEmpty()
                    || d.getName().toLowerCase().contains(q)
                    || d.getSpecialization().toLowerCase().contains(q);

            if (!match) {
                continue;
            }

            grid.add(
                    buildDoctorCard(
                            d,
                            theme.CARD_COLORS[
                                    i % theme.CARD_COLORS.length
                            ]
                    )
            );

            shown++;
        }

        if (shown == 0) {

            grid.add(
                    theme.label(
                            "No doctors found for \""
                            + search.getText().trim() + "\"",
                            14,
                            false,
                            theme.SUBTEXT
                    )
            );
        }

        grid.revalidate();
        grid.repaint();
    }

    // --------------------------------------------------
    // DOCTOR CARD
    // --------------------------------------------------

    private JPanel buildDoctorCard(doctor d, Color color) {

        theme.roundedpanel card =
                new theme.roundedpanel(color, 26);

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 12, 16, 12
                )
        );

        card.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        // Doctor avatar
        theme.avatar pic =
                new theme.avatar(
                        d.getName(),
                        theme.PALE_ROSE,
                        66
                );

        pic.setAlignmentX(CENTER_ALIGNMENT);

        // Doctor name
        JLabel name = theme.label(
                d.getName(),
                15,
                true,
                theme.BURGUNDY
        );

        // Specialization
        JLabel spec = theme.label(
                d.getSpecialization(),
                13,
                false,
                theme.DUSTY_ROSE
        );

        // Experience
        JLabel exp = theme.label(
                d.getExperience() + " yrs experience",
                12,
                false,
                theme.TEXT
        );

        name.setAlignmentX(CENTER_ALIGNMENT);
        spec.setAlignmentX(CENTER_ALIGNMENT);
        exp.setAlignmentX(CENTER_ALIGNMENT);

        // Rating section
        JPanel rate = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER, 6, 0
                )
        );

        rate.setOpaque(false);

        rate.add(
                new theme.stars(
                        manager.getRating(d), 14
                )
        );

        rate.add(
                theme.label(
                        String.format(
                                "%.1f (%d)",
                                manager.getRating(d),
                                manager.getReviewCount(d)
                        ),
                        12,
                        true,
                        theme.TEXT
                )
        );

        rate.setAlignmentX(CENTER_ALIGNMENT);

        rate.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        rate.getPreferredSize().height
                )
        );

        // Add components
        card.add(pic);
        card.add(Box.createVerticalStrut(8));
        card.add(name);
        card.add(Box.createVerticalStrut(3));
        card.add(spec);
        card.add(Box.createVerticalStrut(6));
        card.add(rate);
        card.add(Box.createVerticalStrut(4));
        card.add(exp);

        // Click doctor card to view details
        MouseAdapter click = new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                onDoctorSelected.accept(d);
            }
        };

        addClick(card, click);

        return card;
    }

    private void addClick(Component c, MouseListener l) {

        c.addMouseListener(l);

        if (c instanceof Container) {

            for (Component child :
                    ((Container) c).getComponents()) {

                addClick(child, l);
            }
        }
    }

    // --------------------------------------------------
    // APPOINTMENT SECTION
    // --------------------------------------------------

    private JComponent buildAppointmentSection() {

        theme.roundedpanel box =
                new theme.roundedpanel(
                        theme.WHITE, 28
                );

        box.setLayout(
                new BorderLayout(0, 10)
        );

        box.setBorder(
                BorderFactory.createEmptyBorder(
                        18, 16, 18, 16
                )
        );

        box.setPreferredSize(
                new Dimension(340, 100)
        );

        JLabel heading = theme.label(
                "My Appointments",
                19,
                true,
                theme.BURGUNDY
        );

        box.add(heading, BorderLayout.NORTH);

        appointmentList.setLayout(
                new BoxLayout(
                        appointmentList,
                        BoxLayout.Y_AXIS
                )
        );

        appointmentList.setOpaque(false);

        JPanel wrapper = new JPanel(
                new BorderLayout()
        );

        wrapper.setOpaque(false);

        wrapper.add(
                appointmentList,
                BorderLayout.NORTH
        );

        JScrollPane scroll = new JScrollPane(wrapper);

        scroll.setBorder(null);
        scroll.setOpaque(false);

        scroll.getViewport().setOpaque(false);

        scroll.getVerticalScrollBar().setUnitIncrement(14);

        scroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        box.add(scroll, BorderLayout.CENTER);

        return box;
    }

    // --------------------------------------------------
    // REFRESH
    // --------------------------------------------------

    /** Rebuilds doctor cards and appointments after changes. */
    public void refresh() {

        user u = manager.getCurrentUser();

        boolean loggedIn = (u != null);

        greeting.setText(
                loggedIn ? "Hello, " + u.getName() : " "
        );

        greeting.setVisible(loggedIn);

        loginBtn.setVisible(!loggedIn);
        logoutBtn.setVisible(loggedIn);

        fillDoctorCards();

        appointmentList.removeAll();

        if (!loggedIn) {

            JLabel msg = theme.label(
                    "<html>Login to view and manage<br>your appointments.</html>",
                    13,
                    false,
                    theme.SUBTEXT
            );

            msg.setAlignmentX(LEFT_ALIGNMENT);

            theme.roundedbutton go =
                    new theme.roundedbutton(
                            "Login",
                            theme.BURGUNDY
                    );

            go.setForeground(Color.WHITE);
            go.setAlignmentX(LEFT_ALIGNMENT);

            go.addActionListener(
                    e -> onLogin.run()
            );

            appointmentList.add(msg);

            appointmentList.add(
                    Box.createVerticalStrut(12)
            );

            appointmentList.add(go);

        } else {

            List<appointment> list =
                    manager.getMyAppointments();

            if (list.isEmpty()) {

                appointmentList.add(
                        theme.label(
                                "No appointments yet.",
                                13,
                                false,
                                theme.SUBTEXT
                        )
                );
            }

            for (appointment a : list) {

                appointmentList.add(
                        buildAppointmentItem(a)
                );

                appointmentList.add(
                        Box.createVerticalStrut(10)
                );
            }
        }

        appointmentList.revalidate();
        appointmentList.repaint();
    }

    // --------------------------------------------------
    // SMALL BUTTONS
    // --------------------------------------------------

    private theme.roundedbutton small(
            String text,
            Color color) {

        theme.roundedbutton b =
                new theme.roundedbutton(text, color);

        b.setFont(theme.font(11, true));

        b.setForeground(
                color.equals(theme.BURGUNDY)
                        ? Color.WHITE
                        : theme.BURGUNDY
        );

        b.setBorder(
                BorderFactory.createEmptyBorder(
                        5, 10, 5, 10
                )
        );

        return b;
    }

    // --------------------------------------------------
    // APPOINTMENT ITEM
    // --------------------------------------------------

    private JPanel buildAppointmentItem(appointment a) {

        theme.roundedpanel item =
                new theme.roundedpanel(
                        theme.PALE_ROSE, 20
                );

        item.setLayout(
                new BorderLayout(0, 8)
        );

        item.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 12, 10, 12
                )
        );

        // Appointment information
        JPanel text = new JPanel();

        text.setOpaque(false);

        text.setLayout(
                new BoxLayout(
                        text,
                        BoxLayout.Y_AXIS
                )
        );

        text.add(
                theme.label(
                        a.getDoctorName(),
                        14,
                        true,
                        theme.BURGUNDY
                )
        );

        text.add(
                theme.label(
                        a.getDate().format(DATE_FMT),
                        12,
                        false,
                        theme.TEXT
                )
        );

        text.add(
                theme.label(
                        a.getTime().format(TIME_FMT)
                        + "  |  " + a.getPatientName(),
                        12,
                        false,
                        theme.SUBTEXT
                )
        );

        // Print button
        theme.roundedbutton print =
                small("Print", theme.BLUSH);

        print.addActionListener(e ->
                slipprinter.show(
                        this,
                        a,
                        manager.findDoctor(a.getDoctorName())
                )
        );

        // Reschedule button
        theme.roundedbutton resched =
                small("Reschedule", theme.PALE_ROSE);

        resched.addActionListener(e -> {

            rescheduledialog dlg =
                    new rescheduledialog(
                            SwingUtilities.getWindowAncestor(this),
                            manager,
                            a
                    );

            if (dlg.showDialog()) {
                refresh();
            }
        });

        // Cancel button
        theme.roundedbutton cancel =
                small("Cancel", theme.DANGER);

        cancel.setForeground(theme.BURGUNDY);

        cancel.addActionListener(e -> {

            int ok = JOptionPane.showConfirmDialog(
                    this,
                    "Cancel the appointment with "
                    + a.getDoctorName() + "?",
                    "Cancel Appointment",
                    JOptionPane.YES_NO_OPTION
            );

            if (ok == JOptionPane.YES_OPTION) {

                manager.cancel(a);

                refresh();
            }
        });

        // Appointment action buttons
        JPanel buttons = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT, 6, 0
                )
        );

        buttons.setOpaque(false);

        buttons.add(print);
        buttons.add(resched);
        buttons.add(cancel);

        item.add(text, BorderLayout.CENTER);
        item.add(buttons, BorderLayout.SOUTH);

        item.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        item.getPreferredSize().height
                )
        );

        return item;
    }
}
