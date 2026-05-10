package messenger.config;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JpaManager {
    private static EntityManagerFactory emf;

    private JpaManager() {}

    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("MessengerPU");
        }
        return emf;
    }
}