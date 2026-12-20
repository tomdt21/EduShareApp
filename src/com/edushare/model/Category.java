package com.edushare.model;

public class Category {
    private int maDM;
    private String tenDM;
    private int thuTuHienThi;
    private boolean hienThi;

    public Category(int maDM, String tenDM, int thuTuHienThi, boolean hienThi) {
        this.maDM = maDM;
        this.tenDM = tenDM;
        this.thuTuHienThi = thuTuHienThi;
        this.hienThi = hienThi;
    }

    public int getMaDM() { return maDM; }
    public String getTenDM() { return tenDM; }
    public void setTenDM(String tenDM) { this.tenDM = tenDM; }
    public int getThuTuHienThi() { return thuTuHienThi; }
    public void setThuTuHienThi(int thuTuHienThi) { this.thuTuHienThi = thuTuHienThi; }
    public boolean isHienThi() { return hienThi; }
    public void setHienThi(boolean hienThi) { this.hienThi = hienThi; }

    @Override
    public String toString() {
        return tenDM;
    }
}