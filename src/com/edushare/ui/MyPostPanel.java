package com.edushare.ui;

import com.edushare.model.Category;
import com.edushare.model.Post;
import com.edushare.model.User;
import com.edushare.service.EduShareService;
import com.edushare.util.SessionContext;
import com.edushare.util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class MyPostPanel extends JPanel {
    private final EduShareService service = EduShareService.getInstance();
    private final Runnable onDataChanged;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Post> myPosts;

    public MyPostPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UIStyle.BG_LIGHT);
        JLabel title = new JLabel("Quản lý bài viết cá nhân");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.NAVY_DARK);

        JButton btnAdd = UIStyle.createPrimaryButton("+ Thêm bài viết mới");
        btnAdd.addActionListener(e -> openEditorDialog(null));
        top.add(title, BorderLayout.WEST);
        top.add(btnAdd, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        String[] cols = {"Ảnh đại diện", "Tiêu đề", "Danh mục", "Tệp đính kèm", "Ngày tạo", "Trạng thái"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);
        table.getColumnModel().getColumn(1).setPreferredWidth(300);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(UIStyle.BG_LIGHT);
        JButton btnEdit = UIStyle.createNavyButton("Sửa bài viết");
        JButton btnDelete = UIStyle.createDangerButton("Xóa bài viết");

        btnEdit.addActionListener(e -> editSelected());
        btnDelete.addActionListener(e -> deleteSelected());
        actions.add(btnEdit);
        actions.add(btnDelete);
        add(actions, BorderLayout.SOUTH);

        refreshData();
    }

    public void refreshData() {
        User current = SessionContext.getCurrentUser();
        if (current == null) return;
        myPosts = service.getPostsByAuthor(current.getMaND());
        tableModel.setRowCount(0);
        for (Post p : myPosts) {
            tableModel.addRow(new Object[]{
                    p.getDuongDanAnh().isEmpty() ? "(Mặc định)" : p.getDuongDanAnh(),
                    p.getTieuDe(), p.getTenDM(), p.getTenTepDinhKem(),
                    p.getNgayTao(), p.getTrangThai()
            });
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn bài viết cần sửa.");
            return;
        }
        openEditorDialog(myPosts.get(row));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn bài viết cần xóa.");
            return;
        }
        Post target = myPosts.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa bài viết \"" + target.getTieuDe() + "\"?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            service.deletePost(target.getMaBV());
            refreshData();
            onDataChanged.run();
        }
    }

    private void openEditorDialog(Post existing) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                existing == null ? "Thêm bài viết mới" : "Chỉnh sửa bài viết",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(620, 520);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 18, 16, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField txtTitle = new JTextField(existing == null ? "" : existing.getTieuDe());
        JTextField txtShort = new JTextField(existing == null ? "" : existing.getMoTaNgan());
        JComboBox<String> cboType = new JComboBox<>(new String[]{"Học thuật", "Kỹ năng mềm"});
        JComboBox<Category> cboCat = new JComboBox<>();
        for (Category c : service.getVisibleCategories()) {
            cboCat.addItem(c);
            if (existing != null && c.getMaDM() == existing.getMaDM()) {
                cboCat.setSelectedItem(c);
            }
        }
        if (existing != null) cboType.setSelectedItem(existing.getLoaiNoiDung());

        JTextArea txtBody = new JTextArea(existing == null ? "" : existing.getNoiDung(), 7, 30);
        txtBody.setLineWrap(true);
        txtBody.setWrapStyleWord(true);

        JTextField txtImage = new JTextField(existing == null ? "" : existing.getDuongDanAnh());
        JTextField txtFile = new JTextField(existing == null ? "" : existing.getTenTepDinhKem());
        JButton btnBrowseFile = UIStyle.createSecondaryButton("Chọn tệp...");
        btnBrowseFile.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                txtFile.setText(f.getName());
            }
        });

        int r = 0;
        gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0.25; form.add(new JLabel("Tiêu đề *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.75; form.add(txtTitle, gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0.25; form.add(new JLabel("Mô tả ngắn:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.75; form.add(txtShort, gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0.25; form.add(new JLabel("Loại / Danh mục:"), gbc);
        JPanel typeCat = new JPanel(new GridLayout(1, 2, 8, 0));
        typeCat.add(cboType);
        typeCat.add(cboCat);
        gbc.gridx = 1; gbc.weightx = 0.75; form.add(typeCat, gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0.25; form.add(new JLabel("Nội dung *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.75; form.add(new JScrollPane(txtBody), gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0.25; form.add(new JLabel("Ảnh minh họa:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.75; form.add(txtImage, gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; gbc.weightx = 0.25; form.add(new JLabel("Tệp đính kèm:"), gbc);
        JPanel fileRow = new JPanel(new BorderLayout(6, 0));
        fileRow.add(txtFile, BorderLayout.CENTER);
        fileRow.add(btnBrowseFile, BorderLayout.EAST);
        gbc.gridx = 1; gbc.weightx = 0.75; form.add(fileRow, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = UIStyle.createPrimaryButton(existing == null ? "Đăng bài" : "Lưu thay đổi");
        JButton btnCancel = UIStyle.createSecondaryButton("Hủy");
        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            try {
                if (existing == null) {
                    service.createPost(txtTitle.getText(), txtShort.getText(), txtBody.getText(),
                            (String) cboType.getSelectedItem(), (Category) cboCat.getSelectedItem(),
                            txtImage.getText(), txtFile.getText());
                    JOptionPane.showMessageDialog(dialog,
                            "Đăng bài thành công! Bài viết của sinh viên sẽ ở trạng thái Chờ duyệt.");
                } else {
                    service.updatePost(existing, txtTitle.getText(), txtShort.getText(), txtBody.getText(),
                            (String) cboType.getSelectedItem(), (Category) cboCat.getSelectedItem(),
                            txtImage.getText(), txtFile.getText());
                }
                refreshData();
                onDataChanged.run();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            }
        });
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);

        dialog.setLayout(new BorderLayout());
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}