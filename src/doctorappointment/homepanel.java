package doctorappointment;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/** Home screen: doctor cards on the left, "My Appointments" on the right. */
public class homepanel extends JPanel {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    private final appointmentmanager manager;
    private final Consumer<doctor> onDoctorSelected;
    private final JPanel appointmentList = new JPanel();

    public homepanel(appointmentmanager manager, Consumer<doctor> onDoctorSelected) {
        this.manager = manager;
        this.onDoctorSelected = onDoctorSelected;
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
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        header.add(theme.label("MediCare Clinic", 26, true, theme.TEXT));
        header.add(Box.createVerticalStrut(4));
        header.add(theme.label("Choose a doctor to see their details and book an appointment", 13, false, theme.SUBTEXT));
        return header;
    }

    private JComponent buildDoctorSection() {
        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setOpaque(false);
        section.add(theme.label("Our Doctors", 18, true, theme.TEXT), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
        grid.setOpaque(false);
        List<doctor> doctors = manager.getDoctors();
        for (int i = 0; i < doctors.size(); i++) {
            grid.add(buildDoctorCard(doctors.get(i), theme.CARD_COLORS[i % theme.CARD_COLORS.length]));
        }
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

    private JPanel buildDoctorCard(doctor d, Color color) {
        theme.roundedpanel card = new theme.roundedpanel(color, 26);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        theme.avatar pic = new theme.avatar(d.getName(), theme.WHITE, 70);
        pic.setAlignmentX(CENTER_ALIGNMENT);
        JLabel name = theme.label(d.getName(), 15, true, theme.TEXT);
        JLabel spec = theme.label(d.getSpecialization(), 13, false, theme.SUBTEXT);
        JLabel exp = theme.label(d.getExperience() + " yrs experience", 12, false, theme.TEXT);
        name.setAlignmentX(CENTER_ALIGNMENT);
        spec.setAlignmentX(CENTER_ALIGNMENT);
        exp.setAlignmentX(CENTER_ALIGNMENT);

        card.add(pic);
        card.add(Box.createVerticalStrut(10));
        card.add(name);
        card.add(Box.createVerticalStrut(3));
        card.add(spec);
        card.add(Box.createVerticalStrut(8));
        card.add(exp);

        MouseAdapter click = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onDoctorSelected.accept(d); }
        };
        card.addMouseListener(click);
        for (Component c : card.getComponents()) c.addMouseListener(click);
        return card;
    }

    private JComponent buildAppointmentSection() {
        theme.roundedpanel box = new theme.roundedpanel(theme.MINT, 28);
        box.setLayout(new BorderLayout(0, 10));
        box.setBorder(BorderFactory.createEmptyBorder(16, 14, 16, 14));
        box.setPreferredSize(new Dimension(310, 100));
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

    /** Rebuilds the "My Appointments" list. Call after booking or cancelling. */
    public void refresh() {
        appointmentList.removeAll();
        List<appointment> list = manager.getAppointments();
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

    private JPanel buildAppointmentItem(appointment a) {
        theme.roundedpanel item = new theme.roundedpanel(theme.WHITE, 20);
        item.setLayout(new BorderLayout(6, 0));
        item.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 10));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(theme.label(a.getDoctorName(), 14, true, theme.TEXT));
        text.add(theme.label(a.getDate().format(DATE_FMT), 12, false, theme.TEXT));
        text.add(theme.label(a.getTime().format(TIME_FMT) + "  |  " + a.getPatientName(), 12, false, theme.SUBTEXT));

        theme.roundedbutton cancel = new theme.roundedbutton("Cancel", theme.DANGER);
        cancel.setFont(theme.font(11, true));
        cancel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        cancel.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Cancel the appointment with " + a.getDoctorName() + "?",
                    "Cancel Appointment", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                manager.cancel(a);
                refresh();
            }
        });
        JPanel east = new JPanel(new GridBagLayout());
        east.setOpaque(false);
        east.add(cancel);

        item.add(text, BorderLayout.CENTER);
        item.add(east, BorderLayout.EAST);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, item.getPreferredSize().height));
        return item;
    }
}
