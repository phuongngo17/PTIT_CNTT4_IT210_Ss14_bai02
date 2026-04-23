package org.example.bai02.repository;

import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class Transaciton {
    public void cancelOrder(Long orderId) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            // 1. Bắt đầu transaction
            tx = session.beginTransaction();

            // 2. Lấy order
            Order order = session.get(Order.class, orderId);
            if (order == null) {
                throw new Exception("Đơn hàng không tồn tại!");
            }

            // 3. Lấy product
            Product product = session.get(Product.class, order.getProductId());
            if (product == null) {
                throw new Exception("Sản phẩm không tồn tại!");
            }

            // 4. Hủy đơn
            order.setStatus("CANCELLED");
            session.update(order);

            // 5. Hoàn kho
            product.setStock(product.getStock() + order.getQuantity());
            session.update(product);

            // 6. Commit toàn bộ
            tx.commit();

        } catch (Exception e) {
            // 7. Rollback nếu có lỗi
            if (tx != null) {
                tx.rollback();
            }

            System.out.println("Lỗi: " + e.getMessage());

        } finally {
            session.close();
        }
    }
}
