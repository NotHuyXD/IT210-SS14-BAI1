public void processPayment(Long orderId, Long walletId, double totalAmount) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction transaction = null; // Khai báo transaction

    try {
        // 1. BẮT ĐẦU GIAO DỊCH
        transaction = session.beginTransaction();

        // Thao tác 1: Cập nhật trạng thái đơn hàng
        Order order = session.get(Order.class, orderId);
        order.setStatus("PAID");
        session.update(order);

        // Giả lập lỗi hệ thống bất ngờ
        if (true) throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");

        // Thao tác 2: Trừ tiền trong ví khách hàng
        Wallet wallet = session.get(Wallet.class, walletId);

        // Cẩn thận hơn: Kiểm tra số dư trước khi trừ (Business logic)
        if (wallet.getBalance() < totalAmount) {
            throw new RuntimeException("Số dư ví không đủ!");
        }
        wallet.setBalance(wallet.getBalance() - totalAmount);
        session.update(wallet);

        // 2. CHỐT GIAO DỊCH
        transaction.commit();
        System.out.println("Thanh toán thành công!");

    } catch (Exception e) {
        // 3. ĐẢO NGƯỢC GIAO DỊCH
        if (transaction != null) {
            transaction.rollback();
            System.out.println("Đã Rollback dữ liệu vì lỗi: " + e.getMessage());
        }
    } finally {
        // 4. LUÔN LUÔN ĐÓNG SESSION
        if (session != null) {
            session.close();
        }
    }
}