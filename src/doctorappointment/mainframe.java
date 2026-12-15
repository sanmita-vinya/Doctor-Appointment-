package doctorappointment;

import javax.swing.*;
import java.awt.*;

/** Main window. Opens on Home; Login is shown only when the user chooses it or needs it to book. */
public class mainframe extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final appointmentmanager manager = new appointmentmanager();

    private final loginpanel login;
    private final homepanel home;
    private final doctordetailspanel details;
    private final bookingpanel booking;

    private doctor currentDoctor;   // doctor being viewed
    private doctor pendingDoctor;   // doctor a guest wanted to book before logging in

    public mainframe() {
        super("MediCare - Doctor Appointment Booking");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 720);
        setMinimumSize(new Dimension(900, 660));
        setLocationRelativeTo(null);

        login = new loginpanel(manager, this::afterLogin, this::cancelLogin);
        home = new homepanel(manager, this::showDetails, this::showLogin, this::logout);
        details = new doctordetailspanel(manager, this::showHome, this::showBooking);
        booking = new bookingpanel(manager, this::backToDetails, this::showHome);

        root.add(home, "home");
        root.add(login, "login");
        root.add(details, "details");
        root.add(booking, "booking");
        add(root);
        cards.show(root, "home");              // app opens on the home page
    }

    private void showHome() {
        home.refresh();
        cards.show(root, "home");
    }

    private void showLogin() {
        cards.show(root, "login");
    }

    private void cancelLogin() {
        pendingDoctor = null;
        showHome();
    }

    /** After login: continue to booking if the user was trying to book, else go Home. */
    private void afterLogin() {
        doctor d = pendingDoctor;
        pendingDoctor = null;
        home.refresh();
        if (d != null) showBooking(d);
        else showHome();
    }

    private void showDetails(doctor d) {
        currentDoctor = d;
        details.setDoctor(d);
        cards.show(root, "details");
    }

    private void backToDetails() {
        if (currentDoctor != null) details.setDoctor(currentDoctor);
        cards.show(root, "details");
    }

    private void showBooking(doctor d) {
        currentDoctor = d;
        if (manager.getCurrentUser() == null) {          // guests must login to book
            pendingDoctor = d;
            JOptionPane.showMessageDialog(this, "Please login or create an account to book an appointment.",
                    "Login Required", JOptionPane.INFORMATION_MESSAGE);
            showLogin();
            return;
        }
        booking.setDoctor(d);
        cards.show(root, "booking");
    }

    private void logout() {
        manager.setCurrentUser(null);
        pendingDoctor = null;
        showHome();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new mainframe().setVisible(true));
    }
}