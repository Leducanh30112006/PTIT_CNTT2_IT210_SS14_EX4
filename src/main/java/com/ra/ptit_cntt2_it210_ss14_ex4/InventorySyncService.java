package com.ra.ptit_cntt2_it210_ss14_ex4;



import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDateTime;
import java.util.List;

public class InventorySyncService {

    public void reserveProduct(Long productId, int quantity) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();


            Product product = session.find(Product.class, productId, LockModeType.PESSIMISTIC_WRITE);

            if (product.getStock() >= quantity) {
                product.setStock(product.getStock() - quantity);
                session.merge(product); // Hibernate 6/7

                Order order = new Order();
                order.setProductId(productId);
                order.setQuantity(quantity);
                order.setStatus("RESERVED");
                order.setExpireTime(LocalDateTime.now().plusMinutes(15));
                session.persist(order);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("Lỗi giữ hàng: " + e.getMessage());
        } finally {
            session.close();
        }
    }


    public void releaseExpiredOrders() {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();


            String hql = "FROM Order WHERE status = 'RESERVED' AND expireTime < :now";
            List<Order> expiredOrders = session.createQuery(hql, Order.class)
                    .setParameter("now", LocalDateTime.now())
                    .getResultList();

            for (Order order : expiredOrders) {
                Product product = session.find(Product.class, order.getProductId());
                if (product != null) {
                    product.setStock(product.getStock() + order.getQuantity());
                    session.merge(product);
                }
                order.setStatus("EXPIRED");
                session.merge(order);
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("Lỗi hoàn kho tự động: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}