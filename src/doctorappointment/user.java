package doctorappointment;

/** A registered patient account. The password is stored as a SHA-256 hash. */
public class user {
    private final String name;
    private final String phone;
    private final String passwordHash;

    public user(String name, String phone, String passwordHash) {
        this.name = name;
        this.phone = phone;
        this.passwordHash = passwordHash;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getPasswordHash() { return passwordHash; }

    public String toCsv() {
        return String.join(",", name.replace(",", " "), phone, passwordHash);
    }

    public static user fromCsv(String line) {
        String[] p = line.split(",", -1);
        return new user(p[0], p[1], p[2]);
    }
}
