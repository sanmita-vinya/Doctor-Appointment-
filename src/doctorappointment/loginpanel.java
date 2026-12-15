package doctorappointment;

import javax.swing.*;
import java.awt.*;

/** Login and registration screen for patients. */
public class loginpanel extends JPanel {
    private final appointmentmanager manager;
    private final Runnable onLoggedIn, onBack;
    private final CardLayout forms = new CardLayout();
    private final JPanel formPanel = new JPanel(forms);

    private final JTextField loginPhone = theme.textfield();
    private final JPasswordField loginPass = theme.passwordfield();
    private final JTextField regName = theme.textfield();
    private final JTextField regPhone = theme.textfield();
    private final JPasswordField regPass = theme.passwordfield();
    private final JPasswordField regConfirm = theme.passwordfield();

    public loginpanel(appointmentmanager manager, Runnable onLoggedIn, Runnable onBack) {
        this.manager = manager;
        this.onLoggedIn = onLoggedIn;
        this.onBack = onBack;
        setLayout(new GridBagLayout());
        setBackground(theme.BG);

        theme.roundedpanel card = new theme.roundedpanel(theme.SKY, 32);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(28, 38, 28, 38));
        card.setPreferredSize(new Dimension(470, 590));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JButton backBtn = linkButton("< Back to Home");
        backBtn.setAlignmentX(LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> {
            forms.show(formPanel, "login");
            onBack.run();
        });
        head.add(backBtn);
        head.add(Box.createVerticalStrut(8));
        JLabel title = theme.label("MediCare Clinic", 28, true, theme.TEXT);
        JLabel sub = theme.label("Login to book and manage your appointments", 13, false, theme.SUBTEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        head.add(title);
        head.add(Box.createVerticalStrut(4));
        head.add(sub);
        card.add(head, BorderLayout.NORTH);

        // ----- login form -----
        theme.roundedbutton loginBtn = new theme.roundedbutton("Login", theme.PRIMARY);
        loginBtn.addActionListener(e -> doLogin());
        JButton toRegister = linkButton("New patient? Create an account");
        toRegister.addActionListener(e -> forms.show(formPanel, "register"));
        loginPass.addActionListener(e -> doLogin());
        formPanel.add(buildForm("Welcome back",
                new String[]{"Phone Number", "Password"},
                new JComponent[]{loginPhone, loginPass}, loginBtn, toRegister), "login");

        // ----- register form -----
        theme.roundedbutton regBtn = new theme.roundedbutton("Create Account", theme.PRIMARY);
        regBtn.addActionListener(e -> doRegister());
        JButton toLogin = linkButton("Already registered? Login");
        toLogin.addActionListener(e -> forms.show(formPanel, "login"));
        regConfirm.addActionListener(e -> doRegister());
        formPanel.add(buildForm("Create your account",
                new String[]{"Full Name", "Phone Number (10 digits)", "Password (min 4 characters)", "Confirm Password"},
                new JComponent[]{regName, regPhone, regPass, regConfirm}, regBtn, toLogin), "register");

        formPanel.setOpaque(false);
        card.add(formPanel, BorderLayout.CENTER);
        add(card);
        forms.show(formPanel, "login");
    }

    private JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setForeground(new Color(0x6B58B5));
        b.setFont(theme.font(13, true));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel buildForm(String heading, String[] labels, JComponent[] fields,
                             JButton primary, JButton link) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        c.insets = new Insets(8, 0, 10, 0);
        c.gridy = row++; p.add(theme.label(heading, 18, true, theme.TEXT), c);
        for (int i = 0; i < labels.length; i++) {
            c.insets = new Insets(8, 0, 2, 0);
            c.gridy = row++; p.add(theme.label(labels[i], 13, true, theme.TEXT), c);
            c.insets = new Insets(0, 0, 2, 0);
            c.gridy = row++; p.add(fields[i], c);
        }
        JPanel btn = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btn.setOpaque(false);
        btn.add(primary);
        c.insets = new Insets(18, 0, 4, 0);
        c.gridy = row++; p.add(btn, c);
        JPanel lnk = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        lnk.setOpaque(false);
        lnk.add(link);
        c.insets = new Insets(0, 0, 0, 0);
        c.gridy = row++; p.add(lnk, c);
        c.weighty = 1;
        c.gridy = row; p.add(Box.createVerticalGlue(), c);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(p, BorderLayout.NORTH);
        return wrap;
    }

    private void doLogin() {
        user u = manager.login(loginPhone.getText(), new String(loginPass.getPassword()));
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Incorrect phone number or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        finishLogin(u);
    }

    private void doRegister() {
        String pass = new String(regPass.getPassword());
        if (!pass.equals(new String(regConfirm.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Cannot Register", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String error = manager.register(regName.getText(), regPhone.getText(), pass);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Cannot Register", JOptionPane.ERROR_MESSAGE);
            return;
        }
        user u = manager.login(regPhone.getText(), pass);
        JOptionPane.showMessageDialog(this, "Account created. Welcome, " + u.getName() + "!",
                "Registered", JOptionPane.INFORMATION_MESSAGE);
        finishLogin(u);
    }

    private void finishLogin(user u) {
        manager.setCurrentUser(u);
        loginPhone.setText("");
        loginPass.setText("");
        regName.setText("");
        regPhone.setText("");
        regPass.setText("");
        regConfirm.setText("");
        forms.show(formPanel, "login");
        onLoggedIn.run();
    }
}