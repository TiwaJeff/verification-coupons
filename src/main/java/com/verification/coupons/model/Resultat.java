package com.verification.coupons.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "resultats")
public class Resultat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Boolean valide;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatutVerification statut = StatutVerification.EN_ATTENTE;

    @Column(name = "validation_token", length = 100)
    private String validationToken;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", unique = true)
    private DemandeVerification demandeVerification;

    public Resultat() {
    }

    public Resultat(Boolean valide, String message) {
        this.valide = valide;
        this.statut = Boolean.TRUE.equals(valide) ? StatutVerification.VALIDE : StatutVerification.REFUSE;
        this.message = message;
        this.dateCreation = LocalDateTime.now();
    }

    public Resultat(Boolean valide, String message, DemandeVerification demandeVerification) {
        this(valide, message);
        this.demandeVerification = demandeVerification;
    }

    public Resultat(
            Boolean valide,
            StatutVerification statut,
            String message,
            String validationToken,
            DemandeVerification demandeVerification) {
        this.valide = valide;
        this.statut = statut;
        this.message = message;
        this.validationToken = validationToken;
        this.demandeVerification = demandeVerification;
        this.dateCreation = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Boolean getValide() {
        return valide;
    }

    public void setValide(Boolean valide) {
        this.valide = valide;
    }

    public StatutVerification getStatut() {
        if (statut != null) {
            return statut;
        }
        return Boolean.TRUE.equals(valide) ? StatutVerification.VALIDE : StatutVerification.REFUSE;
    }

    public void setStatut(StatutVerification statut) {
        this.statut = statut;
    }

    public String getValidationToken() {
        return validationToken;
    }

    public void setValidationToken(String validationToken) {
        this.validationToken = validationToken;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public DemandeVerification getDemandeVerification() {
        return demandeVerification;
    }

    public void setDemandeVerification(DemandeVerification demandeVerification) {
        this.demandeVerification = demandeVerification;
    }
}
