## Phân biệt Access Token và Refresh Token

### Access Token

- Dùng để truy cập API.
- Thời gian sống ngắn (15 phút).
- Được gửi kèm trong Authorization Header.
- Nếu bị lộ, kẻ tấn công chỉ sử dụng được trong thời gian ngắn.

### Refresh Token

- Dùng để cấp lại Access Token mới.
- Thời gian sống dài hơn (7 ngày).
- Không sử dụng trực tiếp để gọi API nghiệp vụ.
- Nếu bị lộ, kẻ tấn công có thể tạo nhiều Access Token mới.

## Rủi ro bảo mật

### Lộ Access Token

- Có thể truy cập API cho đến khi token hết hạn.
- Hệ thống giảm thiểu bằng cách:
    - Thời gian sống ngắn.
    - Kiểm tra trạng thái revoked trong database.

### Lộ Refresh Token

- Có thể xin cấp Access Token mới liên tục.
- Hệ thống giảm thiểu bằng cách:
    - Lưu Refresh Token trong bảng Token.
    - Kiểm tra revoked và expired.
    - Logout sẽ thu hồi toàn bộ token của người dùng.

## Vai trò của cờ revoked

- Cho phép vô hiệu hóa token ngay lập tức.
- Không cần chờ JWT hết hạn.
- Hỗ trợ audit log.
- Hỗ trợ logout trên nhiều thiết bị.
