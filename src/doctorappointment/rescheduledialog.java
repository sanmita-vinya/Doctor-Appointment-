package doctorappointment;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Small pop-up window to move an appointment to a new date and time. */
public class rescheduledialog extends JDialog {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    private final appointmentmanager manager;
    private final appointment appt;
    private final doctor doc;
    private final JComboBox<LocalDate> dateBox = new JComboBox<>();
    private final JComboBox<LocalTime> timeBox = new JComboBox<>();
    private boolean changed = false;

    public rescheduledialog(Window owner, appointmentmanager manager, appointment appt) {
        super(owner, "Reschedule Appointment", ModalityType.APPLICATION_MODAL);
        this.manager = manager;
        this.appt = appt;
        this.doc = manager.findDoctor(appt.getDoctorName());

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        theme.roundedpanel card = new theme.roundedpanel(theme.MINT, 28);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        for (int i = 0; i < 14; i++) dateBox.addItem(LocalDate.now().plusDays(i));
        dateBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, ((LocalDate) v).format(DATE_FMT), i, s, f);
            }
        });
        timeBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v == null ? "" : ((LocalTime) v).format(TIME_FMT), i, s, f);
            }
        });
        for (JComboBox<?> box : new JComboBox<?>[]{dateBox, timeBox}) {
            box.setFont(theme.font(14, false));
            box.setBackground(theme.WHITE);
        }
        dateBox.addActionListener(e -> loadTimes());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        c.insets = new Insets(0, 0, 2, 0);
        c.gridy = row++; card.add(theme.label("Reschedule Appointment", 20, true, theme.TEXT), c);
        c.gridy = row++; card.add(theme.label("with " + appt.getDoctorName(), 14, false, theme.SUBTEXT), c);
        c.insets = new Insets(2, 0, 12, 0);
        c.gridy = row++; card.add(theme.label("Current: " + appt.getDate().format(DATE_FMT) + " at "
                + appt.getTime().format(TIME_FMT), 13, true, theme.TEXT), c);
        c.insets = new Insets(6, 0, 2, 0);
        c.gridy = row++; card.add(theme.label("New Date", 13, true, theme.TEXT), c);
        c.insets = new Insets(0, 0, 4, 0);
        c.gridy = row++; card.add(dateBox, c);
        c.insets = new Insets(6, 0, 2, 0);
        c.gridy = row++; card.add(theme.label("New Time", 13, true, theme.TEXT), c);
        c.insets = new Insets(0, 0, 4, 0);
        c.gridy = row++; card.add(timeBox, c);

        theme.roundedbutton save = new theme.roundedbutton("Save Changes", theme.PRIMARY);
        save.addActionListener(e -> save());
        theme.roundedbutton cancel = new theme.roundedbutton("Cancel", theme.WHITE);
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(save);
        buttons.add(Box.createHorizontalStrut(12));
        buttons.add(cancel);
        c.insets = new Insets(16, 0, 0, 0);
        c.gridy = row++; card.add(buttons, c);

        root.add(card);
        setContentPane(root);

        // open on the first date that has a free slot
        int first = 0;
        for (int i = 0; i < dateBox.getItemCount(); i++) {
            if (doc != null && !manager.getAvailableSlots(doc, dateBox.getItemAt(i)).isEmpty()) { first = i; break; }
        }
        dateBox.setSelectedIndex(first);
        loadTimes();

        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    private void loadTimes() {
        timeBox.removeAllItems();
        if (doc == null || dateBox.getSelectedItem() == null) return;
        List<LocalTime> slots = manager.getAvailableSlots(doc, (LocalDate) dateBox.getSelectedItem());
        for (LocalTime t : slots) timeBox.addItem(t);
    }

    private void save() {
        LocalDate date = (LocalDate) dateBox.getSelectedItem();
        LocalTime time = (LocalTime) timeBox.getSelectedItem();
        if (time == null) {
            JOptionPane.showMessageDialog(this, "No free slots on this date. Please choose another date.",
                    "No Slots", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String error = manager.reschedule(appt, date, time);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Cannot Reschedule", JOptionPane.ERROR_MESSAGE);
            loadTimes();
            return;
        }
        changed = true;
        JOptionPane.showMessageDialog(this, "Appointment moved to " + date.format(DATE_FMT)
                + " at " + time.format(TIME_FMT) + ".", "Rescheduled", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    /** Shows the dialog. Returns true if the appointment was changed. */
    public boolean showDialog() {
        setVisible(true);
        return changed;
    }
}