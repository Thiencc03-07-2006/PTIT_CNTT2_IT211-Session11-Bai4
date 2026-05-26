package com.session11_bai4;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CoverageAnalysisTest {

    CoverageAnalysis coverageAnalysis = new CoverageAnalysis();

    @Test
    void testApDungGiamGia_CoGiamGia() {
        double result = coverageAnalysis.apDungGiamGia(100, true);
        assertEquals(90.0, result);
    }

    @Test
    void testApDungGiamGia_KhongGiamGia() {
        double result = coverageAnalysis.apDungGiamGia(100, false);
        assertEquals(100.0, result);
    }
}
