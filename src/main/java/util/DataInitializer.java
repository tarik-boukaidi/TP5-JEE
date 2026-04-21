package util;

import models.Produit;
import models.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

public class DataInitializer {

    public static void seed(SessionFactory sessionFactory) {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();

        try {
            // Check if we already have data
            Long countProduits = (Long) session.createQuery("select count(p) from Produit p").uniqueResult();
            if (countProduits == 0) {
                session.save(new Produit("PC 1", "Sony 1", 7000.0));
                session.save(new Produit("PC 2", "Sony 2", 6000.0));
            }

            Long countUsers = (Long) session.createQuery("select count(u) from User u").uniqueResult();
            if (countUsers == 0) {
                session.save(new User("admin", "admin123", "admin@example.com", "ADMIN"));
                session.save(new User("user1", "user123", "user1@example.com", "USER"));
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}
