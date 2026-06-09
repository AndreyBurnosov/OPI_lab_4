package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import org.example.model.User;
import org.example.persistence.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

@ApplicationScoped
public class UserRepository {

    public User findByToken(String token) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from User where token = :token", User.class)
                    .setParameter("token", token)
                    .uniqueResult();
        }
    }

    public User findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(User.class, id);
        }
    }

    public User create(String token, int initialBalance) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            User user = new User(token, initialBalance);
            session.persist(user);
            tx.commit();
            return user;
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public void save(User user) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.merge(user);
            tx.commit();
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            throw ex;
        }
    }
}
