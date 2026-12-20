package com.edushare.service;

import com.edushare.dao.DataStore;
import com.edushare.model.*;
import com.edushare.util.PasswordUtil;
import com.edushare.util.SessionContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class EduShareService {
    private static final EduShareService INSTANCE = new EduShareService();
    private final DataStore store = DataStore.getInstance();

    private int consecutiveFailedAttempts = 0;
    private long lockUntilMillis = 0;
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_DURATION_MS = 5 * 60 * 1000L; // 5 phút

    private EduShareService() {}

    public static EduShareService getInstance() {
        return INSTANCE;
    }

    // ==================== 1. XÁC THỰC & ĐĂNG KÝ ====================
    public User login(String rawEmail, char[] password) throws Exception {
        long now = System.currentTimeMillis();
        if (now < lockUntilMillis) {
            long remainSec = (lockUntilMillis - now) / 1000 + 1;
            throw new Exception("Bạn đã nhập sai quá 5 lần. Vui lòng thử lại sau " + remainSec + " giây.");
        }

        String email = rawEmail == null ? "" : rawEmail.trim();
        if (email.isEmpty() || password == null || password.length == 0) {
            throw new Exception("Vui lòng nhập đầy đủ Email và Mật khẩu.");
        }
        if (email.length() > 150 || password.length > 128) {
            throw new Exception("Độ dài Email hoặc Mật khẩu vượt quá giới hạn cho phép.");
        }
        if (!PasswordUtil.isValidEmail(email)) {
            throw new Exception("Định dạng Email không hợp lệ.");
        }

        User found = store.getUsers().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);

        if (found == null || !PasswordUtil.verifyPassword(password, found.getMatKhauHash())) {
            consecutiveFailedAttempts++;
            if (consecutiveFailedAttempts >= MAX_FAILED_ATTEMPTS) {
                lockUntilMillis = System.currentTimeMillis() + LOCK_DURATION_MS;
                consecutiveFailedAttempts = 0;
                throw new Exception("Nhập sai quá 5 lần liên tiếp. Chức năng đăng nhập bị tạm khóa 5 phút.");
            }
            // Quy tắc BR-01: Thông báo thống nhất chống dò tài khoản
            throw new Exception("Email hoặc mật khẩu không chính xác.");
        }

        // Quy tắc BR-02: Chặn tài khoản bị khóa
        if (!found.isDangHoatDong()) {
            throw new Exception("Tài khoản của bạn đã bị khóa. Vui lòng liên hệ Quản trị viên.");
        }

        consecutiveFailedAttempts = 0;
        SessionContext.setCurrentUser(found);
        return found;
    }

    public User register(String hoTen, String soDienThoai, String email, char[] password,
                         String gioiTinh, int tuoi, String truongHoc, String chuyenNganh) throws Exception {
        hoTen = hoTen == null ? "" : hoTen.trim();
        email = email == null ? "" : email.trim();
        soDienThoai = soDienThoai == null ? "" : soDienThoai.trim();
        truongHoc = truongHoc == null ? "" : truongHoc.trim();
        chuyenNganh = chuyenNganh == null ? "" : chuyenNganh.trim();

        if (hoTen.isEmpty() || email.isEmpty() || password == null || password.length < 6
                || soDienThoai.isEmpty() || truongHoc.isEmpty() || chuyenNganh.isEmpty()) {
            throw new Exception("Vui lòng điền đầy đủ thông tin (mật khẩu tối thiểu 6 ký tự).");
        }
        if (!PasswordUtil.isValidEmail(email)) {
            throw new Exception("Email không đúng định dạng.");
        }
        if (tuoi < 15 || tuoi > 100) {
            throw new Exception("Tuổi phải nằm trong khoảng từ 15 đến 100.");
        }
        String finalEmail = email;
        boolean exists = store.getUsers().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(finalEmail));
        if (exists) {
            throw new Exception("Email này đã được đăng ký trong hệ thống.");
        }

        User newUser = new User(
                store.nextUserId(), hoTen, email, PasswordUtil.hashPassword(password),
                soDienThoai, gioiTinh, tuoi, truongHoc, chuyenNganh,
                "STUDENT", true, LocalDate.now()
        );
        store.getUsers().add(newUser);
        return newUser;
    }

    // ==================== 2. KHAI THÁC & TÌM KIẾM BÀI VIẾT ====================
    public List<Post> getPublishedPosts() {
        return store.getPosts().stream()
                .filter(p -> "Đã đăng".equals(p.getTrangThai()))
                .sorted(Comparator.comparing(Post::getNgayTao).reversed())
                .collect(Collectors.toList());
    }

    public List<Post> searchPublishedPosts(String keyword, String contentType,
                                           Integer categoryId, String sortBy) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Post> result = store.getPosts().stream()
                .filter(p -> "Đã đăng".equals(p.getTrangThai()))
                .filter(p -> kw.isEmpty()
                        || p.getTieuDe().toLowerCase().contains(kw)
                        || p.getMoTaNgan().toLowerCase().contains(kw)
                        || p.getNoiDung().toLowerCase().contains(kw)
                        || p.getTenDM().toLowerCase().contains(kw))
                .filter(p -> contentType == null || "Tất cả".equals(contentType)
                        || p.getLoaiNoiDung().equalsIgnoreCase(contentType))
                .filter(p -> categoryId == null || categoryId == 0 || p.getMaDM() == categoryId)
                .collect(Collectors.toList());

        if ("Nhiều lượt thích nhất".equals(sortBy)) {
            result.sort(Comparator.comparingInt(Post::getLuotThich).reversed());
        } else if ("Tiêu đề A-Z".equals(sortBy)) {
            result.sort(Comparator.comparing(Post::getTieuDe, String.CASE_INSENSITIVE_ORDER));
        } else {
            result.sort(Comparator.comparing(Post::getNgayTao).reversed());
        }
        return result;
    }

    // ==================== 3. BÀI VIẾT CÁ NHÂN & TƯƠNG TÁC ====================
    public List<Post> getPostsByAuthor(int userId) {
        return store.getPosts().stream()
                .filter(p -> p.getMaTacGia() == userId)
                .sorted(Comparator.comparing(Post::getNgayTao).reversed())
                .collect(Collectors.toList());
    }

    public Post createPost(String tieuDe, String moTaNgan, String noiDung, String loaiNoiDung,
                           Category category, String duongDanAnh, String tenTepDinhKem) throws Exception {
        User current = SessionContext.getCurrentUser();
        if (current == null) throw new Exception("Vui lòng đăng nhập để đăng bài.");
        if (tieuDe == null || tieuDe.trim().length() < 5) {
            throw new Exception("Tiêu đề bài viết phải có ít nhất 5 ký tự.");
        }
        if (noiDung == null || noiDung.trim().isEmpty()) {
            throw new Exception("Nội dung bài viết không được để trống.");
        }
        if (category == null) {
            throw new Exception("Vui lòng chọn danh mục.");
        }
        // Admin đăng được duyệt ngay; Sinh viên đăng ở trạng thái Chờ duyệt
        String status = SessionContext.isAdmin() ? "Đã đăng" : "Chờ duyệt";
        Post post = new Post(
                store.nextPostId(), tieuDe.trim(),
                moTaNgan == null ? "" : moTaNgan.trim(),
                noiDung.trim(), loaiNoiDung,
                category.getMaDM(), category.getTenDM(),
                current.getMaND(), current.getHoTen(),
                duongDanAnh == null ? "" : duongDanAnh.trim(),
                tenTepDinhKem == null ? "" : tenTepDinhKem.trim(),
                status, LocalDate.now(), 0
        );
        store.getPosts().add(post);
        return post;
    }

    public void updatePost(Post post, String tieuDe, String moTaNgan, String noiDung,
                           String loaiNoiDung, Category category, String anh, String tep) throws Exception {
        if (tieuDe == null || tieuDe.trim().length() < 5) {
            throw new Exception("Tiêu đề bài viết phải có ít nhất 5 ký tự.");
        }
        if (noiDung == null || noiDung.trim().isEmpty()) {
            throw new Exception("Nội dung bài viết không được để trống.");
        }
        post.setTieuDe(tieuDe.trim());
        post.setMoTaNgan(moTaNgan == null ? "" : moTaNgan.trim());
        post.setNoiDung(noiDung.trim());
        post.setLoaiNoiDung(loaiNoiDung);
        post.setMaDM(category.getMaDM());
        post.setTenDM(category.getTenDM());
        post.setDuongDanAnh(anh == null ? "" : anh.trim());
        post.setTenTepDinhKem(tep == null ? "" : tep.trim());
    }

    public void deletePost(int postId) {
        store.getPosts().removeIf(p -> p.getMaBV() == postId);
        store.getComments().removeIf(c -> c.getMaBV() == postId);
    }

    public List<Comment> getCommentsByPost(int postId) {
        return store.getComments().stream()
                .filter(c -> c.getMaBV() == postId)
                .sorted(Comparator.comparing(Comment::getNgayBinhLuan))
                .collect(Collectors.toList());
    }

    public Comment addComment(int postId, String content) throws Exception {
        User current = SessionContext.getCurrentUser();
        if (current == null) throw new Exception("Vui lòng đăng nhập để bình luận.");
        if (content == null || content.trim().isEmpty()) {
            throw new Exception("Nội dung bình luận không được rỗng.");
        }
        Comment c = new Comment(store.nextCommentId(), postId, current.getMaND(),
                current.getHoTen(), content.trim(), LocalDateTime.now());
        store.getComments().add(c);
        return c;
    }

    public boolean toggleLike(Post post) throws Exception {
        User current = SessionContext.getCurrentUser();
        if (current == null) throw new Exception("Vui lòng đăng nhập để thích bài viết.");
        String key = current.getMaND() + ":" + post.getMaBV();
        if (store.getLikedPairs().contains(key)) {
            store.getLikedPairs().remove(key);
            post.setLuotThich(Math.max(0, post.getLuotThich() - 1));
            return false;
        } else {
            store.getLikedPairs().add(key);
            post.setLuotThich(post.getLuotThich() + 1);
            return true;
        }
    }

    public boolean hasUserLiked(int postId) {
        User current = SessionContext.getCurrentUser();
        if (current == null) return false;
        return store.getLikedPairs().contains(current.getMaND() + ":" + postId);
    }

    // ==================== 4. QUẢN TRỊ (ADMIN) ====================
    public List<User> searchUsers(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        return store.getUsers().stream()
                .filter(u -> kw.isEmpty()
                        || u.getHoTen().toLowerCase().contains(kw)
                        || u.getEmail().toLowerCase().contains(kw))
                .collect(Collectors.toList());
    }

    public void toggleUserStatus(User target) throws Exception {
        User current = SessionContext.getCurrentUser();
        if (current != null && current.getMaND() == target.getMaND()) {
            throw new Exception("Không thể tự khóa tài khoản Quản trị viên đang đăng nhập.");
        }
        target.setDangHoatDong(!target.isDangHoatDong());
    }

    public List<Category> getAllCategories() {
        return store.getCategories().stream()
                .sorted(Comparator.comparingInt(Category::getThuTuHienThi))
                .collect(Collectors.toList());
    }

    public List<Category> getVisibleCategories() {
        return store.getCategories().stream()
                .filter(Category::isHienThi)
                .sorted(Comparator.comparingInt(Category::getThuTuHienThi))
                .collect(Collectors.toList());
    }

    public Category addCategory(String tenDM, int thuTu, boolean hienThi) throws Exception {
        tenDM = tenDM == null ? "" : tenDM.trim();
        if (tenDM.isEmpty()) throw new Exception("Tên danh mục không được để trống.");
        String finalName = tenDM;
        if (store.getCategories().stream().anyMatch(c -> c.getTenDM().equalsIgnoreCase(finalName))) {
            throw new Exception("Tên danh mục đã tồn tại.");
        }
        Category cat = new Category(store.nextCategoryId(), tenDM, thuTu, hienThi);
        store.getCategories().add(cat);
        return cat;
    }

    public void updateCategory(Category cat, String tenDM, int thuTu, boolean hienThi) throws Exception {
        tenDM = tenDM == null ? "" : tenDM.trim();
        if (tenDM.isEmpty()) throw new Exception("Tên danh mục không được để trống.");
        cat.setTenDM(tenDM);
        cat.setThuTuHienThi(thuTu);
        cat.setHienThi(hienThi);
        for (Post p : store.getPosts()) {
            if (p.getMaDM() == cat.getMaDM()) {
                p.setTenDM(tenDM);
            }
        }
    }

    public void deleteCategory(int maDM) throws Exception {
        boolean inUse = store.getPosts().stream().anyMatch(p -> p.getMaDM() == maDM);
        if (inUse) {
            throw new Exception("Không thể xóa danh mục đang có bài viết sử dụng.");
        }
        store.getCategories().removeIf(c -> c.getMaDM() == maDM);
    }

    public List<Post> getAllPostsForAdmin() {
        return store.getPosts().stream()
                .sorted(Comparator.comparing(Post::getTrangThai).reversed()
                        .thenComparing(Comparator.comparing(Post::getNgayTao).reversed()))
                .collect(Collectors.toList());
    }

    public void approvePost(Post post) {
        post.setTrangThai("Đã đăng");
    }

    public Map<String, Long> getSystemStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("users", (long) store.getUsers().size());
        stats.put("publishedPosts", store.getPosts().stream().filter(p -> "Đã đăng".equals(p.getTrangThai())).count());
        stats.put("pendingPosts", store.getPosts().stream().filter(p -> "Chờ duyệt".equals(p.getTrangThai())).count());
        long totalLikes = store.getPosts().stream().mapToLong(Post::getLuotThich).sum();
        stats.put("interactions", totalLikes + store.getComments().size());
        return stats;
    }
}