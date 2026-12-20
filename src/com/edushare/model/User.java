package com.edushare.model;

import java.time.LocalDate;

public class User {
    private int maND;
    private String hoTen;
    private String email;
    private String matKhauHash;
    private String soDienThoai;
    private String gioiTinh;
    private int tuoi;
    private String truongHoc;
    private String chuyenNganh;
    private String vaiTro; // "ADMIN" hoặc "STUDENT"
    private boolean dangHoatDong;
    private LocalDate ngayTao;

    public User(int maND, String hoTen, String email, String matKhauHash, String soDienThoai,
                String gioiTinh, int tuoi, String truongHoc, String chuyenNganh,
                String vaiTro, boolean dangHoatDong, LocalDate ngayTao) {
        this.maND = maND;
        this.hoTen = hoTen;
        this.email = email;
        this.matKhauHash = matKhauHash;
        this.soDienThoai = soDienThoai;
        this.gioiTinh = gioiTinh;
        this.tuoi = tuoi;
        this.truongHoc = truongHoc;
        this.chuyenNganh = chuyenNganh;
        this.vaiTro = vaiTro;
        this.dangHoatDong = dangHoatDong;
        this.ngayTao = ngayTao;
    }

    public int getMaND() { return maND; }
    public String getHoTen() { return hoTen; }
    public String getEmail() { return email; }
    public String getMatKhauHash() { return matKhauHash; }
    public String getSoDienThoai() { return soDienThoai; }
    public String getGioiTinh() { return gioiTinh; }
    public int getTuoi() { return tuoi; }
    public String getTruongHoc() { return truongHoc; }
    public String getChuyenNganh() { return chuyenNganh; }
    public String getVaiTro() { return vaiTro; }
    public boolean isDangHoatDong() { return dangHoatDong; }
    public void setDangHoatDong(boolean dangHoatDong) { this.dangHoatDong = dangHoatDong; }
    public LocalDate getNgayTao() { return ngayTao; }
}