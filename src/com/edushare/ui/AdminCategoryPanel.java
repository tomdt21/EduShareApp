package com.edushare.ui;

import com.edushare.model.Category;
import com.edushare.service.EduShareService;
import com.edushare.util.UIStyle;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminCategoryPanel extends JPanel {
    private final EduShareService service = EduShareService.getInstance();
    private final Runnable onDataChanged;

    private final JTextField txtName = new JTextField();
    private final JSpinner spnOrder = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JCheckBox chkVisible = new JCheckBox("Hiển thị danh mục", true);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Category> categories;
    private Category selectedCategory;

    public AdminCategoryPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(16, 12));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("Quản lý danh mục nội dung");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.NAVY_DARK);
        add(title, BorderLayout.NORTH);

        // Khu vực 1 (Trái): Nhập liệu
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setPreferredSize(new Dimension(340, 0));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new CompoundBorder(
                new LineBorder(UIStyle.BORDER_COLOR, 1, true),
                new EmptyBorder(18, 18, 18, 18)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int r = 0;
        JLabel lblForm = new JLabel("Thông tin danh mục");
        lblForm.setFont(UIStyle.FONT_SUBTITLE);
        lblForm.setForeground(UIStyle.NAVY_DARK);
        gbc.gridy = r++; formPanel.add(lblForm, gbc);

        gbc.gridy = r++; formPanel.add(new JLabel("Tên danh mục *:"), gbc);
        txtName.setPreferredSize(new Dimension(0, 34));
        gbc.gridy = r++; formPanel.add(txtName, gbc);

        gbc.gridy = r++; formPanel.add(new JLabel("Thứ tự hiển thị:"), gbc);
        gbc.gridy = r++; formPanel.add(spnOrder, gbc);

        chkVisible.setBackground(Color.WHITE);
        gbc.gridy = r++; formPanel.add(chkVisible, gbc);

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        btnGrid.setBackground(Color.WHITE);
        JButton btnAdd = UIStyle.createPrimaryButton("Thêm mới");
        JButton btnUpdate = UIStyle.createNavyButton("Cập nhật");
        JButton btnDelete = UIStyle.createDangerButton("Xóa");
        JButton btnReset = UIStyle.createSecondaryButton("Làm mới");

        btnAdd.addActionListener(e -> handleAdd());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnReset.addActionListener(e -> clearForm());

        btnGrid.add(btnAdd);
        btnGrid.add(btnUpdate);
        btnGrid.add(btnDelete);
        btnGrid.add(btnReset);
        gbc.gridy = r++; gbc.insets = new Insets(16, 4, 4, 4);
        formPanel.add(btnGrid, gbc);

        gbc.gridy = r; gbc.weighty = 1.0;
        formPanel.add(new JLabel(), gbc);

        add(formPanel, BorderLayout.WEST);

        // Khu vực 2 (Phải): Bảng danh sách danh mục
        String[] cols = {"Mã DM", "Tên danh mục", "Thứ tự hiển thị", "Trạng thái hiển thị"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int rIdx, int cIdx) { return false; }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                selectedCategory = categories.get(table.getSelectedRow());
                txtName.setText(selectedCategory.getTenDM());
                spnOrder.setValue(selectedCategory.getThuTuHienThi());
                chkVisible.setSelected(selectedCategory.isHienThi());
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        categories = service.getAllCategories();
        tableModel.setRowCount(0);
        for (Category c : categories) {
            tableModel.addRow(new Object[]{
                    c.getMaDM(), c.getTenDM(), c.getThuTuHienThi(),
                    c.isHienThi() ? "Đang hiển thị" : "Đang ẩn"
            });
        }
    }

    private void handleAdd() {
        try {
            service.addCategory(txtName.getText(), (int) spnOrder.getValue(), chkVisible.isSelected());
            clearForm();
            refreshData();
            onDataChanged.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedCategory == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một danh mục trên bảng để cập nhật.");
            return;
        }
        try {
            service.updateCategory(selectedCategory, txtName.getText(),
                    (int) spnOrder.getValue(), chkVisible.isSelected());
            clearForm();
            refreshData();
            onDataChanged.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedCategory == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn danh mục cần xóa.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận xóa danh mục \"" + selectedCategory.getTenDM() + "\"?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteCategory(selectedCategory.getMaDM());
                clearForm();
                refreshData();
                onDataChanged.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedCategory = null;
        txtName.setText("");
        spnOrder.setValue(categories == null ? 1 : categories.size() + 1);
        chkVisible.setSelected(true);
        table.clearSelection();
    }
}