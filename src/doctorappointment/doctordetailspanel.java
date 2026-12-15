
package doctorappointment;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Dusty Rose + Burgundy Doctor Details Screen.
 * Displays doctor information, ratings and booking option.
 */
public class doctordetailspanel extends JPanel {

    private final JPanel content =
            new theme.roundedpanel(theme.WHITE, 32);

    private final appointmentmanager manager;

    private final Consumer<doctor> onBook;

    private final Runnable onBack;

    private doctor selecteddoctor;

    // ==============================
    // CONSTRUCTOR
    // ==============================

    public doctordetailspanel(
            appointmentmanager manager,
            Runnable onBack,
            Consumer<doctor> onBook
    ) {

        this.manager = manager;
        this.onBack = onBack;
        this.onBook = onBook;

        setLayout(new GridBagLayout());

        setBackground(theme.BG);

        // Main profile card
        content.setLayout(
                new BoxLayout(
                        content,
                        BoxLayout.Y_AXIS
                )
        );

        content.setBorder(
                BorderFactory.createCompoundBorder(

                    BorderFactory.createLineBorder(
                            theme.BORDER, 1
                    ),

                    BorderFactory.createEmptyBorder(
                            26, 34, 26, 34
                    )
                )
        );

        content.setPreferredSize(
                new Dimension(640, 600)
        );

        add(content);
    }

    // ==============================
    // SET SELECTED DOCTOR
    // ==============================

