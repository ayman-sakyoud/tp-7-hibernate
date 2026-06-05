package com.example.service;

import com.example.model.Auteur;
import com.example.model.Categorie;
import com.example.model.Livre;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;

public class DataInitService {

    private final EntityManagerFactory emf;

    public DataInitService(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void initData() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Categorie roman = new Categorie("Roman", "Œuvres de fiction narrative");
            Categorie scienceFiction = new Categorie("Science-Fiction", "Œuvres spéculatives basées sur des innovations");
            Categorie fantasy = new Categorie("Fantasy", "Œuvres mettant en scène un univers imaginaire");
            Categorie policier = new Categorie("Policier", "Œuvres centrées sur la résolution d'une enquête");
            Categorie biographie = new Categorie("Biographie", "Récits de vie de personnalités");

            em.persist(roman);
            em.persist(scienceFiction);
            em.persist(fantasy);
            em.persist(policier);
            em.persist(biographie);

            Auteur auteur1 = new Auteur("Hugo", "Victor", "victor.hugo@example.com");
            Livre livre1 = new Livre("Les Misérables", 1862, "9782253096344");
            livre1.setResume("L'histoire de Jean Valjean.");
            livre1.associerCategorie(roman);
            Livre livre2 = new Livre("Notre-Dame de Paris", 1831, "9782253096337");
            livre2.associerCategorie(roman);
            auteur1.lierLivre(livre1);
            auteur1.lierLivre(livre2);

            Auteur auteur2 = new Auteur("Asimov", "Isaac", "isaac.asimov@example.com");
            Livre livre3 = new Livre("Fondation", 1951, "9782070415700");
            livre3.associerCategorie(scienceFiction);
            Livre livre4 = new Livre("Les Robots", 1950, "9782290055120");
            livre4.associerCategorie(scienceFiction);
            auteur2.lierLivre(livre3);
            auteur2.lierLivre(livre4);

            Auteur auteur3 = new Auteur("Tolkien", "J.R.R.", "jrr.tolkien@example.com");
            Livre livre5 = new Livre("Le Seigneur des Anneaux", 1954, "9782070612888");
            livre5.associerCategorie(fantasy);
            auteur3.lierLivre(livre5);

            Auteur auteur4 = new Auteur("Christie", "Agatha", "agatha.christie@example.com");
            int index = 1;
            while (index <= 20) {
                Livre l = new Livre("Mystère " + index, 1920 + index, "978020000000" + index);
                l.associerCategorie(policier);
                auteur4.lierLivre(l);
                index++;
            }

            em.persist(auteur1);
            em.persist(auteur2);
            em.persist(auteur3);
            em.persist(auteur4);

            em.getTransaction().commit();
            System.out.println("Données initialisées avec succès !");
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}