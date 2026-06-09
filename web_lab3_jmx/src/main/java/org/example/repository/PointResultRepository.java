package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import org.example.model.PointResult;
import org.example.persistence.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Collections;
import java.util.List;

@ApplicationScoped
public class PointResultRepository {

    public List<PointResult> findAllOrdered(Long userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from PointResult where userId = :uid order by timestamp desc, id desc",
                    PointResult.class
            ).setParameter("uid", userId).getResultList();
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    public void save(PointResult result) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(result);
            tx.commit();
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public void clearAll(Long userId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.createMutationQuery("delete from PointResult where userId = :uid")
                    .setParameter("uid", userId)
                    .executeUpdate();
            tx.commit();
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            throw ex;
        }
    }
}
