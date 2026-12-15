package doctorappointment;

import javax.swing.*;
import java.awt.*;

/** Main window. Switches between Login, Home, Doctor Details and Booking screens. */
public class mainframe extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final appointmentmanager manager = new appointmentmanager();

    private final loginpanel login;
    private final homepanel home;
    private final doctordetailspanel details;
    private final bookingpanel booking;

    public mainframe() {
        super("MediCare - Doctor Appointment Booking");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 720);
        setMinimumSize(new Dimension(900, 660));
        setLocationRelativeTo(null);

        login = new loginpanel(manager, this::showHome);
        home = new homepanel(manager, this::showDetails, this::logout);
        details = new doctordetailspanel(manager, this::showHome, this::showBooking);
        booking = new bookingpanel(manager, () -> cards.show(root, "details"), this::showHome);

        root.add(login, "login");
        root.add(home, "home");
        root.add(details, "details");
        root.add(booking, "booking");
        add(root);
        cards.show(root, "login");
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

    private void logout() {
        manager.setCurrentUser(null);
        cards.show(root, "login");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new mainframe().setVisible(true));
    }
}