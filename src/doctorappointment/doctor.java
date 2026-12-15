package doctorappointment;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** A doctor's profile and working hours (used to generate time slots). */
public class doctor {
    private final String name, specialization, qualification, about;
    private final int experience, fee, slotMinutes, baseReviews;
    private final double baseRating;
    private final LocalTime startTime, endTime;

    public doctor(String name, String specialization, String qualification, int experience,
                  int fee, double baseRating, int baseReviews, String about,
                  LocalTime startTime, LocalTime endTime, int slotMinutes) {
        this.name = name;
        this.specialization = specialization;
        this.qualification = qualification;
        this.experience = experience;
        this.fee = fee;
        this.baseRating = baseRating;
        this.baseReviews = baseReviews;
        this.about = about;
        this.startTime = startTime;
        this.endTime = endTime;
        this.slotMinutes = slotMinutes;
    }

    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public String getQualification() { return qualification; }
    public String getAbout() { return about; }
    public int getExperience() { return experience; }
    public int getFee() { return fee; }
    public double getBaseRating() { return baseRating; }
    public int getBaseReviews() { return baseReviews; }

    public String getTimings() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("hh:mm a");
        return startTime.format(f) + " - " + endTime.format(f);
    }

    /** All slots in a working day, e.g. 09:00, 09:30, ... */
    public List<LocalTime> getAllSlots() {
        List<LocalTime> slots = new ArrayList<>();
        for (LocalTime t = startTime; t.isBefore(endTime); t = t.plusMinutes(slotMinutes)) {
            slots.add(t);
        }
        return slots;
    }

    @Override
    public String toString() { return name; }
}