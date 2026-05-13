# E-commerce Payment Transaction Integrity

## 1. Mục tiêu

Bài tập này mô tả nghiệp vụ thanh toán đơn hàng trong hệ thống E-commerce:

- cập nhật trạng thái đơn hàng thành `PAID`
- trừ tiền từ ví khách hàng
- hai thao tác phải nằm trong cùng một transaction

Nếu ví không đủ tiền hoặc có lỗi hệ thống, toàn bộ thao tác phải rollback.

## 2. Vấn đề hiện tại

Trong đoạn code ban đầu:

- mở `Session` nhưng không gọi `session.beginTransaction()`
- không gọi `tx.commit()` khi xử lý thành công
- không gọi `tx.rollback()` khi gặp ngoại lệ

Vì vậy khi lỗi xảy ra giữa chừng, Hibernate có thể vẫn flush thay đổi trạng thái `Order` vào database, nhưng không hoàn thành thao tác trừ tiền.

### Tại sao đơn hàng bị cập nhật sai trạng thái?

- `session.update(order)` được thực hiện mà không có transaction
- khi exception ném ra sau đó, code chỉ in thông báo lỗi
- không có rollback nên những thay đổi đã được ghi vào DB vẫn tồn tại

## 3. Vòng đời Transaction cần có

1. `session.beginTransaction()`
2. thực hiện tất cả thao tác cần thiết (update Order, update Wallet)
3. `tx.commit()` khi tất cả thao tác thành công
4. `tx.rollback()` khi có bất kỳ lỗi nào xảy ra

## 4. Thư viện đã bổ sung

Trong `build.gradle` đã thêm:

- `org.hibernate.orm:hibernate-core` để sử dụng Hibernate session và transaction
- `com.h2database:h2` để chạy thử với cơ sở dữ liệu in-memory

## 5. Các tệp mới được thêm

- `src/main/java/com/re/bt1/HibernateUtils.java`
- `src/main/java/com/re/bt1/Order.java`
- `src/main/java/com/re/bt1/Wallet.java`
- `src/main/java/com/re/bt1/PaymentService.java`
- `src/main/resources/hibernate.cfg.xml`

## 6. Giải pháp đã triển khai

- `PaymentService.processPayment(...)` mở session, bắt đầu transaction
- nếu `Order` hoặc `Wallet` không tồn tại hoặc ví không đủ tiền thì ném exception
- nếu có lỗi bất kỳ, transaction rollback để đảm bảo không có trạng thái không nhất quán
- nếu thành công, transaction commit

## 7. Cách chạy

1. Chạy `./gradlew build` hoặc `gradlew.bat build` trên Windows
2. Kiểm tra log để xác nhận Hibernate và transaction đã hoạt động

> Gợi ý: nếu muốn mô phỏng lỗi thử rollback, bật `emulatePaymentFailure = true` trong `PaymentService.processPayment(...)`.
"# EX_SS014_Bt1" 
