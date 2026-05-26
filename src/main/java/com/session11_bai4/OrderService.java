package com.session11_bai4;

public class OrderService {

    public double tinhTongTien(int soLuong, double donGia, boolean coGiamGia) {
        if (soLuong <= 0) {
            throw new IllegalArgumentException("So luong phai lon hon 0");
        }

        if (donGia <= 0) {
            throw new IllegalArgumentException("Don gia phai lon hon 0");
        }

        double tongTien = soLuong * donGia;

        if (coGiamGia) {
            tongTien = tongTien * 0.9;
        }

        return tongTien;
    }

    public String xacDinhTrangThai(int soLuongTon, int soLuongDat) {
        if (soLuongTon >= soLuongDat) {
            return "DU_HANG";
        } else if (soLuongTon > 0) {
            return "THIEU_HANG";
        } else {
            return "HET_HANG";
        }
    }
}
