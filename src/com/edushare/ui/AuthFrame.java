package com.edushare.ui;

import com.edushare.model.User;
import com.edushare.service.EduShareService;
import com.edushare.util.SessionContext;
import com.edushare.util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.prefs.Preferences;

public class AuthFrame extends JFrame {
    private static final String PREF_EMAIL_KEY = "edushare_saved_email";
    private final Preferences prefs = Preferences.userNodeForPackage(AuthFrame.class);
    private final EduShareService service = EduShareService.getInstance();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel formContainer = new JPanel(cardLayout);

    // Nút tab chuyển đổi
    private JButton btnTabLogin;
    private JButton btnTabRegister;

    // Thành phần form Đăng nhập (theo đặc tả Mục 2.3.1)
    private JTextField txtEmail;
    private JPasswordField pwdPassword;
    private JToggleButton btnTogglePassword;
    private JCheckBox chkRememberEmail;
    private JLabel lblErrorMessage;
    private JButton btnLogin;

    // Thành phần form Đăng ký (theo Hình 3.4)
    private JTextField txtRegName, txtRegPhone, txtRegEmail, txtRegAge, txtRegSchool, txtRegMajor;
    private JPasswordField pwdRegPassword;
    private JComboBox<String> cboRegGender;
    private JLabel lblRegError;

    public AuthFrame() {
        setTitle("EduShare — Đăng nhập & Đăng ký hệ thống");
        setSize(920, 610);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.add(createBrandPanel(), BorderLayout.WEST);
        root.add(createRightPanel(), BorderLayout.CENTER);
        setContentPane(root);

        loadSavedEmail();
        getRootPane().setDefaultButton(btnLogin);
    }

