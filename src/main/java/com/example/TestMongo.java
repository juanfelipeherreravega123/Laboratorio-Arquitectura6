package com.example;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
public class TestMongo {
    public static void main(String[] args) {
        try {
            System.out.println("Creating EntityManagerFactory...");
            EntityManagerFactory emf = PersistenceManager.getInstance().getEntityManagerFactory();
            System.out.println("Creating EntityManager...");
            EntityManager em = emf.createEntityManager();
            System.out.println("Success! EntityManager is: " + em);
        } catch (Throwable t) {
            System.out.println("FAILED!");
            t.printStackTrace();
        }
    }
}
