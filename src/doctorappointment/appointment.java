package doctorappointment;

import java.time.LocalDate;
import java.time.LocalTime;

/** A confirmed appointment. */
public class appointment {
    private final String doctorName;
    private final LocalDate date;
    private final LocalTime time;
    private final String patientName;
    private final String phone;

    public appointment(String doctorName, LocalDate date, LocalTime time,
                       String patientName, String phone) {
        this.doctorName = doctorName;
        this.date = date;
        this.time = time;
        this.patientName = patientName;
        this.phone = phone;
    }

    public String getDoctorName() { return doctorName; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public String getPatientName() { return patientName; }
    public String getPhone() { return phone; }

    public String toCsv() {
        return String.join(",", doctorName.replace(",", " "), date.toString(),
                time.toString(), patientName.replace(",", " "), phone);
    }

    public static appointment fromCsv(String line) {
        String[] p = line.split(",", -1);
        return new appointment(p[0], LocalDate.parse(p[1]), LocalTime.parse(p[2]), p[3], p[4]);
    }
}