    private JPanel createBrandPanel() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(350, 610));
        panel.setBackground(UIStyle.NAVY_DARK);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(70, 32, 40, 32));

        JLabel lblLogo = new JLabel("EDUSHARE");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTagline = new JLabel("<html>Nền tảng chia sẻ tri thức học tập<br>&amp; kỹ năng dành cho sinh viên</html>");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblTagline.setForeground(new Color(203, 213, 225));
        lblTagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(lblLogo);
        panel.add(Box.createVerticalStrut(12));
        panel.add(lblTagline);
        panel.add(Box.createVerticalStrut(36));

        String[] highlights = {
                "• Kho tài liệu học tập được kiểm duyệt",
                "• Tìm kiếm nhanh theo từ khóa & danh mục",
                "• Tương tác bình luận & đóng góp cộng đồng",
                "• Phân quyền rõ ràng: Khách / SV / Admin"
        };
        for (String h : highlights) {
            JLabel lbl = new JLabel(h);
            lbl.setFont(UIStyle.FONT_REGULAR);
            lbl.setForeground(new Color(226, 232, 240));
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(lbl);
            panel.add(Box.createVerticalStrut(12));
        }

        panel.add(Box.createVerticalGlue());
        JLabel lblDemo = new JLabel("<html><small>Tài khoản test nhanh:<br>"
                + "Admin: admin@edushare.edu.vn / Admin@123<br>"
                + "SV: sv.nguyen@edushare.edu.vn / 123456<br>"
                + "Bị khóa: sv.khoa@edushare.edu.vn / 123456</small></html>");
        lblDemo.setForeground(new Color(148, 163, 184));
        lblDemo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblDemo);

        return panel;
    }

    private JPanel createRightPanel() {
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(new EmptyBorder(24, 42, 24, 42));

        // Thanh chuyển đổi Tab Đăng nhập / Đăng ký
        JPanel tabBar = new JPanel(new GridLayout(1, 2, 10, 0));
        tabBar.setBackground(Color.WHITE);
        tabBar.setBorder(new EmptyBorder(0, 0, 18, 0));

        btnTabLogin = UIStyle.createNavyButton("Đăng nhập");
        btnTabRegister = UIStyle.createSecondaryButton("Đăng ký");
        btnTabLogin.addActionListener(e -> switchTab("LOGIN"));
        btnTabRegister.addActionListener(e -> switchTab("REGISTER"));

        tabBar.add(btnTabLogin);
        tabBar.add(btnTabRegister);
        right.add(tabBar, BorderLayout.NORTH);

        formContainer.setBackground(Color.WHITE);
        formContainer.add(createLoginForm(), "LOGIN");
        formContainer.add(createRegisterForm(), "REGISTER");
        right.add(formContainer, BorderLayout.CENTER);

        return right;
    }

    private JPanel createLoginForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int row = 0;
        JLabel lblWelcome = new JLabel("Chào mừng bạn trở lại!");
        lblWelcome.setFont(UIStyle.FONT_TITLE);
        lblWelcome.setForeground(UIStyle.TEXT_DARK);
        gbc.gridy = row++;
        p.add(lblWelcome, gbc);

        gbc.gridy = row++;
        p.add(makeFieldLabel("Email / Tên đăng nhập *"), gbc);

        txtEmail = new JTextField();
        txtEmail.setFont(UIStyle.FONT_REGULAR);
        txtEmail.setPreferredSize(new Dimension(0, 36));
        gbc.gridy = row++;
        p.add(txtEmail, gbc);

        gbc.gridy = row++;
        p.add(makeFieldLabel("Mật khẩu *"), gbc);

        JPanel pwdPanel = new JPanel(new BorderLayout(6, 0));
        pwdPanel.setBackground(Color.WHITE);
        pwdPassword = new JPasswordField();
        pwdPassword.setFont(UIStyle.FONT_REGULAR);
        pwdPassword.setEchoChar('•');
        pwdPassword.setPreferredSize(new Dimension(0, 36));

        btnTogglePassword = new JToggleButton("Hiện");
        btnTogglePassword.setFocusPainted(false);
        btnTogglePassword.addActionListener(e -> {
            if (btnTogglePassword.isSelected()) {
                pwdPassword.setEchoChar((char) 0);
                btnTogglePassword.setText("Ẩn");
            } else {
                pwdPassword.setEchoChar('•');
                btnTogglePassword.setText("Hiện");
            }
        });
        pwdPanel.add(pwdPassword, BorderLayout.CENTER);
        pwdPanel.add(btnTogglePassword, BorderLayout.EAST);
        gbc.gridy = row++;
        p.add(pwdPanel, gbc);

        // Ghi nhớ email & Quên mật khẩu
        JPanel optPanel = new JPanel(new BorderLayout());
        optPanel.setBackground(Color.WHITE);
        chkRememberEmail = new JCheckBox("Ghi nhớ email");
        chkRememberEmail.setBackground(Color.WHITE);
        chkRememberEmail.setFont(UIStyle.FONT_REGULAR);

        JLabel lblForgot = new JLabel("Quên mật khẩu?");
        lblForgot.setForeground(UIStyle.ACCENT_BLUE);
        lblForgot.setFont(UIStyle.FONT_BOLD);
        lblForgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblForgot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(AuthFrame.this,
                        "Vui lòng liên hệ Quản trị viên (admin@edushare.edu.vn) để cấp lại mật khẩu.",
                        "Khôi phục mật khẩu", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        optPanel.add(chkRememberEmail, BorderLayout.WEST);
        optPanel.add(lblForgot, BorderLayout.EAST);
        gbc.gridy = row++;
        p.add(optPanel, gbc);

        lblErrorMessage = new JLabel(" ");
        lblErrorMessage.setForeground(UIStyle.DANGER);
        lblErrorMessage.setFont(UIStyle.FONT_REGULAR);
        gbc.gridy = row++;
        p.add(lblErrorMessage, gbc);

        btnLogin = UIStyle.createPrimaryButton("ĐĂNG NHẬP");
        btnLogin.setPreferredSize(new Dimension(0, 40));
        btnLogin.addActionListener(e -> handleLogin());
        gbc.gridy = row++;
        p.add(btnLogin, gbc);

        JButton btnGuest = UIStyle.createSecondaryButton("Tiếp tục với tư cách Khách (Chỉ xem)");
        btnGuest.setPreferredSize(new Dimension(0, 36));
        btnGuest.addActionListener(e -> {
            SessionContext.logout();
            dispose();
            new MainFrame().setVisible(true);
        });
        gbc.gridy = row++;
        gbc.insets = new Insets(10, 0, 6, 0);
        p.add(btnGuest, gbc);

        return p;
    }

    private JPanel createRegisterForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;

        txtRegName = createInput();
        txtRegPhone = createInput();
        txtRegEmail = createInput();
        pwdRegPassword = new JPasswordField();
        pwdRegPassword.setPreferredSize(new Dimension(0, 32));
        cboRegGender = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        txtRegAge = createInput();
        txtRegAge.setText("20");
        txtRegSchool = createInput();
        txtRegMajor = createInput();

        addPair(p, gbc, 0, "Họ tên *", txtRegName, "Số điện thoại *", txtRegPhone);
        addPair(p, gbc, 2, "Email *", txtRegEmail, "Mật khẩu * (>=6 ký tự)", pwdRegPassword);
        addPair(p, gbc, 4, "Giới tính", cboRegGender, "Tuổi *", txtRegAge);
        addPair(p, gbc, 6, "Trường học *", txtRegSchool, "Chuyên ngành *", txtRegMajor);

        lblRegError = new JLabel(" ");
        lblRegError.setForeground(UIStyle.DANGER);
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        p.add(lblRegError, gbc);

        JButton btnRegister = UIStyle.createPrimaryButton("TẠO TÀI KHOẢN SINH VIÊN");
        btnRegister.setPreferredSize(new Dimension(0, 38));
        btnRegister.addActionListener(e -> handleRegister());
        gbc.gridy = 9;
        p.add(btnRegister, gbc);

        return p;
    }

    private void addPair(JPanel p, GridBagConstraints gbc, int startRow,
                         String l1, JComponent c1, String l2, JComponent c2) {
        gbc.gridwidth = 1;
        gbc.gridy = startRow;
        gbc.gridx = 0; p.add(makeFieldLabel(l1), gbc);
        gbc.gridx = 1; p.add(makeFieldLabel(l2), gbc);
        gbc.gridy = startRow + 1;
        gbc.gridx = 0; p.add(c1, gbc);
        gbc.gridx = 1; p.add(c2, gbc);
    }

    private JTextField createInput() {
        JTextField f = new JTextField();
        f.setFont(UIStyle.FONT_REGULAR);
        f.setPreferredSize(new Dimension(0, 32));
        return f;
    }

    private JLabel makeFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIStyle.FONT_BOLD);
        l.setForeground(UIStyle.TEXT_DARK);
        return l;
    }

    private void switchTab(String tab) {
        cardLayout.show(formContainer, tab);
        if ("LOGIN".equals(tab)) {
            btnTabLogin.setBackground(UIStyle.NAVY_DARK);
            btnTabLogin.setForeground(Color.WHITE);
            btnTabRegister.setBackground(new Color(226, 232, 240));
            btnTabRegister.setForeground(UIStyle.TEXT_DARK);
            getRootPane().setDefaultButton(btnLogin);
        } else {
            btnTabRegister.setBackground(UIStyle.NAVY_DARK);
            btnTabRegister.setForeground(Color.WHITE);
            btnTabLogin.setBackground(new Color(226, 232, 240));
            btnTabLogin.setForeground(UIStyle.TEXT_DARK);
        }
    }

    private void loadSavedEmail() {
        String saved = prefs.get(PREF_EMAIL_KEY, "");
        if (!saved.isEmpty()) {
            txtEmail.setText(saved);
            chkRememberEmail.setSelected(true);
            SwingUtilities.invokeLater(() -> pwdPassword.requestFocusInWindow());
        } else {
            SwingUtilities.invokeLater(() -> txtEmail.requestFocusInWindow());
        }
    }

    private void handleLogin() {
        lblErrorMessage.setText(" ");
        btnLogin.setEnabled(false);
        btnLogin.setText("Đang xác thực...");

        String email = txtEmail.getText();
        char[] pwd = pwdPassword.getPassword();

        // Chạy xác thực trên SwingWorker để tránh treo giao diện (EDT)
        new SwingWorker<User, Void>() {
            private Exception error;

            @Override
            protected User doInBackground() {
                try {
                    return service.login(email, pwd);
                } catch (Exception ex) {
                    error = ex;
                    return null;
                } finally {
                    Arrays.fill(pwd, '\0'); // Xóa vết mật khẩu trong bộ nhớ Heap
                }
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                btnLogin.setText("ĐĂNG NHẬP");
                if (error != null) {
                    lblErrorMessage.setText("(!) " + error.getMessage());
                    pwdPassword.setText("");
                    pwdPassword.requestFocusInWindow();
                } else {
                    if (chkRememberEmail.isSelected()) {
                        prefs.put(PREF_EMAIL_KEY, email.trim());
                    } else {
                        prefs.remove(PREF_EMAIL_KEY);
                    }
                    dispose();
                    new MainFrame().setVisible(true);
                }
            }
        }.execute();
    }

    private void handleRegister() {
        lblRegError.setText(" ");
        char[] pwd = pwdRegPassword.getPassword();
        try {
            int age = Integer.parseInt(txtRegAge.getText().trim());
            User u = service.register(
                    txtRegName.getText(), txtRegPhone.getText(), txtRegEmail.getText(),
                    pwd, (String) cboRegGender.getSelectedItem(), age,
                    txtRegSchool.getText(), txtRegMajor.getText()
            );
            JOptionPane.showMessageDialog(this,
                    "Đăng ký thành công cho " + u.getHoTen() + "! Vui lòng đăng nhập.",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
            txtEmail.setText(u.getEmail());
            pwdPassword.setText("");
            switchTab("LOGIN");
        } catch (NumberFormatException nfe) {
            lblRegError.setText("(!) Tuổi phải là số nguyên hợp lệ.");
        } catch (Exception ex) {
            lblRegError.setText("(!) " + ex.getMessage());
        } finally {
            Arrays.fill(pwd, '\0');
        }
    }
}