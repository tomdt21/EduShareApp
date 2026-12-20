package com.edushare.ui;

import com.edushare.model.User;
import com.edushare.util.SessionContext;
import com.edushare.util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final HomePanel homePanel;
    private final SearchPanel searchPanel;
    private MyPostPanel myPostPanel;
    private AdminUserPanel adminUserPanel;
    private AdminCategoryPanel adminCategoryPanel;
    private AdminModerationPanel adminModerationPanel;

    public MainFrame() {
        setTitle("EduShare — Hệ thống chia sẻ kiến thức học tập & kỹ năng cho sinh viên");
        setSize(1220, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        homePanel = new HomePanel(this::openSearchWithKeyword);
        searchPanel = new SearchPanel();

        setLayout(new BorderLayout());
        add(createTopNavBar(), BorderLayout.NORTH);

        contentPanel.add(homePanel, "HOME");
        contentPanel.add(searchPanel, "SEARCH");

        if (SessionContext.isStudent() || SessionContext.isAdmin()) {
            myPostPanel = new MyPostPanel(this::refreshPublicViews);
            contentPanel.add(myPostPanel, "MY_POSTS");
        }
        if (SessionContext.isAdmin()) {
            adminUserPanel = new AdminUserPanel();
            adminCategoryPanel = new AdminCategoryPanel(this::refreshPublicViews);
            adminModerationPanel = new AdminModerationPanel(this::refreshPublicViews);
            contentPanel.add(adminUserPanel, "ADMIN_USERS");
            contentPanel.add(adminCategoryPanel, "ADMIN_CATEGORIES");
            contentPanel.add(adminModerationPanel, "ADMIN_MODERATION");
        }

        add(contentPanel, BorderLayout.CENTER);
        showView("HOME");
    }

    private JPanel createTopNavBar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(UIStyle.NAVY_DARK);
        nav.setBorder(new EmptyBorder(10, 20, 10, 20));

        // Trái: Logo + Menu điều hướng
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        JLabel logo = new JLabel("EDUSHARE");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setBorder(new EmptyBorder(0, 0, 0, 16));
        left.add(logo);

        left.add(makeNavBtn("Trang chủ", "HOME"));
        left.add(makeNavBtn("Tìm kiếm", "SEARCH"));

        if (SessionContext.isStudent() || SessionContext.isAdmin()) {
            left.add(makeNavBtn("Bài viết cá nhân", "MY_POSTS"));
        }
        if (SessionContext.isAdmin()) {
            left.add(makeNavBtn("QL Người dùng", "ADMIN_USERS"));
            left.add(makeNavBtn("QL Danh mục", "ADMIN_CATEGORIES"));
            left.add(makeNavBtn("Kiểm duyệt & Thống kê", "ADMIN_MODERATION"));
        }

        // Phải: Thông tin người dùng + Đăng xuất
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        User current = SessionContext.getCurrentUser();
        String userText = (current == null)
                ? "Khách (Chưa đăng nhập)"
                : current.getHoTen() + " [" + current.getVaiTro() + "]";
        JLabel lblUser = new JLabel(userText);
        lblUser.setFont(UIStyle.FONT_BOLD);
        lblUser.setForeground(new Color(226, 232, 240));
        right.add(lblUser);

        JButton btnAuth = UIStyle.createButton(
                current == null ? "Đăng nhập" : "Đăng xuất",
                current == null ? UIStyle.ACCENT_BLUE : UIStyle.DANGER,
                Color.WHITE
        );
        btnAuth.addActionListener(e -> {
            SessionContext.logout();
            dispose();
            new AuthFrame().setVisible(true);
        });
        right.add(btnAuth);

        nav.add(left, BorderLayout.WEST);
        nav.add(right, BorderLayout.EAST);
        return nav;
    }

    private JButton makeNavBtn(String title, String cardName) {
        JButton btn = UIStyle.createButton(title, new Color(41, 74, 122), Color.WHITE);
        btn.addActionListener(e -> showView(cardName));
        return btn;
    }

    private void showView(String cardName) {
        if ("HOME".equals(cardName)) homePanel.refreshData();
        if ("SEARCH".equals(cardName)) searchPanel.refreshData();
        if ("MY_POSTS".equals(cardName) && myPostPanel != null) myPostPanel.refreshData();
        if ("ADMIN_USERS".equals(cardName) && adminUserPanel != null) adminUserPanel.refreshData();
        if ("ADMIN_CATEGORIES".equals(cardName) && adminCategoryPanel != null) adminCategoryPanel.refreshData();
        if ("ADMIN_MODERATION".equals(cardName) && adminModerationPanel != null) adminModerationPanel.refreshData();
        cardLayout.show(contentPanel, cardName);
    }

    private void openSearchWithKeyword(String keyword) {
        searchPanel.searchWithKeyword(keyword);
        cardLayout.show(contentPanel, "SEARCH");
    }

    private void refreshPublicViews() {
        homePanel.refreshData();
        searchPanel.refreshData();
    }
}