package com.edushare.ui;

import com.edushare.model.Category;
import com.edushare.model.Post;
import com.edushare.service.EduShareService;
import com.edushare.util.UIStyle;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SearchPanel extends JPanel {
    private final EduShareService service = EduShareService.getInstance();

    private final JTextField txtKeyword = new JTextField();
    private final JComboBox<String> cboType = new JComboBox<>(new String[]{"Tất cả", "Học thuật", "Kỹ năng mềm"});
    private final JComboBox<Category> cboCategory = new JComboBox<>();
    private final JComboBox<String> cboSort = new JComboBox<>(new String[]{"Mới nhất", "Nhiều lượt thích nhất", "Tiêu đề A-Z"});

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Post> currentResults;

    public SearchPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        // Thanh tìm kiếm & bộ lọc
        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(new CompoundBorder(
                new LineBorder(UIStyle.BORDER_COLOR, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; filterPanel.add(new JLabel("Từ khóa:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; filterPanel.add(txtKeyword, gbc);

        gbc.gridx = 2; gbc.weightx = 0; filterPanel.add(new JLabel("Loại:"), gbc);
        gbc.gridx = 3; filterPanel.add(cboType, gbc);

        gbc.gridx = 4; filterPanel.add(new JLabel("Danh mục:"), gbc);
        gbc.gridx = 5; filterPanel.add(cboCategory, gbc);

        gbc.gridx = 6; filterPanel.add(new JLabel("Sắp xếp:"), gbc);
        gbc.gridx = 7; filterPanel.add(cboSort, gbc);

        JButton btnSearch = UIStyle.createPrimaryButton("Tìm kiếm");
        btnSearch.addActionListener(e -> executeSearch());
        txtKeyword.addActionListener(e -> executeSearch());
        gbc.gridx = 8; filterPanel.add(btnSearch, gbc);

        add(filterPanel, BorderLayout.NORTH);

        // Danh sách kết quả
        String[] cols = {"Mã", "Tiêu đề bài viết", "Loại", "Danh mục", "Tác giả", "Tệp đính kèm", "Ngày đăng", "Thích"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(300);
        table.getColumnModel().getColumn(7).setMaxWidth(65);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(UIStyle.BG_LIGHT);
        JButton btnView = UIStyle.createNavyButton("Xem chi tiết bài viết đã chọn");
        btnView.addActionListener(e -> openSelectedPost());
        bottom.add(btnView);
        add(bottom, BorderLayout.SOUTH);

        refreshData();
    }

    public void refreshData() {
        cboCategory.removeAllItems();
        cboCategory.addItem(new Category(0, "Tất cả danh mục", 0, true));
        for (Category c : service.getVisibleCategories()) {
            cboCategory.addItem(c);
        }
        executeSearch();
    }

    public void searchWithKeyword(String keyword) {
        txtKeyword.setText(keyword == null ? "" : keyword);
        refreshData();
    }

    private void executeSearch() {
        Category selectedCat = (Category) cboCategory.getSelectedItem();
        Integer catId = selectedCat == null ? 0 : selectedCat.getMaDM();
        currentResults = service.searchPublishedPosts(
                txtKeyword.getText(),
                (String) cboType.getSelectedItem(),
                catId,
                (String) cboSort.getSelectedItem()
        );
        tableModel.setRowCount(0);
        for (Post p : currentResults) {
            tableModel.addRow(new Object[]{
                    p.getMaBV(), p.getTieuDe(), p.getLoaiNoiDung(),
                    p.getTenDM(), p.getTenTacGia(), p.getTenTepDinhKem(),
                    p.getNgayTao(), p.getLuotThich()
            });
        }
    }

    private void openSelectedPost() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một bài viết trong danh sách.");
            return;
        }
        Post p = currentResults.get(row);
        new PostDetailDialog(SwingUtilities.getWindowAncestor(this), p, this::executeSearch).setVisible(true);
    }
}