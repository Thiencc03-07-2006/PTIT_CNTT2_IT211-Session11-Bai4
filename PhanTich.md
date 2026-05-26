# Phần 1 – Phân Tích Logic: Tác Động Của Các Loại Độ Phủ Mã Nguồn

**Dự án:** Hệ thống Quản lý Đơn hàng  
**Nhóm:** QA Team – Rikkei Academy

---

## 1. Tại sao Line Coverage cao nhưng vẫn có nhiều bug?

Line Coverage (độ phủ dòng lệnh) chỉ đơn giản là đếm **số dòng code đã được thực thi ít nhất một lần** trong quá trình chạy test. Nó không quan tâm đến việc mỗi dòng đó có được kiểm tra theo đúng hướng logic hay không.

**Vấn đề cốt lõi:** Mỗi dòng code có thể chứa nhiều hướng thực thi khác nhau (nhánh đúng / nhánh sai), nhưng Line Coverage chỉ ghi nhận "dòng này đã chạy" mà không kiểm tra xem tất cả các hướng đó đã được test đầy đủ chưa.

**Ví dụ minh họa:**
```java
if (soLuong > 0) {
    tongTien = soLuong * donGia;  // Dòng này được tính vào Line Coverage
}
// Nhưng trường hợp soLuong <= 0 có thể gây ra lỗi mà test không phát hiện được
```

**Các tình huống bug lọt vào dù Line Coverage cao:**

| Tình huống | Lý do bị bỏ sót |
|---|---|
| Nhánh `if = false` chưa được test | Test chỉ truyền dữ liệu hợp lệ, không test giá trị rỗng / null / âm |
| Trường hợp biên (boundary) | `soLuong = 0`, `soLuong = MAX_INT` không được kiểm tra |
| Tổ hợp điều kiện | Có giảm giá + hết hàng + thanh toán thẻ cùng lúc chưa được test |
| Nhánh `catch` trong `try-catch` | Exception chưa bao giờ được kích hoạt trong test |
| Nhánh `else` cuối cùng trong `if-else-if` | Test chỉ kiểm tra các nhánh `if` đúng, bỏ qua nhánh `else` mặc định |

> **Kết luận:** 90% Line Coverage có nghĩa là 90% số dòng đã được chạy qua – **không có nghĩa là 90% logic nghiệp vụ đã được kiểm tra đúng đắn.**

---

## 2. Sự khác nhau giữa Line Coverage và Branch Coverage

### Line Coverage (Độ phủ dòng lệnh)

- **Định nghĩa:** Tỉ lệ số dòng code được thực thi trên tổng số dòng code.
- **Cách tính:** `(Số dòng được chạy) / (Tổng số dòng) × 100%`
- **Ưu điểm:** Dễ đo, dễ hiểu, phát hiện được code "chết" (dead code – code không bao giờ được gọi).
- **Nhược điểm:** Không phát hiện được lỗi logic ẩn bên trong các nhánh điều kiện.

**Ví dụ:** 10 dòng code, test gọi hàm 1 lần, 9 dòng được chạy → Line Coverage = 90%. Nhưng nhánh `else` với logic sai vẫn chưa được kiểm tra!

---

### Branch Coverage (Độ phủ nhánh)

- **Định nghĩa:** Tỉ lệ số nhánh điều kiện được thực thi trên tổng số nhánh.
- **Cách tính:** `(Số nhánh được kiểm tra) / (Tổng số nhánh) × 100%`
- **Nguyên tắc:** Mỗi câu lệnh `if` tạo ra **2 nhánh** (nhánh `true` và nhánh `false`). Mỗi `case` trong `switch` là một nhánh riêng biệt.
- **Ưu điểm:** Đảm bảo tất cả các con đường logic đều được kiểm tra.
- **Nhược điểm:** Khó đạt 100% hơn, cần nhiều test case hơn.

**Ví dụ:** Có 4 câu lệnh `if` → 8 nhánh, test kiểm tra được 5 nhánh → Branch Coverage = 62.5%.

---

### Bảng so sánh

| Tiêu chí | Line Coverage | Branch Coverage |
|---|---|---|
| Đối tượng đo | Dòng code | Nhánh điều kiện |
| Phát hiện dead code | Có | Có |
| Phát hiện lỗi logic | Không | Có |
| Dễ đạt được | Dễ (thường 70–80%) | Khó hơn (thường 50–70%) |
| Góc nhìn | Bao phủ vật lý | Bao phủ logic |

---

## 3. Tại sao Branch Coverage quan trọng hơn để tìm lỗi logic?

Branch Coverage buộc mỗi nhánh `if/else/switch` phải được kiểm tra theo **cả 2 hướng**: hướng đúng và hướng sai. Điều này đảm bảo:

- **Tất cả trường hợp hợp lệ VÀ trường hợp lỗi đều phải có test.**
- **Các trường hợp biên** (`0`, `null`, âm, rỗng) phải được kiểm tra rõ ràng.
- **Mọi tổ hợp điều kiện** (`A && B`, `A || B`) phải được phân tích kỹ.

**Áp dụng vào dự án "Hệ thống Quản lý Đơn hàng":**

- Bug logic thường xuất hiện ở các nhánh xử lý lỗi (`soLuong = 0`, `tiền âm`, `hàng hết`).
- Line Coverage cao vì test chỉ gọi hàm với dữ liệu "bình thường" – tất cả các dòng đều được chạy qua.
- Branch Coverage sẽ lộ ra điểm yếu vì những nhánh xử lý "trường hợp đặc biệt" chưa được kiểm tra.
- Kết quả: Bug lọt vào môi trường staging vì không có test cho các trường hợp biên.

