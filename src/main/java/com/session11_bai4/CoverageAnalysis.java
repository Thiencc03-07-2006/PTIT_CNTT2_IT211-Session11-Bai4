package com.session11_bai4;

public class CoverageAnalysis {

    public double apDungGiamGia(double giaGoc, boolean coGiamGia) {
        if (coGiamGia) {
            return giaGoc * 0.9;
        } else {
            return giaGoc;
        }
    }
}
