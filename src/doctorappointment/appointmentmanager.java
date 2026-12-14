package doctorappointment;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Backend logic: doctors, availability, booking, cancelling and file storage. */
public class appointmentmanager {
    private static final Path DATA_FILE = Paths.get("appointments.csv");

    private final List<doctor> doctors = new ArrayList<>();
    private final List<appointment> appointments = new ArrayList<>();

    public appointmentmanager() {
        doctors.add(new doctor("Dr. Anita Rao", "General Physician", "MBBS, MD", 12, 500,
                "Dr. Anita treats everyday illnesses, fevers, infections and lifestyle conditions, and focuses on preventive health check-ups.",
                LocalTime.of(9, 0), LocalTime.of(17, 0), 30));
        doctors.add(new doctor("Dr. Rahul Mehta", "Cardiologist", "MBBS, DM Cardiology", 18, 900,
                "Dr. Rahul specialises in heart diseases, blood pressure management, ECG and echocardiography.",
                LocalTime.of(10, 0), LocalTime.of(16, 0), 30));
        doctors.add(new doctor("Dr. Sneha Iyer", "Dermatologist", "MBBS, MD Dermatology", 9, 700,
                "Dr. Sneha treats skin, hair and nail problems including acne, allergies and pigmentation.",
                LocalTime.of(11, 0), LocalTime.of(18, 0), 30));
        doctors.add(new doctor("Dr. Kiran Shetty", "Pediatrician", "MBBS, DCH", 14, 600,
                "Dr. Kiran provides child healthcare, vaccinations, growth monitoring and treatment of childhood illnesses.",
                LocalTime.of(9, 0), LocalTime.of(15, 0), 20));
        doctors.add(new doctor("Dr. Farah Khan", "Orthopedic", "MBBS, MS Orthopedics", 11, 800,
                "Dr. Farah treats bone, joint and muscle problems, fractures, sports injuries and arthritis.",
                LocalTime.of(10, 0), LocalTime.of(17, 0), 30));
        doctors.add(new doctor("Dr. Vikram Nair", "ENT Specialist", "MBBS, MS ENT", 16, 650,
                "Dr. Vikram treats ear, nose and throat conditions such as sinusitis, hearing problems and tonsillitis.",
                LocalTime.of(9, 30), LocalTime.of(14, 30), 30));
        load();
    }

    public List<doctor> getDoctors() { return doctors; }

    /** All appointments, earliest first. */
    public List<appointment> getAppointments() {
        return appointments.stream()
                .sorted((a, b) -> LocalDateTime.of(a.getDate(), a.getTime())
                        .compareTo(LocalDateTime.of(b.getDate(), b.getTime())))
                .collect(Collectors.toList());
    }

    public boolean isBooked(doctor d, LocalDate date, LocalTime time) {
        return appointments.stream().anyMatch(a -> a.getDoctorName().equals(d.getName())
                && a.getDate().equals(date) && a.getTime().equals(time));
    }

    /** A slot is available if it is not booked and not in the past. */
    public boolean isAvailable(doctor d, LocalDate date, LocalTime time) {
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) return false;
        return !isBooked(d, date, time);
    }

    public List<LocalTime> getAvailableSlots(doctor d, LocalDate date) {
        return d.getAllSlots().stream().filter(t -> isAvailable(d, date, t)).collect(Collectors.toList());
    }

    /** Validates and books. Returns an error message, or null on success. */
    public String book(doctor d, LocalDate date, LocalTime time, String patient, String phone) {
        if (d == null || date == null || time == null) return "Please select a date and time.";
        if (patient.trim().isEmpty()) return "Please enter the patient name.";
        if (!patient.trim().matches("[A-Za-z .]+")) return "Patient name can contain only letters.";
        if (!phone.trim().matches("\\d{10}")) return "Phone number must be exactly 10 digits.";
        if (!isAvailable(d, date, time)) return "This slot is no longer available.";
        appointments.add(new appointment(d.getName(), date, time, patient.trim(), phone.trim()));
        save();
        return null;
    }

    public void cancel(appointment a) {
        appointments.remove(a);
        save();
    }

    private void save() {
        List<String> lines = appointments.stream().map(appointment::toCsv).collect(Collectors.toList());
        try {
            Files.write(DATA_FILE, lines);
        } catch (IOException e) {
            System.err.println("Could not save appointments: " + e.getMessage());
        }
    }

    private void load() {
        if (!Files.exists(DATA_FILE)) return;
        try {
            for (String line : Files.readAllLines(DATA_FILE)) {
                if (!line.trim().isEmpty()) appointments.add(appointment.fromCsv(line));
            }
        } catch (Exception e) {
            System.err.println("Could not load appointments: " + e.getMessage());
        }
    }
}
