package com.edushare.ui;

import com.edushare.model.Post;
import com.edushare.service.EduShareService;
import com.edushare.util.UIStyle;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class HomePanel extends JPanel {
    private final EduShareService service = EduShareService.getInstance();
    private final Consumer<String> onQuickSearch;

    private final JTextField txtQuickSearch = new JTextField();
    private final JPanel cardsContainer = new JPanel();
    private final JPanel recentContainer = new JPanel();

    public HomePanel(Consumer<String> onQuickSearch) {
        this.onQuickSearch = onQuickSearch;
        setLayout(new BorderLayout(16, 16));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        add(createTopSearchBanner(), BorderLayout.NORTH);
        add(createCenterContent(), BorderLayout.CENTER);
        add(createRightRecentSidebar(), BorderLayout.EAST);

        refreshData();
    }

    private JPanel createTopSearchBanner() {
        JPanel banner = new JPanel(new BorderLayout(12, 0));
        banner.setBackground(Color.WHITE);
        banner.setBorder(new CompoundBorder(
                new LineBorder(UIStyle.BORDER_COLOR, 1, true),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel title = new JLabel("Khám phá bài viết nổi bật");
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(UIStyle.NAVY_DARK);

        JPanel searchBox = new JPanel(new BorderLayout(8, 0));
        searchBox.setOpaque(false);
        txtQuickSearch.setPreferredSize(new Dimension(320, 34));
        txtQuickSearch.setFont(UIStyle.FONT_REGULAR);
        JButton btnGo = UIStyle.createPrimaryButton("Tìm kiếm nhanh");
        btnGo.addActionListener(e -> onQuickSearch.accept(txtQuickSearch.getText()));
        txtQuickSearch.addActionListener(e -> onQuickSearch.accept(txtQuickSearch.getText()));

        searchBox.add(txtQuickSearch, BorderLayout.CENTER);
        searchBox.add(btnGo, BorderLayout.EAST);

        banner.add(title, BorderLayout.WEST);
        banner.add(searchBox, BorderLayout.EAST);
        return banner;
    }

    private JScrollPane createCenterContent() {
        cardsContainer.setLayout(new GridLayout(0, 2, 14, 14));
        cardsContainer.setBackground(UIStyle.BG_LIGHT);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIStyle.BG_LIGHT);
        wrapper.add(cardsContainer, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel createRightRecentSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 10));
        sidebar.setPreferredSize(new Dimension(290, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(new CompoundBorder(
                new LineBorder(UIStyle.BORDER_COLOR, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JLabel lblHeader = new JLabel("BÀI VIẾT MỚI");
        lblHeader.setFont(UIStyle.FONT_SUBTITLE);
        lblHeader.setForeground(UIStyle.NAVY_DARK);
        lblHeader.setBorder(new MatteBorder(0, 0, 2, 0, UIStyle.ACCENT_BLUE));
        sidebar.add(lblHeader, BorderLayout.NORTH);

        recentContainer.setLayout(new BoxLayout(recentContainer, BoxLayout.Y_AXIS));
        recentContainer.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(recentContainer);
        scroll.setBorder(null);
        sidebar.add(scroll, BorderLayout.CENTER);
        return sidebar;
    }

    public void refreshData() {
        cardsContainer.removeAll();
        recentContainer.removeAll();

        List<Post> posts = service.getPublishedPosts();
        for (Post p : posts) {
            cardsContainer.add(createPostCard(p));
            recentContainer.add(createRecentItem(p));
            recentContainer.add(Box.createVerticalStrut(10));
        }
        revalidate();
        repaint();
    }

    private JPanel createPostCard(Post p) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(UIStyle.BORDER_COLOR, 1, true),
                new EmptyBorder(14, 14, 14, 14)
        ));

        // Khung ảnh minh họa thẻ bài viết
        JLabel imgPlaceholder = new JLabel(
                "[" + p.getLoaiNoiDung() + "] " + p.getTenDM(), SwingConstants.CENTER);
        imgPlaceholder.setOpaque(true);
        imgPlaceholder.setBackground(new Color(224, 236, 255));
        imgPlaceholder.setForeground(UIStyle.NAVY_DARK);
        imgPlaceholder.setFont(UIStyle.FONT_BOLD);
        imgPlaceholder.setPreferredSize(new Dimension(0, 64));
        card.add(imgPlaceholder, BorderLayout.NORTH);

        // Tiêu đề & mô tả ngắn
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("<html><b>" + p.getTieuDe() + "</b></html>");
        lblTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblTitle.setForeground(UIStyle.TEXT_DARK);

        JLabel lblDesc = new JLabel("<html><p style='color:#475569'>" + p.getMoTaNgan() + "</p></html>");
        lblDesc.setFont(UIStyle.FONT_REGULAR);

        body.add(lblTitle);
        body.add(Box.createVerticalStrut(6));
        body.add(lblDesc);
        card.add(body, BorderLayout.CENTER);

        // Footer: Tác giả, lượt thích, nút Xem chi tiết
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        JLabel lblMeta = new JLabel(p.getTenTacGia() + " • " + p.getLuotThich() + " thích");
        lblMeta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMeta.setForeground(UIStyle.TEXT_MUTED);

        JButton btnView = UIStyle.createPrimaryButton("Xem chi tiết");
        btnView.addActionListener(e -> openDetail(p));

        footer.add(lblMeta, BorderLayout.WEST);
        footer.add(btnView, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createRecentItem(Post p) {
        JPanel item = new JPanel(new BorderLayout(0, 4));
        item.setBackground(new Color(248, 250, 252));
        item.setBorder(new CompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lblTitle = new JLabel("<html><b>" + p.getTieuDe() + "</b></html>");
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JLabel lblDate = new JLabel(p.getNgayTao() + " • " + p.getTenDM());
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDate.setForeground(UIStyle.TEXT_MUTED);

        item.add(lblTitle, BorderLayout.CENTER);
        item.add(lblDate, BorderLayout.SOUTH);
        item.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                openDetail(p);
            }
        });
        return item;
    }

    private void openDetail(Post post) {
        new PostDetailDialog(SwingUtilities.getWindowAncestor(this), post, this::refreshData)
                .setVisible(true);
    }
}
