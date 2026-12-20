package com.edushare.ui;

import com.edushare.model.Post;
import com.edushare.service.EduShareService;
import com.edushare.util.UIStyle;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class AdminModerationPanel extends JPanel {
    private final EduShareService service = EduShareService.getInstance();
    private final Runnable onDataChanged;

    private final JLabel lblStatUsers = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblStatPublished = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblStatPending = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblStatInteractions = new JLabel("0", SwingConstants.CENTER);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Post> allPosts;

    public AdminModerationPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(12, 14));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        // 4 thẻ thống kê tổng quan
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 14, 0));
        statsPanel.setBackground(UIStyle.BG_LIGHT);
        statsPanel.add(createStatCard("TỔNG NGƯỜI DÙNG", lblStatUsers, UIStyle.NAVY_DARK));
        statsPanel.add(createStatCard("BÀI VIẾT ĐÃ ĐĂNG", lblStatPublished, UIStyle.SUCCESS));
        statsPanel.add(createStatCard("BÀI CHỜ DUYỆT", lblStatPending, UIStyle.WARNING));
        statsPanel.add(createStatCard("TỔNG TƯƠNG TÁC", lblStatInteractions, UIStyle.ACCENT_BLUE));
        add(statsPanel, BorderLayout.NORTH);

        // Bảng kiểm duyệt bài viết
        String[] cols = {"Mã BV", "Tiêu đề bài viết", "Tác giả", "Danh mục", "Ngày tạo", "Trạng thái"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Thanh hành động duyệt / xem / xóa
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(UIStyle.BG_LIGHT);

        JButton btnPreview = UIStyle.createSecondaryButton("Xem nội dung");
        JButton btnApprove = UIStyle.createButton("Duyệt bài (Đã đăng)", UIStyle.SUCCESS, Color.WHITE);
        JButton btnDelete = UIStyle.createDangerButton("Xóa bài vi phạm");

        btnPreview.addActionListener(e -> previewSelected());
        btnApprove.addActionListener(e -> approveSelected());
        btnDelete.addActionListener(e -> deleteSelected());

        actions.add(btnPreview);
        actions.add(btnApprove);
        actions.add(btnDelete);
        add(actions, BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel createStatCard(String title, JLabel valLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new MatteBorder(4, 0, 0, 0, accent),
                new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(UIStyle.TEXT_MUTED);

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLabel.setForeground(accent);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        Map<String, Long> stats = service.getSystemStats();
        lblStatUsers.setText(String.valueOf(stats.get("users")));
        lblStatPublished.setText(String.valueOf(stats.get("publishedPosts")));
        lblStatPending.setText(String.valueOf(stats.get("pendingPosts")));
        lblStatInteractions.setText(String.valueOf(stats.get("interactions")));

        allPosts = service.getAllPostsForAdmin();
        tableModel.setRowCount(0);
        for (Post p : allPosts) {
            tableModel.addRow(new Object[]{
                    p.getMaBV(), p.getTieuDe(), p.getTenTacGia(),
                    p.getTenDM(), p.getNgayTao(), p.getTrangThai()
            });
        }
    }

    private void previewSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        new PostDetailDialog(SwingUtilities.getWindowAncestor(this), allPosts.get(row), this::refreshData)
                .setVisible(true);
    }

    private void approveSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn bài viết cần duyệt.");
            return;
        }
        Post p = allPosts.get(row);
        service.approvePost(p);
        JOptionPane.showMessageDialog(this, "Đã chuyển bài viết sang trạng thái \"Đã đăng\".");
        refreshData();
        onDataChanged.run();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn bài viết cần xóa.");
            return;
        }
        Post p = allPosts.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận xóa bài viết vi phạm \"" + p.getTieuDe() + "\"?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deletePost(p.getMaBV());
            refreshData();
            onDataChanged.run();
        }
    }
}