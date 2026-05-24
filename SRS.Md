Một hãng hàng không cần tối ưu hóa tầng xử lý dữ liệu của API đặt vé (bookTicket) và hủy vé (cancelTicket). Do dữ liệu người dùng nhập từ Frontend thường xuyên bị thừa khoảng trắng, tầng Service đang phải gánh thêm việc chuẩn hóa chuỗi và bắt cặp các khối try-catch dày đặc để ghi log khi có lỗi.

Thực thể dữ liệu:
Flight: id (Long), flightNumber (String), departureTime (LocalDateTime), availableSeats (Integer).
Ticket: id (Long), passengerName (String), flightId (Long), status (String: BOOKED, CANCELED).
ErrorLog: id (Long), timestamp (LocalDateTime), methodName (String), exceptionMessage (String).
Quy tắc nghiệp vụ & Khía cạnh cắt ngang:
Data Sanitization (@Around): Khi khách hàng gọi API đặt vé, tên hành khách (passengerName) thường bị nhập lỗi (ví dụ: " nguyen van a "). Aspect @Around phải can thiệp vào mảng tham số đầu vào (ProceedingJoinPoint.getArgs()), thực hiện cắt khoảng trắng thừa (trim()), chuyển thành chữ hoa ("NGUYEN VAN A"), thay thế tham số cũ bằng tham số đã chuẩn hóa rồi mới cho phép hàm gốc chạy.
Business Rule Enforcement (@Before): Quy định của hãng là không được hủy vé sát giờ bay. Nếu thời gian từ hiện tại đến giờ khởi hành của chuyến bay (departureTime) nhỏ hơn 24 giờ, Aspect phải chủ động ném ra một RuntimeException để chặn đứng hành vi hủy vé.
Failure Logging (@AfterThrowing): Khi bất kỳ lỗi nào xảy ra ở tầng Service (Hết vé, hủy vé sai quy định, không tìm thấy chuyến bay), Aspect phải bắt lấy Exception này và lưu thông tin lỗi vào bảng ErrorLog dưới database MySQL trước khi để lỗi ném ra ngoài.
2. Hệ thống Endpoint (REST API)
   Method

Endpoint

Request Body / Param

Mô tả

POST

/api/tickets/book

{ "flightNumber": "VN123", "passengerName": " john doe " }

Đặt vé máy bay (Tự động chuẩn hóa tên).

POST

/api/tickets/cancel/{ticketId}

Path Variable: ticketId

Hủy vé máy bay (Chặn nếu < 24h trước giờ bay).



3. Ràng buộc kỹ thuật & Bẫy dữ liệu
   Bẫy dữ liệu trống: Hệ thống phải kiểm tra và chặn ngay tại tầng Controller nếu tên hành khách truyền vào là chuỗi rỗng "" hoặc null.
   JPA Query: Sử dụng JPQL kết hợp hàm thời gian để tính toán khoảng cách giờ bay trực tiếp từ cơ sở dữ liệu thay vì tính toán thủ công bằng code Java nếu có thể.
   AOP Parameter Modification: Sinh viên phải chứng minh được việc thay đổi giá trị trong mảng Object[] args và truyền nó vào hàm joinPoint.proceed(args) hoạt động chính xác.