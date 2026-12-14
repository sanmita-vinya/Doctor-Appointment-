package doctorappointment;

import javax.swing.*;
import java.awt.*;

/** Main window. Switches between Home, Doctor Details and Booking screens. */
public class mainframe extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final appointmentmanager manager = new appointmentmanager();

    private final homepanel home;
    private final doctordetailspanel details;
    private final bookingpanel booking;

    public mainframe() {
        super("MediCare - Doctor Appointment Booking");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 700);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);

        home = new homepanel(manager, this::showDetails);
        details = new doctordetailspanel(this::showHome, this::showBooking);
        booking = new bookingpanel(manager, () -> cards.show(root, "details"), this::showHome);

        root.add(home, "home");
        root.add(details, "details");
        root.add(booking, "booking");
        add(root);
        cards.show(root, "home");
    }

    private void showHome() {
        home.refresh();
        cards.show(root, "home");
    }

    private void showDetails(doctor d) {
        details.setDoctor(d);
        cards.show(root, "details");
    }

    private void showBooking(doctor d) {
        booking.setDoctor(d);
        cards.show(root, "booking");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new mainframe().setVisible(true));
    }
}