> **Quy tắc 80/20 trong testing:** 80% bug thường nằm ở 20% code xử lý trường hợp đặc biệt (boundary, null, empty). Branch Coverage giúp tập trung vào đúng 20% code quan trọng đó.

---

## 4. Ví dụ mã nguồn minh họa

### Ví dụ 1: `OrderService` – Tính tổng tiền đơn hàng

**Mã nguồn** (`OrderService.java`):
```java
public double tinhTongTien(int soLuong, double donGia, boolean coGiamGia) {
    if (soLuong <= 0) {                          // Nhánh A-true / A-false
        throw new IllegalArgumentException("...");
    }
    if (donGia <= 0) {                           // Nhánh B-true / B-false
        throw new IllegalArgumentException("...");
    }
    double tongTien = soLuong * donGia;
    if (coGiamGia) {                             // Nhánh C-true / C-false
        tongTien = tongTien * 0.9;
    }
    return tongTien;
}
```

**Bộ test hiện tại** (chỉ có 1 test):
```java
@Test
void testTinhTongTien_CoGiamGia() {
    double result = orderService.tinhTongTien(5, 100000, true);
    assertEquals(450000, result);
}
```

**Phân tích:**

| Chỉ số | Kết quả | Lý do |
|---|---|---|
| Line Coverage | ~85% | 6/7 dòng được chạy qua |
| Branch Coverage | ~33% | Chỉ kiểm tra 2/6 nhánh (A-false, B-false, C-true) |

**Điểm thiếu sót của Line Coverage:** Test này chạy qua gần hết các dòng trong hàm, nhưng **không bao giờ kích hoạt nhánh `soLuong <= 0` (A-true), nhánh `donGia <= 0` (B-true), và nhánh `coGiamGia = false` (C-false)**. Nếu logic trong các nhánh này bị sai (ví dụ: exception message sai, hoặc tính sai khi không giảm giá), test sẽ không phát hiện được.

**Branch Coverage phát hiện vấn đề như thế nào:** Branch Coverage yêu cầu phải có test cho cả 6 nhánh. Khi thấy 4 nhánh chưa được kiểm tra, nhóm QA biết cần bổ sung:
- Test với `soLuong = 0` → kiểm tra nhánh A-true
- Test với `donGia = -1` → kiểm tra nhánh B-true
- Test với `coGiamGia = false` → kiểm tra nhánh C-false

---

### Ví dụ 2: `PaymentService` – Xử lý thanh toán đơn hàng

**Mã nguồn** (`PaymentService.java`):
```java
public String xuLyThanhToan(double soTien, String phuongThuc) {
    if (soTien <= 0) {                           // Nhánh A
        return "THAT_BAI: So tien khong hop le";
    }
    if (phuongThuc == null || phuongThuc.isEmpty()) {  // Nhánh B
        return "THAT_BAI: Phuong thuc thanh toan trong";
    }
    if (phuongThuc.equals("TIEN_MAT")) {         // Nhánh C
        return "THANH_CONG: ...tien mat...";
    } else if (phuongThuc.equals("THE_NGAN_HANG")) {   // Nhánh D
        return "THANH_CONG: ...the ngan hang...";
    } else if (phuongThuc.equals("VAN_CHUYEN_KHI_NHAN")) {  // Nhánh E
        return "THANH_CONG: ...giao hang...";
    } else {                                     // Nhánh F
        return "THAT_BAI: Phuong thuc khong ho tro";
    }
}
```

**Bộ test hiện tại** (chỉ có 2 test):
```java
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
```

**Phân tích:**

| Chỉ số | Kết quả | Lý do |
|---|---|---|
| Line Coverage | ~75% | Phần lớn dòng trong hàm được chạy qua |
| Branch Coverage | ~25% | Chỉ kiểm tra 3/12 nhánh (C-true, D-true, và các nhánh false tương ứng) |

**Điểm thiếu sót của Line Coverage:** Hai test này chạy qua phần lớn các dòng code, khiến Line Coverage trông có vẻ cao. Tuy nhiên, **toàn bộ logic xử lý lỗi (nhánh A, B, F) và nhánh "Vận chuyển khi nhận" (E) chưa bao giờ được kiểm tra.** Nếu hệ thống nhận được `soTien = -1` hoặc `phuongThuc = "PAYPAL"`, kết quả trả về sẽ hoàn toàn không được xác nhận.

**Branch Coverage phát hiện vấn đề như thế nào:** Branch Coverage lộ ra rằng 9 trong 12 nhánh chưa được kiểm tra. Nhóm QA cần bổ sung:
- Test với `soTien = -100` → kiểm tra nhánh A-true (tiền âm)
- Test với `phuongThuc = null` → kiểm tra nhánh B-true (phương thức null)
- Test với `phuongThuc = "VAN_CHUYEN_KHI_NHAN"` → kiểm tra nhánh E
- Test với `phuongThuc = "PAYPAL"` → kiểm tra nhánh F (phương thức không hỗ trợ)

---

## Kết luận tổng quan

> **Line Coverage cao (90%) là điều kiện cần nhưng chưa đủ để đảm bảo chất lượng phần mềm.**

Trong dự án Hệ thống Quản lý Đơn hàng, các bug logic liên tục lọt vào staging vì bộ test chỉ kiểm tra những "con đường hạnh phúc" (happy path) – tức là các trường hợp dữ liệu hợp lệ, bình thường. Các nhánh xử lý lỗi và trường hợp đặc biệt bị bỏ qua hoàn toàn.

**Giải pháp:** Bổ sung Branch Coverage vào tiêu chí đánh giá chất lượng test, đặt mục tiêu tối thiểu **80% Branch Coverage** song song với Line Coverage, để đảm bảo tất cả các nhánh điều kiện trong code đều được kiểm tra đầy đủ.
