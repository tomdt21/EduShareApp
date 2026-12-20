package com.edushare.ui;

import com.edushare.model.User;
import com.edushare.service.EduShareService;
import com.edushare.util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminUserPanel extends JPanel {
    private final EduShareService service = EduShareService.getInstance();

    private final JTextField txtSearch = new JTextField();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<User> users;

    public AdminUserPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(UIStyle.BG_LIGHT);
        JLabel title = new JLabel("Quản lý người dùng");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.NAVY_DARK);

        JPanel searchBar = new JPanel(new BorderLayout(6, 0));
        searchBar.setOpaque(false);
        txtSearch.setPreferredSize(new Dimension(260, 34));
        JButton btnSearch = UIStyle.createPrimaryButton("Tìm tài khoản");
        btnSearch.addActionListener(e -> refreshData());
        txtSearch.addActionListener(e -> refreshData());
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(btnSearch, BorderLayout.EAST);

        top.add(title, BorderLayout.WEST);
        top.add(searchBar, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        String[] cols = {"Mã ND", "Tên người dùng", "Email", "Ngày tạo tài khoản", "Vai trò", "Trạng thái hoạt động"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(65);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(UIStyle.BG_LIGHT);
        JButton btnToggle = UIStyle.createDangerButton("Khóa / Mở khóa tài khoản");
        btnToggle.addActionListener(e -> handleToggleStatus());
        bottom.add(btnToggle);
        add(bottom, BorderLayout.SOUTH);

        refreshData();
    }

    public void refreshData() {
        users = service.searchUsers(txtSearch.getText());
        tableModel.setRowCount(0);
        for (User u : users) {
            tableModel.addRow(new Object[]{
                    u.getMaND(), u.getHoTen(), u.getEmail(), u.getNgayTao(),
                    u.getVaiTro(), u.isDangHoatDong() ? "Đang hoạt động" : "Bị khóa"
            });
        }
    }

    private void handleToggleStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn người dùng cần thao tác.");
            return;
        }
        User target = users.get(row);
        String action = target.isDangHoatDong() ? "KHÓA" : "MỞ KHÓA";
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn " + action + " tài khoản " + target.getEmail() + "?",
                "Xác nhận quản trị", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.toggleUserStatus(target);
                refreshData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Không hợp lệ", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}