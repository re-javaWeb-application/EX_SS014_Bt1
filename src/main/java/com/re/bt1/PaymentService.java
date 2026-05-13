package com.re.bt1;

import org.hibernate.Session;
import org.hibernate.Transaction;

public class PaymentService {

    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            Order order = session.find(Order.class, orderId);
            if (order == null) {
                throw new IllegalArgumentException("Order not found: " + orderId);
            }

            order.setStatus("PAID");

            boolean emulatePaymentFailure = false;
            if (emulatePaymentFailure) {
                throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");
            }

            Wallet wallet = session.find(Wallet.class, walletId);
            if (wallet == null) {
                throw new IllegalArgumentException("Wallet not found: " + walletId);
            }

            if (wallet.getBalance() < totalAmount) {
                throw new IllegalStateException("Ví không đủ tiền để thanh toán.");
            }

            wallet.setBalance(wallet.getBalance() - totalAmount);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) {
                try {
                    tx.rollback();
                } catch (Exception rollbackEx) {
                    System.err.println("Lỗi khi rollback transaction: " + rollbackEx.getMessage());
                }
            }
            System.out.println("Lỗi hệ thống: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
