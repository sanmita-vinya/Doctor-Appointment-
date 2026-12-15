
package doctorappointment;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Dusty Rose + Burgundy Reschedule Dialog
 * Allows patients to change appointment date and time.
 */
public class rescheduledialog extends JDialog {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("hh:mm a");

    private final appointmentmanager manager;
    private final appointment appt;
    private final doctor doc;

    private final JComboBox<LocalDate> dateBox =
            new JComboBox<>();

    private final JComboBox<LocalTime> timeBox =
            new JComboBox<>();

    private boolean changed = false;

    public rescheduledialog(
            Window owner,
            appointmentmanager manager,
            appointment appt
    ) {

        super(
                owner,
                "Reschedule Appointment",
                ModalityType.APPLICATION_MODAL
        );

        this.manager = manager;
        this.appt = appt;
        this.doc = manager.findDoctor(appt.getDoctorName());

        // ==============================
        // MAIN BACKGROUND
        // ==============================

        JPanel root = new JPanel(new GridBagLayout());

        root.setBackground(theme.BG);

        root.setBorder(
                BorderFactory.createEmptyBorder(
                        18, 18, 18, 18
                )
        );

        // ==============================
        // MAIN CARD
        // ==============================

        theme.roundedpanel card =
                new theme.roundedpanel(
                        theme.WHITE,
                        28
                );

        card.setLayout(new GridBagLayout());

        card.setBorder(
                BorderFactory.createCompoundBorder(

                    BorderFactory.createLineBorder(
                            theme.BORDER, 1
                    ),

                    BorderFactory.createEmptyBorder(
                            25, 30, 25, 30
                    )
                )
        );

        // ==============================
        // DATE DROPDOWN
        // ==============================

        for (int i = 0; i < 14; i++) {

            dateBox.addItem(
                    LocalDate.now().plusDays(i)
            );
        }

        dateBox.setRenderer(
                new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> l,
                    Object v,
                    int i,
                    boolean s,
                    boolean f
            ) {

                super.getListCellRendererComponent(
                        l, v, i, s, f
                );

                setText(
                        v == null
                        ? ""
                        : ((LocalDate) v).format(DATE_FMT)
                );

                return this;
            }
        });

        // ==============================
        // TIME DROPDOWN
        // ==============================

        timeBox.setRenderer(
                new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> l,
                    Object v,
                    int i,
                    boolean s,
                    boolean f
            ) {

                super.getListCellRendererComponent(
                        l, v, i, s, f
                );

                setText(
                        v == null
                        ? ""
                        : ((LocalTime) v).format(TIME_FMT)
                );

                return this;
            }
        });

        // ==============================
        // DROPDOWN STYLING
        // ==============================

        styleComboBox(dateBox);
        styleComboBox(timeBox);

        dateBox.addActionListener(e -> loadTimes());

        // ==============================
        // GRID BAG CONSTRAINTS
        // ==============================

        GridBagConstraints c =
                new GridBagConstraints();

        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Heading
        c.insets = new Insets(0, 0, 4, 0);

        c.gridy = row++;

        card.add(
                theme.label(
                        "Reschedule Appointment",
                        22,
                        true,
                        theme.BURGUNDY
                ),
                c
        );

        // Doctor name
        c.insets = new Insets(0, 0, 14, 0);

        c.gridy = row++;

        card.add(
                theme.label(
                        "with " + appt.getDoctorName(),
                        14,
                        false,
                        theme.SUBTEXT
                ),
                c
        );

        // ==============================
        // CURRENT APPOINTMENT
        // ==============================

        theme.roundedpanel currentCard =
                new theme.roundedpanel(
                        theme.LIGHT_PINK,
                        16
                );

        currentCard.setLayout(
                new BorderLayout(5, 5)
        );

        currentCard.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 14, 12, 14
                )
        );

        currentCard.add(
                theme.label(
                        "CURRENT APPOINTMENT",
                        11,
                        true,
                        theme.DUSTY_ROSE
                ),
                BorderLayout.NORTH
        );

        currentCard.add(
                theme.label(
                        appt.getDate().format(DATE_FMT)
                        + "  |  "
                        + appt.getTime().format(TIME_FMT),
                        13,
                        true,
                        theme.BURGUNDY
                ),
                BorderLayout.CENTER
        );

        c.insets = new Insets(0, 0, 16, 0);

        c.gridy = row++;

        card.add(currentCard, c);

        // ==============================
        // NEW DATE
        // ==============================

        c.insets = new Insets(5, 0, 6, 0);

        c.gridy = row++;

        card.add(
                theme.label(
                        "Select New Date",
                        14,
                        true,
                        theme.TEXT
                ),
                c
        );

        c.insets = new Insets(0, 0, 12, 0);

        c.gridy = row++;

        card.add(dateBox, c);

        // ==============================
        // NEW TIME
        // ==============================

        c.insets = new Insets(5, 0, 6, 0);

        c.gridy = row++;

        card.add(
                theme.label(
                        "Select New Time",
                        14,
                        true,
                        theme.TEXT
                ),
                c
        );

        c.insets = new Insets(0, 0, 12, 0);

        c.gridy = row++;

        card.add(timeBox, c);

        // ==============================
        // BUTTONS
        // ==============================

        theme.roundedbutton save =
                new theme.roundedbutton(
                        "Save Changes",
                        theme.PRIMARY
                );

        save.setForeground(theme.WHITE);

        save.addActionListener(e -> save());

        theme.roundedbutton cancel =
                new theme.roundedbutton(
                        "Cancel",
                        theme.SECONDARY
                );

        cancel.setForeground(theme.BURGUNDY);

        cancel.addActionListener(e -> dispose());

        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                0,
                                0
                        )
                );

        buttons.setOpaque(false);

        buttons.add(save);

        buttons.add(
                Box.createHorizontalStrut(12)
        );

        buttons.add(cancel);

        c.insets = new Insets(12, 0, 0, 0);

        c.gridy = row++;

        card.add(buttons, c);

        // ==============================
        // ADD CARD TO ROOT
        // ==============================

        root.add(card);

        setContentPane(root);

        // ==============================
        // FIND FIRST AVAILABLE DATE
        // ==============================

        int first = 0;

        for (int i = 0; i < dateBox.getItemCount(); i++) {

            if (
                    doc != null
                    && !manager.getAvailableSlots(
                            doc,
                            dateBox.getItemAt(i)
                    ).isEmpty()
            ) {

                first = i;
                break;
            }
        }

        dateBox.setSelectedIndex(first);

        loadTimes();

        // ==============================
        // DIALOG SETTINGS
        // ==============================

        setResizable(false);

        pack();

        setLocationRelativeTo(owner);
    }

    // ==============================
    // COMBOBOX STYLING
    // ==============================

    private void styleComboBox(JComboBox<?> box) {

        box.setFont(theme.font(14, false));

        box.setForeground(theme.TEXT);

        box.setBackground(theme.WHITE);

        box.setBorder(
                BorderFactory.createCompoundBorder(

                    BorderFactory.createLineBorder(
                            theme.BORDER, 1, true
                    ),

                    BorderFactory.createEmptyBorder(
                            5, 8, 5, 8
                    )
                )
        );
    }

    // ==============================
    // LOAD AVAILABLE TIMES
    // ==============================

    private void loadTimes() {

        timeBox.removeAllItems();

        if (
                doc == null
                || dateBox.getSelectedItem() == null
        ) {

            return;
        }

        List<LocalTime> slots =
                manager.getAvailableSlots(
                        doc,
                        (LocalDate) dateBox.getSelectedItem()
                );

        for (LocalTime t : slots) {

            timeBox.addItem(t);
        }
    }

    // ==============================
    // SAVE RESCHEDULED APPOINTMENT
    // ==============================

    private void save() {

        LocalDate date =
                (LocalDate) dateBox.getSelectedItem();

        LocalTime time =
                (LocalTime) timeBox.getSelectedItem();

        if (date == null || time == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "No free slots on this date. Please choose another date.",
                    "No Slots",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String error =
                manager.reschedule(
                        appt,
                        date,
                        time
                );

        if (error != null) {

            JOptionPane.showMessageDialog(
                    this,
                    error,
                    "Cannot Reschedule",
                    JOptionPane.ERROR_MESSAGE
            );

            loadTimes();

            return;
        }

        changed = true;

        JOptionPane.showMessageDialog(
                this,
                "Appointment moved to "
                + date.format(DATE_FMT)
                + " at "
                + time.format(TIME_FMT)
                + ".",
                "Rescheduled",
                JOptionPane.INFORMATION_MESSAGE
        );

        dispose();
    }

    // ==============================
    // SHOW DIALOG
    // ==============================

    public boolean showDialog() {

        setVisible(true);

        return changed;
    }
}
