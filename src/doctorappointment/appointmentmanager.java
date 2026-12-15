package doctorappointment;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Backend logic: doctors, login, ratings, booking, rescheduling and file storage. */
public class appointmentmanager {
    private static final Path DATA_FILE = Paths.get("appointments.csv");
    private static final Path USER_FILE = Paths.get("users.csv");
    private static final Path RATING_FILE = Paths.get("ratings.csv");

    private final List<doctor> doctors = new ArrayList<>();
    private final List<appointment> appointments = new ArrayList<>();
    private final List<user> users = new ArrayList<>();
    private final Map<String, Integer> ratings = new LinkedHashMap<>();   // "doctor|phone" -> stars
    private user currentUser;

    public appointmentmanager() {
        doctors.add(new doctor("Dr. Anita Rao", "General Physician", "MBBS, MD", 12, 500, 4.6, 214,
                "Dr. Anita Rao is a General Physician with 12 years of experience in primary care. She diagnoses and treats common illnesses such as fever, cold, infections, diabetes and high blood pressure, and manages long-term lifestyle conditions. She places strong focus on preventive care, routine health check-ups and patient education, and refers patients to specialists whenever needed.",
                LocalTime.of(9, 0), LocalTime.of(17, 0), 30));
        doctors.add(new doctor("Dr. Rahul Mehta", "Cardiologist", "MBBS, DM Cardiology", 18, 900, 4.8, 163,
                "Dr. Rahul Mehta is a senior Cardiologist with 18 years of experience in diagnosing and treating heart conditions. He specialises in hypertension, coronary artery disease, heart failure and rhythm disorders, and performs ECG, echocardiography and stress tests. He also guides patients on diet, exercise and long-term heart health after treatment.",
                LocalTime.of(10, 0), LocalTime.of(16, 0), 30));
        doctors.add(new doctor("Dr. Sneha Iyer", "Dermatologist", "MBBS, MD Dermatology", 9, 700, 4.5, 98,
                "Dr. Sneha Iyer is a Dermatologist with 9 years of experience in medical and cosmetic skin care. She treats acne, eczema, psoriasis, fungal infections, allergies, pigmentation and hair loss. She also advises on daily skin care routines and is known for her patient, gentle approach with both adults and teenagers.",
                LocalTime.of(11, 0), LocalTime.of(18, 0), 30));
        doctors.add(new doctor("Dr. Kiran Shetty", "Pediatrician", "MBBS, DCH", 14, 600, 4.7, 187,
                "Dr. Kiran Shetty is a Pediatrician with 14 years of experience caring for infants, children and teenagers. He provides vaccinations, growth and development monitoring, nutrition advice and treatment of common childhood illnesses such as fever, cough, infections and allergies. Parents value his friendly manner and clear guidance on child health.",
                LocalTime.of(9, 0), LocalTime.of(15, 0), 20));
        doctors.add(new doctor("Dr. Farah Khan", "Orthopedic", "MBBS, MS Orthopedics", 11, 800, 4.4, 76,
                "Dr. Farah Khan is an Orthopedic specialist with 11 years of experience in bone, joint and muscle care. She treats fractures, sports injuries, arthritis, back and neck pain and joint problems. Her approach focuses on non-surgical treatment and physiotherapy first, with surgery advised only when it is truly needed.",
                LocalTime.of(10, 0), LocalTime.of(17, 0), 30));
        doctors.add(new doctor("Dr. Vikram Nair", "ENT Specialist", "MBBS, MS ENT", 16, 650, 4.6, 121,
                "Dr. Vikram Nair is an ENT Specialist with 16 years of experience in ear, nose and throat care. He treats sinusitis, allergies, tonsillitis, hearing loss, ear infections, vertigo and voice problems. He also performs minor procedures in the clinic and advises patients on preventing recurring infections.",
                LocalTime.of(9, 30), LocalTime.of(14, 30), 30));
        loadAppointments();
        loadUsers();
        loadRatings();
    }

    // ---------------- Doctors ----------------
    public List<doctor> getDoctors() { return doctors; }

    public doctor findDoctor(String name) {
        for (doctor d : doctors) if (d.getName().equals(name)) return d;
        return null;
    }

    // ---------------- Login / register ----------------
    public user getCurrentUser() { return currentUser; }
    public void setCurrentUser(user u) { this.currentUser = u; }

    /** Creates an account. Returns an error message, or null on success. */
    public String register(String name, String phone, String password) {
        if (name.trim().isEmpty()) return "Please enter your full name.";
        if (!name.trim().matches("[A-Za-z .]+")) return "Name can contain only letters.";
        if (!phone.trim().matches("\\d{10}")) return "Phone number must be exactly 10 digits.";
        if (password.length() < 4) return "Password must be at least 4 characters.";
        for (user u : users) {
            if (u.getPhone().equals(phone.trim())) return "This phone number is already registered. Please login.";
        }
        users.add(new user(name.trim(), phone.trim(), hash(password)));
        saveUsers();
        return null;
    }

