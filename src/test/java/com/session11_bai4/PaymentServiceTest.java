package com.session11_bai4;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {

    PaymentService paymentService = new PaymentService();

    @Test
    void testXuLyThanhToan_TienMat() {
        String result = paymentService.xuLyThanhToan(500000, "TIEN_MAT");
        assertEquals("THANH_CONG: Da thanh toan bang tien mat 500000.0", result);
    }

    @Test
    void testXuLyThanhToan_TheNganHang() {
        String result = paymentService.xuLyThanhToan(1000000, "THE_NGAN_HANG");
        assertEquals("THANH_CONG: Da thanh toan bang the ngan hang 1000000.0", result);
    }

    @Test
    void testKiemTraGioiHan_Standard_HopLe() {
        boolean result = paymentService.kiemTraGioiHan(5000000, "STANDARD");
        assertTrue(result);
    }
}
