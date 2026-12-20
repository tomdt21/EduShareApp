package com.edushare.model;

import java.time.LocalDate;

public class Post {
    private int maBV;
    private String tieuDe;
    private String moTaNgan;
    private String noiDung;
    private String loaiNoiDung; // "Học thuật" hoặc "Kỹ năng mềm"
    private int maDM;
    private String tenDM;
    private int maTacGia;
    private String tenTacGia;
    private String duongDanAnh;
    private String tenTepDinhKem;
    private String trangThai; // "Chờ duyệt" hoặc "Đã đăng"
    private LocalDate ngayTao;
    private int luotThich;

    public Post(int maBV, String tieuDe, String moTaNgan, String noiDung, String loaiNoiDung,
                int maDM, String tenDM, int maTacGia, String tenTacGia,
                String duongDanAnh, String tenTepDinhKem, String trangThai,
                LocalDate ngayTao, int luotThich) {
        this.maBV = maBV;
        this.tieuDe = tieuDe;
        this.moTaNgan = moTaNgan;
        this.noiDung = noiDung;
        this.loaiNoiDung = loaiNoiDung;
        this.maDM = maDM;
        this.tenDM = tenDM;
        this.maTacGia = maTacGia;
        this.tenTacGia = tenTacGia;
        this.duongDanAnh = duongDanAnh;
        this.tenTepDinhKem = tenTepDinhKem;
        this.trangThai = trangThai;
        this.ngayTao = ngayTao;
        this.luotThich = luotThich;
    }

    public int getMaBV() { return maBV; }
    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }
    public String getMoTaNgan() { return moTaNgan; }
    public void setMoTaNgan(String moTaNgan) { this.moTaNgan = moTaNgan; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
    public String getLoaiNoiDung() { return loaiNoiDung; }
    public void setLoaiNoiDung(String loaiNoiDung) { this.loaiNoiDung = loaiNoiDung; }
    public int getMaDM() { return maDM; }
    public void setMaDM(int maDM) { this.maDM = maDM; }
    public String getTenDM() { return tenDM; }
    public void setTenDM(String tenDM) { this.tenDM = tenDM; }
    public int getMaTacGia() { return maTacGia; }
    public String getTenTacGia() { return tenTacGia; }
    public String getDuongDanAnh() { return duongDanAnh; }
    public void setDuongDanAnh(String duongDanAnh) { this.duongDanAnh = duongDanAnh; }
    public String getTenTepDinhKem() { return tenTepDinhKem; }
    public void setTenTepDinhKem(String tenTepDinhKem) { this.tenTepDinhKem = tenTepDinhKem; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public LocalDate getNgayTao() { return ngayTao; }
    public int getLuotThich() { return luotThich; }
    public void setLuotThich(int luotThich) { this.luotThich = luotThich; }
}