package com.example.model;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "auteurs")
@Cacheable
public class Auteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(unique = true)
    private String email;

    @OneToMany(mappedBy = "auteur", cascade = CascadeType.ALL)
    private List<Livre> livres = new ArrayList<>();

    public Auteur() {}

    public Auteur(String nom, String prenom, String email) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
    }

    public void lierLivre(Livre l) {
        this.livres.add(l);
        l.setAuteur(this);
    }

    public void delierLivre(Livre l) {
        this.livres.remove(l);
        l.setAuteur(null);
    }

    public Long getId() { return this.id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return this.nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return this.prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return this.email; }
    public void setEmail(String email) { this.email = email; }

    public List<Livre> getLivres() { return this.livres; }
    public void setLivres(List<Livre> livres) { this.livres = livres; }

    @Override
    public String toString() {
        return "Auteur[id=" + id + ", nom=" + nom + ", prenom=" + prenom + ", email=" + email + "]";
    }
}