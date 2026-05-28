Phần 1 - Phân tích logic
Dựa vào mã nguồn và các quy tắc nghiệp vụ đã cho, phương thức updateStock đang mắc phải 2 lỗi logic chính:

Lỗi nghiêm trọng nhất: Thiếu thao tác lưu trữ (Lưu Database).

Sau khi tính toán và cập nhật số lượng tồn kho mới vào đối tượng product trên RAM (product.setStockQuantity(newStock)), mã nguồn đã bỏ quên việc gọi hàm productRepository.save(product).

Hậu quả: Mọi thay đổi đều bị mất đi sau khi request kết thúc, database không nhận được giá trị mới. Đây chính là lý do đội vận hành than phiền rằng số lượng tồn kho bị sai lệch và không cập nhật kịp thời.

Lỗi chuẩn hóa ngoại lệ (Exception Handling).

Khi kiểm tra điều kiện tồn kho âm (newStock < 0), lập trình viên đang ném ra IllegalStateException.

Trong bối cảnh này, việc truyền vào một số lượng trừ (ví dụ: -100) làm cho tồn kho bị âm nên được xem là lỗi đầu vào không hợp lệ so với quy tắc nghiệp vụ. Vì vậy, ném ra IllegalArgumentException sẽ đồng nhất và chuẩn xác hơn (tương tự như cách đã làm ở lỗi không tìm thấy ID sản phẩm).