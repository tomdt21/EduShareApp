package com.edushare.model;

import java.time.LocalDateTime;

public class Comment {
    private int maBL;
    private int maBV;
    private int maND;
    private String tenNguoiBinhLuan;
    private String noiDung;
    private LocalDateTime ngayBinhLuan;

    public Comment(int maBL, int maBV, int maND, String tenNguoiBinhLuan,
                   String noiDung, LocalDateTime ngayBinhLuan) {
        this.maBL = maBL;
        this.maBV = maBV;
        this.maND = maND;
        this.tenNguoiBinhLuan = tenNguoiBinhLuan;
        this.noiDung = noiDung;
        this.ngayBinhLuan = ngayBinhLuan;
    }

    public int getMaBL() { return maBL; }
    public int getMaBV() { return maBV; }
    public int getMaND() { return maND; }
    public String getTenNguoiBinhLuan() { return tenNguoiBinhLuan; }
    public String getNoiDung() { return noiDung; }
    public LocalDateTime getNgayBinhLuan() { return ngayBinhLuan; }
}