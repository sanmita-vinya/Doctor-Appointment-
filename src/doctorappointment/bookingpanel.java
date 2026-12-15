
package doctorappointment;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Booking form: name, phone, date, time and confirm. */
public class bookingpanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("hh:mm a");

    private final appointmentmanager manager;
    private final Runnable onBack, onBooked;
    private doctor selecteddoctor;

    private final JLabel subHeading =
            theme.label(" ", 14, false, theme.DUSTY_ROSE);

    private final JTextField nameField = theme.textfield();
    private final JTextField phoneField = theme.textfield();

    private final JComboBox<LocalDate> dateBox = new JComboBox<>();
    private final JComboBox<LocalTime> timeBox = new JComboBox<>();

    public bookingpanel(
            appointmentmanager manager,
            Runnable onBack,
            Runnable onBooked) {

        this.manager = manager;
        this.onBack = onBack;
        this.onBooked = onBooked;

        setLayout(new GridBagLayout());
        setBackground(theme.BG);

        // Main booking card
        theme.roundedpanel card =
                new theme.roundedpanel(theme.WHITE, 32);

        card.setLayout(new GridBagLayout());
        card.setBorder(
                BorderFactory.createEmptyBorder(26, 34, 26, 34)
        );

        card.setPreferredSize(new Dimension(520, 480));

        // Phone number is taken from the logged-in account
        phoneField.setEditable(false);
        phoneField.setBackground(theme.PALE_ROSE);
        phoneField.setForeground(theme.SUBTEXT);
        phoneField.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(theme.BORDER, 1),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)
                )
        );

        // Populate available dates
        for (int i = 0; i < 14; i++) {
            dateBox.addItem(LocalDate.now().plusDays(i));
        }

        // Date renderer
        dateBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> l, Object v, int i,
                    boolean s, boolean f) {

                return super.getListCellRendererComponent(
                        l,
                        ((LocalDate) v).format(DATE_FMT),
                        i, s, f
                );
            }
        });

        // Time renderer
        timeBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> l, Object v, int i,
                    boolean s, boolean f) {

                return super.getListCellRendererComponent(
                        l,
                        v == null ? "" : ((LocalTime) v).format(TIME_FMT),
                        i, s, f
                );
            }
        });

        // Style date and time dropdowns
        for (JComboBox<?> box :
                new JComboBox<?>[]{dateBox, timeBox}) {

            box.setFont(theme.font(14, false));
            box.setBackground(theme.WHITE);
            box.setForeground(theme.TEXT);
            box.setBorder(
                    BorderFactory.createLineBorder(theme.BORDER, 1)
            );
        }

        dateBox.addActionListener(e -> loadTimes());

        // Card layout
        GridBagConstraints c = new GridBagConstraints();

        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);

        int row = 0;

        // Heading
        JLabel heading = theme.label(
                "Book Appointment",
                24,
                true,
                theme.BURGUNDY
        );

        c.gridy = row++;
        card.add(heading, c);

        // Doctor information
        subHeading.setFont(theme.font(14, false));

        c.gridy = row++;
        c.insets = new Insets(0, 0, 14, 0);
        card.add(subHeading, c);

        // Patient name
        c.insets = new Insets(8, 0, 2, 0);
        c.gridy = row++;
        card.add(
                theme.label("Patient Name", 13, true, theme.TEXT),
                c
        );

        c.insets = new Insets(0, 0, 4, 0);
        c.gridy = row++;
        card.add(nameField, c);

        // Phone number
        c.insets = new Insets(8, 0, 2, 0);
        c.gridy = row++;
        card.add(
                theme.label("Phone Number", 13, true, theme.TEXT),
                c
        );

        c.insets = new Insets(0, 0, 4, 0);
        c.gridy = row++;
        card.add(phoneField, c);

        // Appointment date
        c.insets = new Insets(8, 0, 2, 0);
        c.gridy = row++;
        card.add(
                theme.label("Appointment Date", 13, true, theme.TEXT),
                c
        );

        c.insets = new Insets(0, 0, 4, 0);
        c.gridy = row++;
        card.add(dateBox, c);

        // Appointment time
        c.insets = new Insets(8, 0, 2, 0);
        c.gridy = row++;
        card.add(
                theme.label("Appointment Time", 13, true, theme.TEXT),
                c
        );

        c.insets = new Insets(0, 0, 4, 0);
        c.gridy = row++;
        card.add(timeBox, c);

        // Confirm button
        theme.roundedbutton confirm =
                new theme.roundedbutton(
                        "Confirm Appointment",
                        theme.BURGUNDY
                );

        confirm.setFont(theme.font(15, true));
        confirm.setForeground(theme.WHITE);
        confirm.addActionListener(e -> confirm());

        // Back button
        theme.roundedbutton back =
                new theme.roundedbutton("< Back", theme.PALE_ROSE);

        back.setForeground(theme.BURGUNDY);
        back.setFont(theme.font(14, true));
        back.addActionListener(e -> onBack.run());

        // Button panel
        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        buttons.setOpaque(false);
        buttons.add(confirm);
        buttons.add(Box.createHorizontalStrut(12));
        buttons.add(back);

        c.insets = new Insets(18, 0, 0, 0);
        c.gridy = row++;
        card.add(buttons, c);

        add(card);
    }

    /** Called before showing the screen. */
    public void setDoctor(doctor d) {

        this.selecteddoctor = d;

        subHeading.setText(
                "with " + d.getName()
                + " (" + d.getSpecialization() + ")"
        );

        user u = manager.getCurrentUser();

        nameField.setText(
                u == null ? "" : u.getName()
        );

        phoneField.setText(
                u == null ? "" : u.getPhone()
        );

        // Find the first date with an available slot
        int first = 0;

        for (int i = 0; i < dateBox.getItemCount(); i++) {

            if (!manager.getAvailableSlots(
                    d, dateBox.getItemAt(i)).isEmpty()) {

                first = i;
                break;
            }
        }

        dateBox.setSelectedIndex(first);
        loadTimes();
    }

    /** Loads available time slots for the selected date. */
    private void loadTimes() {

        timeBox.removeAllItems();

        if (selecteddoctor == null
                || dateBox.getSelectedItem() == null) {
            return;
        }

        List<LocalTime> slots =
                manager.getAvailableSlots(
                        selecteddoctor,
                        (LocalDate) dateBox.getSelectedItem()
                );

        for (LocalTime t : slots) {
            timeBox.addItem(t);
        }
    }

    /** Confirms and saves the appointment. */
    private void confirm() {

        LocalDate date =
                (LocalDate) dateBox.getSelectedItem();

        LocalTime time =
                (LocalTime) timeBox.getSelectedItem();

        if (time == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "No free slots on this date. Please choose another date.",
                    "No Slots",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String error = manager.book(
                selecteddoctor,
                date,
                time,
                nameField.getText(),
                phoneField.getText()
        );

        if (error != null) {

            JOptionPane.showMessageDialog(
                    this,
                    error,
                    "Cannot Book",
                    JOptionPane.ERROR_MESSAGE
            );

            loadTimes();
            return;
        }

        appointment booked = new appointment(
                selecteddoctor.getName(),
                date,
                time,
                nameField.getText().trim(),
                phoneField.getText().trim()
        );

        int print = JOptionPane.showConfirmDialog(
                this,
                "Appointment confirmed!\n\nDoctor: "
                + selecteddoctor.getName()
                + "\nDate: " + date.format(DATE_FMT)
                + "\nTime: " + time.format(TIME_FMT)
                + "\nPatient: " + booked.getPatientName()
                + "\n\nDo you want to view / print the appointment slip?",

                "Booking Confirmed",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );

        if (print == JOptionPane.YES_OPTION) {
            slipprinter.show(this, booked, selecteddoctor);
        }

        onBooked.run();
    }
}
