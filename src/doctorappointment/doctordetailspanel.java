package doctorappointment;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/** Shows the selected doctor's details, rating, and a "Book Appointment" button below. */
public class doctordetailspanel extends JPanel {
    private final JPanel content = new theme.roundedpanel(theme.LAVENDER, 32);
    private final appointmentmanager manager;
    private final Consumer<doctor> onBook;
    private final Runnable onBack;
    private doctor selecteddoctor;

    public doctordetailspanel(appointmentmanager manager, Runnable onBack, Consumer<doctor> onBook) {
        this.manager = manager;
        this.onBack = onBack;
        this.onBook = onBook;
        setLayout(new GridBagLayout());          // centres the card
        setBackground(theme.BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(26, 34, 26, 34));
        content.setPreferredSize(new Dimension(640, 600));
        add(content);
    }

    public void setDoctor(doctor d) {
        this.selecteddoctor = d;
        content.removeAll();

        // Top: avatar + name + rating
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        top.add(new theme.avatar(d.getName(), theme.WHITE, 90));
        top.add(Box.createHorizontalStrut(18));
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        names.add(Box.createVerticalStrut(6));
        names.add(theme.label(d.getName(), 26, true, theme.TEXT));
        names.add(theme.label(d.getSpecialization(), 16, false, theme.SUBTEXT));
        names.add(Box.createVerticalStrut(6));
        JPanel ratingRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        ratingRow.setOpaque(false);
        ratingRow.add(new theme.stars(manager.getRating(d), 18));
        ratingRow.add(Box.createHorizontalStrut(8));
        ratingRow.add(theme.label(String.format("%.1f  (%d reviews)", manager.getRating(d),
                manager.getReviewCount(d)), 13, true, theme.TEXT));
        ratingRow.setAlignmentX(LEFT_ALIGNMENT);
        names.add(ratingRow);
        top.add(names);
        top.setAlignmentX(LEFT_ALIGNMENT);
        content.add(top);
        content.add(Box.createVerticalStrut(20));

        // Info tiles
        JPanel tiles = new JPanel(new GridLayout(2, 2, 12, 12));
        tiles.setOpaque(false);
        tiles.add(tile("Qualification", d.getQualification(), theme.MINT));
        tiles.add(tile("Experience", d.getExperience() + " years", theme.PEACH));
        tiles.add(tile("Consultation Fee", "Rs. " + d.getFee(), theme.PINK));
        tiles.add(tile("Timings", d.getTimings(), theme.SKY));
        tiles.setAlignmentX(LEFT_ALIGNMENT);
        tiles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        content.add(tiles);
        content.add(Box.createVerticalStrut(18));

        // About
        JLabel aboutTitle = theme.label("About", 16, true, theme.TEXT);
        aboutTitle.setAlignmentX(LEFT_ALIGNMENT);
        content.add(aboutTitle);
        content.add(Box.createVerticalStrut(6));
        JTextArea about = new JTextArea(d.getAbout());
        about.setLineWrap(true);
        about.setWrapStyleWord(true);
        about.setEditable(false);
        about.setOpaque(false);
        about.setFont(theme.font(14, false));
        about.setForeground(theme.TEXT);
        about.setAlignmentX(LEFT_ALIGNMENT);
        content.add(about);
        content.add(Box.createVerticalStrut(10));

        // Rate this doctor (clickable stars)
        user u = manager.getCurrentUser();
        int mine = (u == null) ? 0 : manager.getUserRating(d, u.getPhone());
        JPanel rateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rateRow.setOpaque(false);
        rateRow.add(theme.label(mine == 0 ? "Rate this doctor:" : "Your rating:", 14, true, theme.TEXT));
        rateRow.add(Box.createHorizontalStrut(10));
        rateRow.add(new theme.stars(mine, 26, n -> rateDoctor(d, n)));
        rateRow.setAlignmentX(LEFT_ALIGNMENT);
        rateRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, rateRow.getPreferredSize().height));
        content.add(Box.createVerticalGlue());
        content.add(rateRow);
        content.add(Box.createVerticalStrut(16));

        // Buttons (Book Appointment sits below the details)
        theme.roundedbutton book = new theme.roundedbutton("Book Appointment", theme.PRIMARY);
        book.setFont(theme.font(16, true));
        book.addActionListener(e -> onBook.accept(selecteddoctor));
        theme.roundedbutton back = new theme.roundedbutton("< Back to Doctors", theme.WHITE);
        back.addActionListener(e -> onBack.run());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(book);
        buttons.add(Box.createHorizontalStrut(12));
        buttons.add(back);
        buttons.setAlignmentX(LEFT_ALIGNMENT);
        content.add(buttons);

        content.revalidate();
        content.repaint();
    }

        private void rateDoctor(doctor d, int stars) {
        user u = manager.getCurrentUser();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Please login to rate a doctor.",
                    "Login Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String error = manager.rate(d, u.getPhone(), stars);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Cannot Rate", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Thank you! You rated " + d.getName() + " " + stars + " out of 5.",
                "Rating Saved", JOptionPane.INFORMATION_MESSAGE);
        setDoctor(d);
    }

    private JPanel tile(String title, String value, Color color) {
        theme.roundedpanel t = new theme.roundedpanel(color, 20);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        t.add(theme.label(title, 12, false, theme.SUBTEXT));
        t.add(theme.label(value, 15, true, theme.TEXT));
        return t;
    }
}