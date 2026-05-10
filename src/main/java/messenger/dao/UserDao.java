package messenger.dao;

import messenger.config.JpaManager;
import messenger.model.User;
import jakarta.persistence.EntityManager;
import java.util.List;

public class UserDao {
    private static UserDao instance;

    private UserDao() {}

    public static UserDao getInstance() {
        if (instance == null) { instance = new UserDao(); }
        return instance;
    }

    public boolean saveUser(User user) {
        EntityManager em = JpaManager.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(user);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            return false; // Username likely already exists (409)
        } finally {
            em.close();
        }
    }

    public User findByUsername(String username) {
        EntityManager em = JpaManager.getEntityManagerFactory().createEntityManager();
        try {
            List<User> users = em.createQuery("SELECT u FROM User u WHERE u.username = :uname", User.class)
                    .setParameter("uname", username)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } finally {
            em.close();
        }
    }
}