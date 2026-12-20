package com.edushare.dao;

import com.edushare.model.*;
import com.edushare.util.PasswordUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class DataStore {
    private static final DataStore INSTANCE = new DataStore();

    private final List<User> users = new ArrayList<>();
    private final List<Category> categories = new ArrayList<>();
    private final List<Post> posts = new ArrayList<>();
    private final List<Comment> comments = new ArrayList<>();
    private final Set<String> likedPairs = new HashSet<>(); // "userId:postId"

    private int nextUserId = 1;
    private int nextCategoryId = 1;
    private int nextPostId = 1;
    private int nextCommentId = 1;

    private DataStore() {
        seedData();
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    private void seedData() {
        // Tài khoản mẫu để kiểm thử đầy đủ phân quyền & trạng thái khóa
        users.add(new User(nextUserId++, "Quản trị viên EduShare", "admin@edushare.edu.vn",
                PasswordUtil.hashPassword("Admin@123".toCharArray()), "0901234567",
                "Nam", 25, "ĐH Công nghiệp Hà Nội", "Hệ thống thông tin",
                "ADMIN", true, LocalDate.of(2026, 1, 10)));

        users.add(new User(nextUserId++, "Nguyễn Minh Thiên", "sv.nguyen@edushare.edu.vn",
                PasswordUtil.hashPassword("123456".toCharArray()), "0987654321",
                "Nam", 20, "ĐH Công nghiệp Hà Nội", "Kỹ thuật phần mềm",
                "STUDENT", true, LocalDate.of(2026, 2, 15)));

        users.add(new User(nextUserId++, "Trần Thu Phương", "sv.phuong@edushare.edu.vn",
                PasswordUtil.hashPassword("123456".toCharArray()), "0912345678",
                "Nữ", 20, "ĐH Công nghiệp Hà Nội", "Khoa học máy tính",
                "STUDENT", true, LocalDate.of(2026, 3, 2)));

        users.add(new User(nextUserId++, "Tài khoản Vi Phạm", "sv.khoa@edushare.edu.vn",
                PasswordUtil.hashPassword("123456".toCharArray()), "0900000000",
                "Nam", 21, "ĐH Bách Khoa", "CNTT",
                "STUDENT", false, LocalDate.of(2026, 3, 20)));

        // Danh mục mẫu
        categories.add(new Category(nextCategoryId++, "Công nghệ thông tin", 1, true));
        categories.add(new Category(nextCategoryId++, "Kinh tế & Quản trị", 2, true));
        categories.add(new Category(nextCategoryId++, "Kỹ năng mềm", 3, true));
        categories.add(new Category(nextCategoryId++, "Toán & Khoa học cơ bản", 4, true));
        categories.add(new Category(nextCategoryId++, "Ngoại ngữ", 5, true));

        // Bài viết mẫu (4 đã đăng, 1 chờ duyệt)
        posts.add(new Post(nextPostId++,
                "Tổng hợp đề thi & bài giải Phân tích thiết kế phần mềm (IT6055)",
                "Bộ tài liệu ôn tập UML 2.5, sơ đồ Use Case, biểu đồ lớp và kiến trúc 3 tầng.",
                "Tài liệu bao gồm 10 đề thi giữa kỳ và cuối kỳ có lời giải chi tiết bằng Visual Paradigm.\n\n"
                        + "1. Cách phân biệt quan hệ <<include>> và <<extend>> trong Use Case.\n"
                        + "2. Chuẩn hóa ERD mức logic sang mức vật lý trên SQL Server.\n"
                        + "3. Mẫu thiết kế kiến trúc 3-Tier tách biệt UI - Service - DAO.",
                "Học thuật", 1, "Công nghệ thông tin", 2, "Nguyễn Minh Thiên",
                "uml_banner.png", "DeThi_IT6055_Full.pdf", "Đã đăng",
                LocalDate.of(2026, 12, 10), 28));

        posts.add(new Post(nextPostId++,
                "Phương pháp quản lý thời gian Pomodoro cho sinh viên mùa thi",
                "Cách chia lịch ôn thi hiệu quả, tránh học dồn và giữ tập trung cao độ.",
                "Kỹ thuật Pomodoro chia thời gian làm việc thành các phiên 25 phút tập trung tuyệt đối "
                        + "và 5 phút nghỉ ngắn. Sau 4 phiên nghỉ dài 15-20 phút.\n\n"
                        + "Mẹo áp dụng: Tắt thông báo điện thoại, liệt kê 3 đầu việc quan trọng nhất trước khi bắt đầu.",
                "Kỹ năng mềm", 3, "Kỹ năng mềm", 3, "Trần Thu Phương",
                "pomodoro.png", "Checklist_OnThi_Pomodoro.docx", "Đã đăng",
                LocalDate.of(2026, 12, 14), 41));

        posts.add(new Post(nextPostId++,
                "Lập trình Java Swing kết nối SQL Server qua JDBC chuẩn 3 lớp",
                "Hướng dẫn sử dụng PreparedStatement, SwingWorker và xử lý ngoại lệ an toàn.",
                "Khi xây dựng ứng dụng Desktop bằng Java Swing, cần tuân thủ 3 nguyên tắc:\n"
                        + "- Không chạy truy vấn SQL trực tiếp trên Event Dispatch Thread (EDT).\n"
                        + "- Luôn dùng PreparedStatement để phòng chống SQL Injection.\n"
                        + "- Băm mật khẩu bằng thuật toán một chiều có muối trước khi lưu trữ.",
                "Học thuật", 1, "Công nghệ thông tin", 2, "Nguyễn Minh Thiên",
                "java_jdbc.png", "Java_JDBC_3Tier_Guide.pdf", "Đã đăng",
                LocalDate.of(2026, 12, 17), 35));

        posts.add(new Post(nextPostId++,
                "Kỹ năng làm việc nhóm & phân chia công việc đồ án bằng GitHub",
                "Quy trình tạo nhánh (branch), Pull Request và tránh xung đột mã nguồn.",
                "Để nhóm 5 người làm đồ án không bị giẫm chân lên nhau:\n"
                        + "1. Thống nhất chuẩn đặt tên biến và cấu trúc thư mục ngay tuần đầu.\n"
                        + "2. Mỗi thành viên làm trên một nhánh riêng (feature/login, feature/search...).\n"
                        + "3. Kiểm tra code chéo trước khi gộp vào nhánh main.",
                "Kỹ năng mềm", 3, "Kỹ năng mềm", 3, "Trần Thu Phương",
                "teamwork.png", "Git_Workflow_SinhVien.pdf", "Đã đăng",
                LocalDate.of(2026, 12, 18), 19));

        posts.add(new Post(nextPostId++,
                "Tài liệu ôn tập Kinh tế vi mô chương 1 đến chương 5 (Chờ duyệt)",
                "Tóm tắt công thức cung - cầu, độ co giãn và bài tập trắc nghiệm có đáp án.",
                "Bài viết tổng hợp các dạng bài tính điểm cân bằng thị trường và thặng dư tiêu dùng "
                        + "thường xuất hiện trong đề thi cuối kỳ.",
                "Học thuật", 2, "Kinh tế & Quản trị", 2, "Nguyễn Minh Thiên",
                "micro_econ.png", "KinhTeViMo_OnTap.pdf", "Chờ duyệt",
                LocalDate.of(2026, 12, 19), 0));

        comments.add(new Comment(nextCommentId++, 1, 3, "Trần Thu Phương",
                "Tài liệu rất rõ ràng, phần phân biệt include/extend dễ hiểu quá!",
                LocalDateTime.of(2026, 12, 15, 19, 30)));
        comments.add(new Comment(nextCommentId++, 3, 3, "Trần Thu Phương",
                "Cảm ơn bạn đã chia sẻ mẫu PreparedStatement, áp dụng vào đồ án chạy mượt ngay.",
                LocalDateTime.of(2026, 12, 18, 9, 15)));
    }

    public List<User> getUsers() { return users; }
    public List<Category> getCategories() { return categories; }
    public List<Post> getPosts() { return posts; }
    public List<Comment> getComments() { return comments; }
    public Set<String> getLikedPairs() { return likedPairs; }

    public int nextUserId() { return nextUserId++; }
    public int nextCategoryId() { return nextCategoryId++; }
    public int nextPostId() { return nextPostId++; }
    public int nextCommentId() { return nextCommentId++; }
}