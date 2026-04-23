Phần 1: Phân tích & Đề xuất (Đa giải pháp)
1. Phân tích I/O
   Input: cartId (ID giỏ hàng), productId, quantity (số lượng giữ), expiryTime (thời gian hết hạn - hiện tại + 15 phút).

Output:

Thành công: Kho được trừ tạm thời, tạo bản ghi Order ở trạng thái RESERVED.

Sau 15 phút: Nếu chưa thanh toán, stock quay lại giá trị cũ, Order chuyển thành EXPIRED.

2. Đề xuất giải pháp
   Giải pháp 1: Database Transaction & Status (Trạng thái tạm thời)

Sử dụng một cột reserved_stock trong bảng Product để tách biệt với actual_stock.

Mỗi khi checkout, dùng Transaction ngắn để trừ actual_stock và cộng vào reserved_stock.

Giải pháp 2: Scheduled Task (Lập lịch quét tự động)

Sử dụng @Scheduled (trong Spring) hoặc Timer để cứ mỗi 1 hoặc 5 phút lại quét bảng Orders.

Những đơn hàng nào có status = 'RESERVED' và now > expiry_time sẽ được tự động hoàn kho.

Phần 2: So sánh và Lựa chọn
Theo yêu cầu của Anh, phần so sánh này sẽ không trình bày dưới dạng bảng:

1. Tốc độ xử lý:

Giải pháp 1: Rất nhanh vì chỉ xử lý trong phạm vi một Transaction ngắn tại thời điểm người dùng tương tác.

Giải pháp 2: Tốc độ trung bình. Nó giảm tải cho Database tại thời điểm thanh toán nhưng tiêu tốn tài nguyên định kỳ để quét dữ liệu rác.

2. Độ an toàn dữ liệu:

Giải pháp 1: Thấp hơn nếu hệ thống crash giữa chừng lúc đang giữ hàng mà không có cơ chế quét lại.

Giải pháp 2: Rất cao. Nó đảm bảo mọi đơn hàng hết hạn "không sớm thì muộn" cũng sẽ được giải phóng, tránh thất thoát kho.

3. Tài nguyên bộ nhớ & Database:

Giải pháp 1: Tiết kiệm bộ nhớ vì không cần lưu trữ nhiều trạng thái chờ.

Giải pháp 2: Tốn tài nguyên CPU và RAM hơn để chạy các luồng quét ngầm (background threads).

4. Độ phức tạp bảo trì:

Giải pháp 1: Đơn giản, dễ code, dễ hiểu cho người mới bắt đầu.

Giải pháp 2: Phức tạp hơn vì phải cấu hình các thư viện lập lịch và xử lý tranh chấp (concurrency) khi quét và cập nhật hàng loạt.

=> Chốt lựa chọn: Chọn Giải pháp 2 (Scheduled Task). Trong thương mại điện tử có lượng truy cập cao, chúng ta không thể giữ kết nối DB quá lâu. Giải pháp quét ngầm giúp hệ thống luôn sạch sẽ và đảm bảo tính công bằng cho mọi khách hàng mua sau.

Phần 3: Thiết kế và Triển khai
1. Thiết kế các bước (Flow)
   Người dùng nhấn Checkout -> Mở Transaction ngắn.

Trừ stock sản phẩm, tạo Order với status = 'RESERVED' và expire_at = now + 15m.

Đóng Transaction. Trả kết quả về cho khách hàng.

Luồng quét ngầm (Scheduled Task) chạy mỗi phút:

Tìm các Order RESERVED đã quá hạn.

Với mỗi đơn lỗi: Mở Transaction mới -> Cộng lại stock -> Đổi status thành EXPIRED