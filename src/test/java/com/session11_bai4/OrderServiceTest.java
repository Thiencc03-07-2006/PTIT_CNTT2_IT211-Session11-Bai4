package com.session11_bai4;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    OrderService orderService = new OrderService();

    @Test
    void testTinhTongTien_CoGiamGia() {
        double result = orderService.tinhTongTien(5, 100000, true);
        assertEquals(450000, result);
    }

    @Test
    void testXacDinhTrangThai_DuHang() {
        String result = orderService.xacDinhTrangThai(10, 5);
        assertEquals("DU_HANG", result);
    }
}
