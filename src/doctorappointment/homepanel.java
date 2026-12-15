package doctorappointment;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/** Home screen: doctor cards on the left, "My Appointments" on the right. */
public class homepanel extends JPanel {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    private final appointmentmanager manager;
    private final Consumer<doctor> onDoctorSelected;
    private final Runnable onLogout;
    private final JPanel appointmentList = new JPanel();
    private final JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
    private final JLabel greeting = theme.label(" ", 14, true, theme.TEXT);

    public homepanel(appointmentmanager manager, Consumer<doctor> onDoctorSelected, Runnable onLogout) {
        this.manager = manager;
        this.onDoctorSelected = onDoctorSelected;
        this.onLogout = onLogout;
        setLayout(new BorderLayout(18, 18));
        setBackground(theme.BG);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildDoctorSection(), BorderLayout.CENTER);
        add(buildAppointmentSection(), BorderLayout.EAST);
        refresh();
    }

    private JPanel buildHeader() {
        theme.roundedpanel header = new theme.roundedpanel(theme.LAVENDER, 28);
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(theme.label("MediCare Clinic", 26, true, theme.TEXT));
        left.add(Box.createVerticalStrut(4));
        left.add(theme.label("Choose a doctor to see their details and book an appointment", 13, false, theme.SUBTEXT));

        theme.roundedbutton logout = new theme.roundedbutton("Logout", theme.WHITE);
        logout.addActionListener(e -> onLogout.run());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.add(greeting);
        right.add(logout);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JComponent buildDoctorSection() {
        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setOpaque(false);
        section.add(theme.label("Our Doctors", 18, true, theme.TEXT), BorderLayout.NORTH);

        grid.setOpaque(false);
        JPanel wrapper = new JPanel(new BorderLayout());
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

    private void fillDoctorCards() {
        grid.removeAll();
        List<doctor> doctors = manager.getDoctors();
        for (int i = 0; i < doctors.size(); i++) {
            grid.add(buildDoctorCard(doctors.get(i), theme.CARD_COLORS[i % theme.CARD_COLORS.length]));
        }
        grid.revalidate();
        grid.repaint();
    }

    private JPanel buildDoctorCard(doctor d, Color color) {
        theme.roundedpanel card = new theme.roundedpanel(color, 26);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        theme.avatar pic = new theme.avatar(d.getName(), theme.WHITE, 66);
        pic.setAlignmentX(CENTER_ALIGNMENT);
        JLabel name = theme.label(d.getName(), 15, true, theme.TEXT);
        JLabel spec = theme.label(d.getSpecialization(), 13, false, theme.SUBTEXT);
        JLabel exp = theme.label(d.getExperience() + " yrs experience", 12, false, theme.TEXT);
        name.setAlignmentX(CENTER_ALIGNMENT);
        spec.setAlignmentX(CENTER_ALIGNMENT);
        exp.setAlignmentX(CENTER_ALIGNMENT);

        JPanel rate = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        rate.setOpaque(false);
        rate.add(new theme.stars(manager.getRating(d), 14));
        rate.add(theme.label(String.format("%.1f (%d)", manager.getRating(d), manager.getReviewCount(d)),
                12, true, theme.TEXT));
        rate.setAlignmentX(CENTER_ALIGNMENT);
        rate.setMaximumSize(new Dimension(Integer.MAX_VALUE, rate.getPreferredSize().height));

        card.add(pic);
        card.add(Box.createVerticalStrut(8));
        card.add(name);
        card.add(Box.createVerticalStrut(3));
        card.add(spec);
        card.add(Box.createVerticalStrut(6));
        card.add(rate);
        card.add(Box.createVerticalStrut(4));
        card.add(exp);

        MouseAdapter click = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onDoctorSelected.accept(d); }
        };
        addClick(card, click);
        return card;
    }

    private void addClick(Component c, MouseListener l) {
        c.addMouseListener(l);
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) addClick(child, l);
        }
    }

    private JComponent buildAppointmentSection() {
        theme.roundedpanel box = new theme.roundedpanel(theme.MINT, 28);
        box.setLayout(new BorderLayout(0, 10));
        box.setBorder(BorderFactory.createEmptyBorder(16, 14, 16, 14));
        box.setPreferredSize(new Dimension(340, 100));
        box.add(theme.label("My Appointments", 18, true, theme.TEXT), BorderLayout.NORTH);

        appointmentList.setLayout(new BoxLayout(appointmentList, BoxLayout.Y_AXIS));
        appointmentList.setOpaque(false);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(appointmentList, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        box.add(scroll, BorderLayout.CENTER);
        return box;
    }

    /** Rebuilds the greeting, doctor cards and "My Appointments". Call after any change. */
    public void refresh() {
        user u = manager.getCurrentUser();
        greeting.setText(u == null ? " " : "Hello, " + u.getName());
        fillDoctorCards();

        appointmentList.removeAll();
        List<appointment> list = manager.getMyAppointments();
        if (list.isEmpty()) {
            appointmentList.add(theme.label("No appointments yet.", 13, false, theme.SUBTEXT));
        }
        for (appointment a : list) {
            appointmentList.add(buildAppointmentItem(a));
            appointmentList.add(Box.createVerticalStrut(10));
        }
        appointmentList.revalidate();
        appointmentList.repaint();
    }

    private theme.roundedbutton small(String text, Color color) {
        theme.roundedbutton b = new theme.roundedbutton(text, color);
        b.setFont(theme.font(11, true));
        b.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return b;
    }

    private JPanel buildAppointmentItem(appointment a) {
        theme.roundedpanel item = new theme.roundedpanel(theme.WHITE, 20);
        item.setLayout(new BorderLayout(0, 8));
        item.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(theme.label(a.getDoctorName(), 14, true, theme.TEXT));
        text.add(theme.label(a.getDate().format(DATE_FMT), 12, false, theme.TEXT));
        text.add(theme.label(a.getTime().format(TIME_FMT) + "  |  " + a.getPatientName(), 12, false, theme.SUBTEXT));

        theme.roundedbutton print = small("Print", theme.SKY);
        print.addActionListener(e -> slipprinter.show(this, a, manager.findDoctor(a.getDoctorName())));

        theme.roundedbutton resched = small("Reschedule", theme.LEMON);
        resched.addActionListener(e -> {
            rescheduledialog dlg = new rescheduledialog(SwingUtilities.getWindowAncestor(this), manager, a);
            if (dlg.showDialog()) refresh();
        });

        theme.roundedbutton cancel = small("Cancel", theme.DANGER);
        cancel.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Cancel the appointment with " + a.getDoctorName() + "?",
                    "Cancel Appointment", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                manager.cancel(a);
                refresh();
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.setOpaque(false);
        buttons.add(print);
        buttons.add(resched);
        buttons.add(cancel);

        item.add(text, BorderLayout.CENTER);
        item.add(buttons, BorderLayout.SOUTH);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, item.getPreferredSize().height));
        return item;
    }
}