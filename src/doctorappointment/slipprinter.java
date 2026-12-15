package doctorappointment;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/** Draws the appointment slip, shows a preview, and prints it or saves it as an image. */
public class slipprinter implements Printable {
    private static final int W = 560, H = 450;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    private final appointment appt;
    private final doctor doc;

    public slipprinter(appointment appt, doctor doc) {
        this.appt = appt;
        this.doc = doc;
    }

    /** Preview dialog with the buttons Print / Save as Image / Close. */
    public static void show(Component parent, appointment appt, doctor doc) {
        slipprinter slip = new slipprinter(appt, doc);
        JLabel preview = new JLabel(new ImageIcon(slip.render()));
        String[] options = {"Print", "Save as Image", "Close"};
        int choice = JOptionPane.showOptionDialog(parent, preview, "Appointment Slip",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        if (choice == 0) slip.print(parent);
        else if (choice == 1) slip.saveImage(parent);
    }

    /** Draws the slip into an image. */
    public BufferedImage render() {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        draw(g2);
        g2.dispose();
        return img;
    }

    private void draw(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, W, H);

        // pastel header band + border
        g2.setColor(theme.LAVENDER);
        g2.fillRoundRect(10, 10, W - 20, 80, 24, 24);
        g2.setColor(new Color(0xC3B1F0));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(10, 10, W - 21, H - 21, 24, 24);

        g2.setColor(theme.TEXT);
        centre(g2, "MediCare Clinic", theme.font(26, true), 52);
        centre(g2, "Appointment Confirmation Slip", theme.font(14, false), 76);

        String[][] rows = {
                {"Reference No", appt.getRef()},
                {"Patient Name", appt.getPatientName()},
                {"Phone", appt.getPhone()},
                {"Doctor", appt.getDoctorName()},
                {"Specialization", doc == null ? "-" : doc.getSpecialization()},
                {"Date", appt.getDate().format(DATE_FMT)},
                {"Time", appt.getTime().format(TIME_FMT)},
                {"Consultation Fee", doc == null ? "-" : "Rs. " + doc.getFee()},
        };
        int y = 135;
        for (String[] row : rows) {
            g2.setColor(theme.SUBTEXT);
            g2.setFont(theme.font(14, true));
            g2.drawString(row[0], 45, y);
            g2.setColor(theme.TEXT);
            g2.setFont(theme.font(15, false));
            g2.drawString(row[1], 220, y);
            y += 30;
        }

        g2.setColor(new Color(0xE3D9D0));
        g2.drawLine(40, H - 60, W - 40, H - 60);
        g2.setColor(theme.SUBTEXT);
        centre(g2, "Please arrive 10 minutes early and carry this slip.", theme.font(12, false), H - 36);
    }

    private void centre(Graphics2D g2, String text, Font font, int y) {
        g2.setFont(font);
        g2.drawString(text, (W - g2.getFontMetrics().stringWidth(text)) / 2, y);
    }

    // ---------------- Printing ----------------
    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) {
        if (pageIndex > 0) return NO_SUCH_PAGE;
        Graphics2D g2 = (Graphics2D) g;
        g2.translate(pf.getImageableX(), pf.getImageableY());
        draw(g2);
        return PAGE_EXISTS;
    }

    private void print(Component parent) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Appointment Slip " + appt.getRef());
        job.setPrintable(this);
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(parent, "Could not print: " + ex.getMessage(),
                        "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveImage(Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("appointment_" + appt.getRef() + ".png"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".png")) file = new File(file.getPath() + ".png");
        try {
            ImageIO.write(render(), "png", file);
            JOptionPane.showMessageDialog(parent, "Slip saved to:\n" + file.getAbsolutePath(),
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Could not save: " + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
