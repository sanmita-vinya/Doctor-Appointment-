package doctorappointment;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/** Shows the selected doctor's details with a "Book Appointment" button below. */
public class doctordetailspanel extends JPanel {
    private final JPanel content = new theme.roundedpanel(theme.LAVENDER, 32);
    private final Consumer<doctor> onBook;
    private final Runnable onBack;
    private doctor selecteddoctor;

    public doctordetailspanel(Runnable onBack, Consumer<doctor> onBook) {
        this.onBack = onBack;
        this.onBook = onBook;
        setLayout(new GridBagLayout());          // centres the card
        setBackground(theme.BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(26, 34, 26, 34));
        content.setPreferredSize(new Dimension(640, 500));
        add(content);
    }

    public void setDoctor(doctor d) {
        this.selecteddoctor = d;
        content.removeAll();

        // Top: avatar + name
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        top.add(new theme.avatar(d.getName(), theme.WHITE, 90));
        top.add(Box.createHorizontalStrut(18));
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        names.add(Box.createVerticalStrut(14));
        names.add(theme.label(d.getName(), 26, true, theme.TEXT));
        names.add(theme.label(d.getSpecialization(), 16, false, theme.SUBTEXT));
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
        content.add(Box.createVerticalGlue());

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

    private JPanel tile(String title, String value, Color color) {
        theme.roundedpanel t = new theme.roundedpanel(color, 20);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        t.add(theme.label(title, 12, false, theme.SUBTEXT));
        t.add(theme.label(value, 15, true, theme.TEXT));
        return t;
    }
}
