package com.example.service;

import com.example.model.Auteur;
import com.example.model.Livre;
import org.hibernate.Session;
import org.hibernate.stat.Statistics;
import javax.persistence.*;
import java.util.List;

public class PerformanceTestService {

    private final EntityManagerFactory emf;

    public PerformanceTestService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void resetStatistics() {
        Session session = emf.createEntityManager().unwrap(Session.class);
        Statistics stats = session.getSessionFactory().getStatistics();
        stats.clear();
    }

    public void printStatistics(String label) {
        Session session = emf.createEntityManager().unwrap(Session.class);
        Statistics stats = session.getSessionFactory().getStatistics();

        System.out.println("\n=== Statistiques pour : " + label + " ===");
        System.out.println("Requêtes SQL exécutées : " + stats.getQueryExecutionCount());
        System.out.println("Entités chargées depuis la BD : " + stats.getEntityLoadCount());
        System.out.println("Hits (Cache L2) : " + stats.getSecondLevelCacheHitCount());
        System.out.println("Miss (Cache L2) : " + stats.getSecondLevelCacheMissCount());
    }

    public void testN1Problem() {
        resetStatistics();
        EntityManager em = emf.createEntityManager();
        try {
            List<Auteur> liste = em.createQuery("SELECT a FROM Auteur a", Auteur.class).getResultList();
            for (Auteur aut : liste) {
                System.out.println("Auteur: " + aut.getNom() + " -> Livres: " + aut.getLivres().size());
            }
        } finally {
            em.close();
        }
        printStatistics("Problème N+1 (Sans optimisation)");
    }

    public void testJoinFetch() {
        resetStatistics();
        EntityManager em = emf.createEntityManager();
        try {
            List<Auteur> liste = em.createQuery("SELECT DISTINCT a FROM Auteur a LEFT JOIN FETCH a.livres", Auteur.class).getResultList();
            for (Auteur aut : liste) {
                System.out.println("Auteur Fetch: " + aut.getNom() + " -> Livres: " + aut.getLivres().size());
            }
        } finally {
            em.close();
        }
        printStatistics("Résolution avec JOIN FETCH");
    }

    public void testEntityGraph() {
        resetStatistics();
        EntityManager em = emf.createEntityManager();
        try {
            EntityGraph<?> eg = em.getEntityGraph("graph.Livre.categoriesEtAuteur");
            List<Livre> liste = em.createQuery("SELECT l FROM Livre l", Livre.class)
                    .setHint("javax.persistence.fetchgraph", eg)
                    .getResultList();
            System.out.println("Nombre de livres chargés via EntityGraph: " + liste.size());
        } finally {
            em.close();
        }
        printStatistics("Résolution avec Entity Graphs");
    }

    public void testSecondLevelCache() {
        System.out.println("\n--- Test du fonctionnement du Cache L2 ---");
        resetStatistics();

        EntityManager em1 = emf.createEntityManager();
        Auteur auth1 = em1.find(Auteur.class, 1L);
        em1.close();
        printStatistics("Premier accès (Recherche en BDD)");

        resetStatistics();
        EntityManager em2 = emf.createEntityManager();
        Auteur auth2 = em2.find(Auteur.class, 1L);
        em2.close();
        printStatistics("Deuxième accès (Récupération depuis Cache L2)");
    }
}