    /** Returns the matching user, or null if the phone/password is wrong. */
    public user login(String phone, String password) {
        for (user u : users) {
            if (u.getPhone().equals(phone.trim()) && u.getPasswordHash().equals(hash(password))) return u;
        }
        return null;
    }

    private static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            StringBuilder sb = new StringBuilder();
            for (byte b : md.digest(password.getBytes(StandardCharsets.UTF_8))) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    // ---------------- Ratings ----------------
    /** Average of the doctor's starting rating and the ratings given by patients. */
    public double getRating(doctor d) {
        double sum = d.getBaseRating() * d.getBaseReviews();
        int count = d.getBaseReviews();
        for (Map.Entry<String, Integer> e : ratings.entrySet()) {
            if (e.getKey().startsWith(d.getName() + "|")) { sum += e.getValue(); count++; }
        }
        return count == 0 ? 0 : sum / count;
    }

    public int getReviewCount(doctor d) {
        int count = d.getBaseReviews();
        for (String key : ratings.keySet()) if (key.startsWith(d.getName() + "|")) count++;
        return count;
    }

    public int getUserRating(doctor d, String phone) {
        Integer r = ratings.get(d.getName() + "|" + phone);
        return r == null ? 0 : r;
    }

    /** A patient can rate a doctor after booking with them. Returns an error message or null. */
    public String rate(doctor d, String phone, int stars) {
        if (stars < 1 || stars > 5) return "Please choose 1 to 5 stars.";
        boolean booked = appointments.stream().anyMatch(a -> a.getPhone().equals(phone)
                && a.getDoctorName().equals(d.getName()));
        if (!booked) return "You can rate a doctor after booking an appointment with them.";
        ratings.put(d.getName() + "|" + phone, stars);
        saveRatings();
        return null;
    }

    // ---------------- Appointments ----------------
    /** Appointments of the logged-in patient, earliest first. */
    public List<appointment> getMyAppointments() {
        if (currentUser == null) return new ArrayList<>();
        return appointments.stream()
                .filter(a -> a.getPhone().equals(currentUser.getPhone()))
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
        saveAppointments();
        return null;
    }

    /** Moves an appointment to a new date and time. Returns an error message or null. */
    public String reschedule(appointment old, LocalDate date, LocalTime time) {
        doctor d = findDoctor(old.getDoctorName());
        if (d == null) return "Doctor not found.";
        if (date == null || time == null) return "Please select a new date and time.";
        if (!isAvailable(d, date, time)) return "This slot is no longer available.";
        appointments.remove(old);
        appointments.add(new appointment(old.getDoctorName(), date, time, old.getPatientName(), old.getPhone()));
        saveAppointments();
        return null;
    }

    public void cancel(appointment a) {
        appointments.remove(a);
        saveAppointments();
    }

    // ---------------- File storage ----------------
    private void saveAppointments() {
        write(DATA_FILE, appointments.stream().map(appointment::toCsv).collect(Collectors.toList()));
    }

    private void saveUsers() {
        write(USER_FILE, users.stream().map(user::toCsv).collect(Collectors.toList()));
    }

    private void saveRatings() {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Integer> e : ratings.entrySet()) lines.add(e.getKey().replace("|", ",") + "," + e.getValue());
        write(RATING_FILE, lines);
    }

    private void write(Path file, List<String> lines) {
        try {
            Files.write(file, lines);
        } catch (IOException e) {
            System.err.println("Could not save " + file + ": " + e.getMessage());
        }
    }

    private List<String> read(Path file) {
        List<String> lines = new ArrayList<>();
        if (!Files.exists(file)) return lines;
        try {
            for (String line : Files.readAllLines(file)) if (!line.trim().isEmpty()) lines.add(line);
        } catch (IOException e) {
            System.err.println("Could not load " + file + ": " + e.getMessage());
        }
        return lines;
    }

    private void loadAppointments() {
        for (String line : read(DATA_FILE)) {
            try { appointments.add(appointment.fromCsv(line)); } catch (Exception ignored) { }
        }
    }

    private void loadUsers() {
        for (String line : read(USER_FILE)) {
            try { users.add(user.fromCsv(line)); } catch (Exception ignored) { }
        }
    }

    private void loadRatings() {
        for (String line : read(RATING_FILE)) {
            try {
                String[] p = line.split(",", -1);
                ratings.put(p[0] + "|" + p[1], Integer.parseInt(p[2]));
            } catch (Exception ignored) { }
        }
    }
}