    public void setDoctor(doctor d) {

        this.selecteddoctor = d;

        content.removeAll();

        // ==============================
        // DOCTOR PROFILE HEADER
        // ==============================

        JPanel top =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                0,
                                0
                        )
                );

        top.setOpaque(false);

        // Doctor avatar
        theme.avatar pic =
                new theme.avatar(
                        d.getName(),
                        theme.PALE_ROSE,
                        90
                );

        top.add(pic);

        top.add(
                Box.createHorizontalStrut(18)
        );

        // Doctor name and specialization
        JPanel names = new JPanel();

        names.setOpaque(false);

        names.setLayout(
                new BoxLayout(
                        names,
                        BoxLayout.Y_AXIS
                )
        );

        names.add(
                Box.createVerticalStrut(6)
        );

        names.add(
                theme.label(
                        d.getName(),
                        26,
                        true,
                        theme.BURGUNDY
                )
        );

        names.add(
                Box.createVerticalStrut(4)
        );

        names.add(
                theme.label(
                        d.getSpecialization(),
                        16,
                        false,
                        theme.DUSTY_ROSE
                )
        );

        names.add(
                Box.createVerticalStrut(8)
        );

        // Rating section
        JPanel ratingRow =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                0,
                                0
                        )
                );

        ratingRow.setOpaque(false);

        ratingRow.add(
                new theme.stars(
                        manager.getRating(d),
                        18
                )
        );

        ratingRow.add(
                Box.createHorizontalStrut(8)
        );

        ratingRow.add(
                theme.label(
                        String.format(
                                "%.1f  (%d reviews)",
                                manager.getRating(d),
                                manager.getReviewCount(d)
                        ),
                        13,
                        true,
                        theme.TEXT
                )
        );

        ratingRow.setAlignmentX(LEFT_ALIGNMENT);

        names.add(ratingRow);

        top.add(names);

        top.setAlignmentX(LEFT_ALIGNMENT);

        content.add(top);

        content.add(
                Box.createVerticalStrut(24)
        );

        // ==============================
        // INFORMATION TILES
        // ==============================

        JPanel tiles =
                new JPanel(
                        new GridLayout(
                                2, 2, 12, 12
                        )
                );

        tiles.setOpaque(false);

        tiles.add(
                tile(
                        "Qualification",
                        d.getQualification(),
                        theme.LIGHT_PINK
                )
        );

        tiles.add(
                tile(
                        "Experience",
                        d.getExperience() + " years",
                        theme.PALE_ROSE
                )
        );

        tiles.add(
                tile(
                        "Consultation Fee",
                        "Rs. " + d.getFee(),
                        theme.BLUSH
                )
        );

        tiles.add(
                tile(
                        "Timings",
                        d.getTimings(),
                        theme.LIGHT_PINK
                )
        );

        tiles.setAlignmentX(LEFT_ALIGNMENT);

        tiles.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        150
                )
        );

        content.add(tiles);

        content.add(
                Box.createVerticalStrut(22)
        );

        // ==============================
        // ABOUT SECTION
        // ==============================

        JLabel aboutTitle =
                theme.label(
                        "About Doctor",
                        17,
                        true,
                        theme.BURGUNDY
                );

        aboutTitle.setAlignmentX(
                LEFT_ALIGNMENT
        );

        content.add(aboutTitle);

        content.add(
                Box.createVerticalStrut(8)
        );

        JTextArea about =
                new JTextArea(
                        d.getAbout()
                );

        about.setLineWrap(true);

        about.setWrapStyleWord(true);

        about.setEditable(false);

        about.setOpaque(false);

        about.setFont(
                theme.font(14, false)
        );

        about.setForeground(
                theme.TEXT
        );

        about.setAlignmentX(
                LEFT_ALIGNMENT
        );

        about.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 0, 0, 0
                )
        );

        content.add(about);

        content.add(
                Box.createVerticalStrut(16)
        );

        // ==============================
        // RATE THIS DOCTOR
        // ==============================

        user u = manager.getCurrentUser();

        int mine =
                (u == null)
                ? 0
                : manager.getUserRating(
                        d,
                        u.getPhone()
                );

        JPanel rateRow =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                0,
                                0
                        )
                );

        rateRow.setOpaque(false);

        rateRow.add(
                theme.label(
                        mine == 0
                        ? "Rate this doctor:"
                        : "Your rating:",
                        14,
                        true,
                        theme.BURGUNDY
                )
        );

        rateRow.add(
                Box.createHorizontalStrut(10)
        );

        rateRow.add(
                new theme.stars(
                        mine,
                        26,
                        n -> rateDoctor(d, n)
                )
        );

        rateRow.setAlignmentX(
                LEFT_ALIGNMENT
        );

        rateRow.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        rateRow.getPreferredSize().height
                )
        );

        content.add(Box.createVerticalGlue());

        content.add(rateRow);

        content.add(
                Box.createVerticalStrut(20)
        );

        // ==============================
        // BOOK APPOINTMENT BUTTON
        // ==============================

        theme.roundedbutton book =
                new theme.roundedbutton(
                        "Book Appointment",
                        theme.PRIMARY
                );

        book.setFont(
                theme.font(15, true)
        );

        book.addActionListener(
                e -> onBook.accept(selecteddoctor)
        );

        // ==============================
        // BACK BUTTON
        // ==============================

        theme.roundedbutton back =
                new theme.roundedbutton(
                        "< Back to Doctors",
                        theme.SECONDARY
                );

        back.setForeground(
                theme.BURGUNDY
        );

        back.addActionListener(
                e -> onBack.run()
        );

        // Button panel
        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                0,
                                0
                        )
                );

        buttons.setOpaque(false);

        buttons.add(book);

        buttons.add(
                Box.createHorizontalStrut(12)
        );

        buttons.add(back);

        buttons.setAlignmentX(
                LEFT_ALIGNMENT
        );

        content.add(buttons);

        // Refresh UI
        content.revalidate();

        content.repaint();
    }

    // ==============================
    // DOCTOR RATING
    // ==============================

    private void rateDoctor(
            doctor d,
            int stars
    ) {

        user u = manager.getCurrentUser();

        if (u == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please login to rate a doctor.",
                    "Login Required",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        String error =
                manager.rate(
                        d,
                        u.getPhone(),
                        stars
                );

        if (error != null) {

            JOptionPane.showMessageDialog(
                    this,
                    error,
                    "Cannot Rate",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Thank you! You rated "
                + d.getName()
                + " "
                + stars
                + " out of 5.",
                "Rating Saved",
                JOptionPane.INFORMATION_MESSAGE
        );

        setDoctor(d);
    }

    // ==============================
    // INFORMATION TILE
    // ==============================

    private JPanel tile(
            String title,
            String value,
            Color color
    ) {

        theme.roundedpanel t =
                new theme.roundedpanel(
                        color,
                        20
                );

        t.setLayout(
                new BoxLayout(
                        t,
                        BoxLayout.Y_AXIS
                )
        );

        t.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 14, 12, 14
                )
        );

        t.add(
                theme.label(
                        title,
                        12,
                        false,
                        theme.SUBTEXT
                )
        );

        t.add(
                Box.createVerticalStrut(5)
        );

        t.add(
                theme.label(
                        value,
                        15,
                        true,
                        theme.BURGUNDY
                )
        );

        return t;
    }
}
