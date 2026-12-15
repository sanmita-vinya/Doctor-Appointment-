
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

/**
 * Dusty Rose + Burgundy Appointment Slip
 * Preview, print and save appointment confirmation.
 */
public class slipprinter implements Printable {

    private static final int W = 560, H = 450;

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("hh:mm a");

    private final appointment appt;
    private final doctor doc;

    public slipprinter(appointment appt, doctor doc) {
        this.appt = appt;
        this.doc = doc;
    }

    // ==============================
    // PREVIEW DIALOG
    // ==============================

    public static void show(
            Component parent,
            appointment appt,
            doctor doc
    ) {

        slipprinter slip = new slipprinter(appt, doc);

        JLabel preview = new JLabel(new ImageIcon(slip.render()));

        String[] options = {
            "Print",
            "Save as Image",
            "Close"
        };

        int choice = JOptionPane.showOptionDialog(
                parent,
                preview,
                "Appointment Slip",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) {
            slip.print(parent);
        } else if (choice == 1) {
            slip.saveImage(parent);
        }
    }

    // ==============================
    // RENDER IMAGE
    // ==============================

    public BufferedImage render() {

        BufferedImage img = new BufferedImage(
                W, H,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g2 = img.createGraphics();

        draw(g2);

        g2.dispose();

        return img;
    }

    // ==============================
    // DRAW APPOINTMENT SLIP
    // ==============================

    private void draw(Graphics2D g2) {

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        // Background
        g2.setColor(theme.BG);
        g2.fillRect(0, 0, W, H);

        // Main white card
        g2.setColor(theme.WHITE);

        g2.fillRoundRect(
                12, 12,
                W - 24, H - 24,
                25, 25
        );

        // Outer border
        g2.setColor(theme.BORDER);

        g2.setStroke(new BasicStroke(2f));

        g2.drawRoundRect(
                12, 12,
                W - 25, H - 25,
                25, 25
        );

        // ==============================
        // HEADER
        // ==============================

        g2.setColor(theme.BURGUNDY);

        g2.fillRoundRect(
                13, 13,
                W - 26, 90,
                25, 25
        );

        // Square off lower header corners
        g2.fillRect(
                13, 65,
                W - 26, 38
        );

        // Clinic name
        g2.setColor(Color.WHITE);

        centre(
                g2,
                "MediCare Clinic",
                theme.font(27, true),
                53
        );

        // Subtitle
        g2.setColor(theme.BLUSH);

        centre(
                g2,
                "Appointment Confirmation Slip",
                theme.font(14, false),
                79
        );

        // ==============================
        // APPOINTMENT DETAILS
        // ==============================

        String[][] rows = {

            {"Reference No", appt.getRef()},

            {"Patient Name", appt.getPatientName()},

            {"Phone", appt.getPhone()},

            {"Doctor", appt.getDoctorName()},

            {"Specialization",
                doc == null ? "-" : doc.getSpecialization()},

            {"Date", appt.getDate().format(DATE_FMT)},

            {"Time", appt.getTime().format(TIME_FMT)},

            {"Consultation Fee",
                doc == null ? "-" : "Rs. " + doc.getFee()}
        };

        int y = 140;

        for (int i = 0; i < rows.length; i++) {

            // Alternate light row background
            if (i % 2 == 0) {

                g2.setColor(theme.LIGHT_PINK);

                g2.fillRoundRect(
                        32, y - 21,
                        W - 64, 27,
                        10, 10
                );
            }

            // Field name
            g2.setColor(theme.SUBTEXT);

            g2.setFont(theme.font(13, true));

            g2.drawString(
                    rows[i][0],
                    45,
                    y
            );

            // Field value
            g2.setColor(theme.TEXT);

            g2.setFont(theme.font(14, false));

            g2.drawString(
                    rows[i][1],
                    220,
                    y
            );

            y += 32;
        }

        // ==============================
        // FOOTER
        // ==============================

        g2.setColor(theme.BORDER);

        g2.setStroke(new BasicStroke(1.2f));

        g2.drawLine(
                40,
                H - 58,
                W - 40,
                H - 58
        );

        g2.setColor(theme.BURGUNDY);

        centre(
                g2,
                "Thank you for choosing MediCare Clinic!",
                theme.font(13, true),
                H - 39
        );

        g2.setColor(theme.SUBTEXT);

        centre(
                g2,
                "Please arrive 10 minutes early and carry this slip.",
                theme.font(11, false),
                H - 20
        );
    }

    // ==============================
    // CENTRE TEXT
    // ==============================

    private void centre(
            Graphics2D g2,
            String text,
            Font font,
            int y
    ) {

        g2.setFont(font);

        g2.drawString(
                text,
                (W - g2.getFontMetrics().stringWidth(text)) / 2,
                y
        );
    }

    // ==============================
    // PRINTING
    // ==============================

    @Override
    public int print(
            Graphics g,
            PageFormat pf,
            int pageIndex
    ) {

        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        double scaleX = pf.getImageableWidth() / W;
        double scaleY = pf.getImageableHeight() / H;

        double scale = Math.min(scaleX, scaleY);

        g2.translate(
                pf.getImageableX(),
                pf.getImageableY()
        );

        g2.scale(scale, scale);

        draw(g2);

        g2.dispose();

        return PAGE_EXISTS;
    }

    private void print(Component parent) {

        PrinterJob job = PrinterJob.getPrinterJob();

        job.setJobName(
                "Appointment Slip " + appt.getRef()
        );

        job.setPrintable(this);

        if (job.printDialog()) {

            try {

                job.print();

            } catch (PrinterException ex) {

                JOptionPane.showMessageDialog(
                        parent,
                        "Could not print: " + ex.getMessage(),
                        "Print Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // ==============================
    // SAVE AS IMAGE
    // ==============================

    private void saveImage(Component parent) {

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
                new File(
                        "appointment_" + appt.getRef() + ".png"
                )
        );

        if (chooser.showSaveDialog(parent)
                != JFileChooser.APPROVE_OPTION) {

            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".png")) {

            file = new File(
                    file.getPath() + ".png"
            );
        }

        try {

            ImageIO.write(
                    render(),
                    "png",
                    file
            );

            JOptionPane.showMessageDialog(
                    parent,
                    "Slip saved to:\n"
                    + file.getAbsolutePath(),
                    "Saved",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    parent,
                    "Could not save: " + ex.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
