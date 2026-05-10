package messenger.dao;

import messenger.config.JpaManager;
import messenger.model.Message;
import jakarta.persistence.EntityManager;
import java.util.List;

public class MessageDao {
    private static MessageDao instance;

    private MessageDao() {}

    public static MessageDao getInstance() {
        if (instance == null) { instance = new MessageDao(); }
        return instance;
    }

    public void saveMessage(Message message) {
        EntityManager em = JpaManager.getEntityManagerFactory().createEntityManager();
        em.getTransaction().begin();
        em.persist(message);
        em.getTransaction().commit();
        em.close();
    }

    public List<String> getMessagesForUser(Long userId) {
        EntityManager em = JpaManager.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT m.text FROM Message m WHERE m.recipient.id = :uid", String.class)
                    .setParameter("uid", userId)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
