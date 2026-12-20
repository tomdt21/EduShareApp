package com.edushare.dao;

import com.edushare.model.User;
import java.sql.*;

public class UserJdbcDAO {
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT u.MaND, u.HoTen, u.Email, u.MatKhauHash, u.SoDienThoai, "
                + "u.GioiTinh, u.Tuoi, u.TruongHoc, u.ChuyenNganh, r.TenVaiTro, u.TrangThai, u.NgayTao "
                + "FROM NGUOIDUNG u JOIN VAITRO r ON u.MaVaiTro = r.MaVaiTro "
                + "WHERE u.Email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("MaND"),
                            rs.getString("HoTen"),
                            rs.getString("Email"),
                            rs.getString("MatKhauHash"),
                            rs.getString("SoDienThoai"),
                            rs.getString("GioiTinh"),
                            rs.getInt("Tuoi"),
                            rs.getString("TruongHoc"),
                            rs.getString("ChuyenNganh"),
                            rs.getString("TenVaiTro"),
                            rs.getBoolean("TrangThai"),
                            rs.getDate("NgayTao").toLocalDate()
                    );
                }
            }
        }
        return null;
    }
}