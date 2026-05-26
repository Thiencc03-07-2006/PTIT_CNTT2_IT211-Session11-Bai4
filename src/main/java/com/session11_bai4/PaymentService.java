package com.session11_bai4;

public class PaymentService {

    public String xuLyThanhToan(double soTien, String phuongThuc) {
        if (soTien <= 0) {
            return "THAT_BAI: So tien khong hop le";
        }

        if (phuongThuc == null || phuongThuc.isEmpty()) {
            return "THAT_BAI: Phuong thuc thanh toan trong";
        }

        if (phuongThuc.equals("TIEN_MAT")) {
            return "THANH_CONG: Da thanh toan bang tien mat " + soTien;
        } else if (phuongThuc.equals("THE_NGAN_HANG")) {
            return "THANH_CONG: Da thanh toan bang the ngan hang " + soTien;
        } else if (phuongThuc.equals("VAN_CHUYEN_KHI_NHAN")) {
            return "THANH_CONG: Giao hang va thu tien " + soTien;
        } else {
            return "THAT_BAI: Phuong thuc thanh toan khong ho tro";
        }
    }

    public boolean kiemTraGioiHan(double soTien, String loaiTaiKhoan) {
        if (loaiTaiKhoan.equals("STANDARD")) {
            if (soTien > 10000000) {
                return false;
            }
            return true;
        } else if (loaiTaiKhoan.equals("PREMIUM")) {
            if (soTien > 100000000) {
                return false;
            }
            return true;
        } else {
            return false;
        }
    }
}
