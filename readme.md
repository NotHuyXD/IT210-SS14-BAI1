1. Trace code (Dấu vết lỗi):

Khi luồng code chạy đến dòng session.update(order);, Hibernate đã ghi nhận sự thay đổi trạng thái của Order thành "PAID" trong bộ nhớ đệm (Session cache), và có thể đã đồng bộ (flush) ngay câu lệnh UPDATE xuống Database nếu cơ sở dữ liệu đang ở chế độ auto-commit.

Ngay sau đó, dòng throw new RuntimeException(...) phát nổ. Luồng thực thi ngay lập tức nhảy văng xuống khối catch.

Tại khối catch, code hiện tại chỉ đơn giản là in ra dòng log System.out.println(...) rồi đi thẳng xuống khối finally để đóng session.close().

Hậu quả: Không hề có bất kỳ một lệnh nào được gọi ra để "thu hồi" hay "đảo ngược" lại thao tác cập nhật Order trước đó. Đơn hàng nghiễm nhiên mang trạng thái "PAID" nhưng phần code trừ tiền wallet.setBalance(...) thì chưa bao giờ được chạy.

2. Vòng đời Transaction đang bị thiếu những lệnh quan trọng nào?
   Đoạn code hiện tại hoàn toàn thiếu vắng khái niệm Transaction (Giao dịch). Một Transaction giống như một lời thề: "Hoặc là làm thành công tất cả, hoặc là không làm gì cả". Code của bạn đang thiếu 3 lệnh cốt lõi:

session.beginTransaction(): Đánh dấu điểm bắt đầu của một chuỗi thao tác gộp chung.

transaction.commit(): Xác nhận "Chốt đơn!", đồng ý ghi vĩnh viễn toàn bộ các thay đổi xuống Database khi mọi thứ trót lọt.

transaction.rollback(): Phao cứu sinh. Lập tức quay ngược thời gian, hủy bỏ toàn bộ các thay đổi tính từ lúc beginTransaction() nếu có bất kỳ lỗi gì xảy ra giữa chừng.