package com.edushare.ui;

import com.edushare.model.Comment;
import com.edushare.model.Post;
import com.edushare.service.EduShareService;
import com.edushare.util.SessionContext;
import com.edushare.util.UIStyle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PostDetailDialog extends JDialog {
    private final EduShareService service = EduShareService.getInstance();
    private final Post post;
    private final Runnable onChanged;

    private JButton btnLike;
    private JTextArea txtComments;
    private JTextField txtNewComment;

    public PostDetailDialog(Window owner, Post post, Runnable onChanged) {
        super(owner, "Chi tiết bài viết — EduShare", ModalityType.APPLICATION_MODAL);
        this.post = post;
        this.onChanged = onChanged;
        setSize(760, 620);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setBackground(Color.WHITE);
        JLabel lblTitle = new JLabel("<html><h2>" + post.getTieuDe() + "</h2></html>");
        lblTitle.setForeground(UIStyle.NAVY_DARK);

        JLabel lblMeta = new JLabel("Tác giả: " + post.getTenTacGia()
                + "  |  Danh mục: " + post.getTenDM()
                + "  |  Loại: " + post.getLoaiNoiDung()
                + "  |  Ngày đăng: " + post.getNgayTao());
        lblMeta.setForeground(UIStyle.TEXT_MUTED);
        header.add(lblTitle, BorderLayout.NORTH);
        header.add(lblMeta, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        // Nội dung + Tệp đính kèm
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(Color.WHITE);

        JTextArea txtContent = new JTextArea(post.getNoiDung());
        txtContent.setFont(UIStyle.FONT_REGULAR);
        txtContent.setLineWrap(true);
        txtContent.setWrapStyleWord(true);
        txtContent.setEditable(false);
        txtContent.setBorder(new EmptyBorder(10, 10, 10, 10));
        center.add(new JScrollPane(txtContent), BorderLayout.CENTER);

        JPanel attachBar = new JPanel(new BorderLayout(10, 0));
        attachBar.setBackground(new Color(241, 245, 249));
        attachBar.setBorder(new EmptyBorder(8, 12, 8, 12));
        String fileText = (post.getTenTepDinhKem() == null || post.getTenTepDinhKem().isEmpty())
                ? "Không có tệp đính kèm"
                : "Tệp đính kèm: " + post.getTenTepDinhKem();
        JLabel lblFile = new JLabel(fileText);
        lblFile.setFont(UIStyle.FONT_BOLD);

        btnLike = UIStyle.createPrimaryButton("");
        updateLikeButton();
        btnLike.addActionListener(e -> {
            try {
                service.toggleLike(post);
                updateLikeButton();
                if (onChanged != null) onChanged.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        });

        attachBar.add(lblFile, BorderLayout.WEST);
        attachBar.add(btnLike, BorderLayout.EAST);
        center.add(attachBar, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);

        // Khu vực Bình luận
        JPanel commentPanel = new JPanel(new BorderLayout(8, 8));
        commentPanel.setBackground(Color.WHITE);
        commentPanel.setPreferredSize(new Dimension(0, 190));

        JLabel lblCmt = new JLabel("Bình luận cộng đồng:");
        lblCmt.setFont(UIStyle.FONT_BOLD);
        commentPanel.add(lblCmt, BorderLayout.NORTH);

        txtComments = new JTextArea();
        txtComments.setEditable(false);
        txtComments.setLineWrap(true);
        txtComments.setWrapStyleWord(true);
        txtComments.setFont(UIStyle.FONT_REGULAR);
        commentPanel.add(new JScrollPane(txtComments), BorderLayout.CENTER);

        JPanel addCmtBar = new JPanel(new BorderLayout(8, 0));
        addCmtBar.setBackground(Color.WHITE);
        txtNewComment = new JTextField();
        txtNewComment.setEnabled(!SessionContext.isGuest());
        if (SessionContext.isGuest()) {
            txtNewComment.setText("Đăng nhập để tham gia bình luận...");
        }
        JButton btnSend = UIStyle.createNavyButton("Gửi bình luận");
        btnSend.setEnabled(!SessionContext.isGuest());
        btnSend.addActionListener(e -> handleAddComment());
        addCmtBar.add(txtNewComment, BorderLayout.CENTER);
        addCmtBar.add(btnSend, BorderLayout.EAST);
        commentPanel.add(addCmtBar, BorderLayout.SOUTH);

        root.add(commentPanel, BorderLayout.SOUTH);
        setContentPane(root);
        loadComments();
    }

    private void updateLikeButton() {
        boolean liked = service.hasUserLiked(post.getMaBV());
        btnLike.setText((liked ? "Đã thích (" : "Thích (") + post.getLuotThich() + ")");
        btnLike.setBackground(liked ? UIStyle.SUCCESS : UIStyle.ACCENT_BLUE);
    }

    private void loadComments() {
        List<Comment> list = service.getCommentsByPost(post.getMaBV());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        if (list.isEmpty()) {
            sb.append("Chưa có bình luận nào. Hãy là người đầu tiên đóng góp ý kiến!");
        } else {
            for (Comment c : list) {
                sb.append(c.getTenNguoiBinhLuan())
                        .append(" (").append(c.getNgayBinhLuan().format(fmt)).append("):\n  ")
                        .append(c.getNoiDung()).append("\n\n");
            }
        }
        txtComments.setText(sb.toString());
    }

    private void handleAddComment() {
        try {
            service.addComment(post.getMaBV(), txtNewComment.getText());
            txtNewComment.setText("");
            loadComments();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }
}